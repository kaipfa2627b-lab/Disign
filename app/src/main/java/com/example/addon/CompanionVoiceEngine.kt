package com.example.addon

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.model.CharacterVoiceProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap

/**
 * Generates and plays clean, natural neural voices for each crew character
 * using Firebase AI Logic (gemini-3.1-flash-tts-preview) + AudioTrack PCM playback,
 * with in-memory caching for instant replays.
 */
class CompanionVoiceEngine(context: Context) {

    @Suppress("unused")
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activeSpeakJob: Job? = null
    private var activeAudioTrack: AudioTrack? = null

    private val modelCache = ConcurrentHashMap<String, GenerativeModel>()
    private val audioCache = ConcurrentHashMap<String, CachedPcmAudio>()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isLoadingVoice = MutableStateFlow(false)
    val isLoadingVoice: StateFlow<Boolean> = _isLoadingVoice.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    fun clearError() {
        _voiceError.value = null
    }

    @OptIn(PublicPreviewAPI::class)
    private fun modelForVoice(geminiVoiceName: String): GenerativeModel =
        modelCache.getOrPut(geminiVoiceName) {
            Firebase.ai.generativeModel(
                modelName = TTS_MODEL_NAME,
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(
                        voice = Voice(voiceName = geminiVoiceName)
                    )
                }
            )
        }

    fun speak(
        text: String,
        profile: CharacterVoiceProfile,
        isMuted: Boolean
    ) {
        if (text.isBlank()) return
        if (isMuted) {
            stop()
            return
        }

        stop()
        _voiceError.value = null
        val cacheKey = "${profile.geminiVoiceName}|$text"

        activeSpeakJob = scope.launch {
            try {
                val cached = audioCache[cacheKey]
                val pcmAudio = if (cached != null) {
                    cached
                } else {
                    _isLoadingVoice.value = true
                    val synthesized = withTimeout(TTS_TIMEOUT_MS) {
                        synthesizeWithGeminiTts(text = text, geminiVoiceName = profile.geminiVoiceName)
                    }
                    audioCache[cacheKey] = synthesized
                    synthesized
                }
                _isLoadingVoice.value = false
                _isSpeaking.value = true
                playPcmAudio(pcmAudio)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini TTS timed out for voice=${profile.geminiVoiceName}", e)
                _voiceError.value = "Stimm-Synthese hat zu lange gedauert. Bitte erneut tippen."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini TTS failed for voice=${profile.geminiVoiceName}", e)
                _voiceError.value = e.localizedMessage ?: "Stimme konnte nicht geladen werden."
            } finally {
                _isLoadingVoice.value = false
                _isSpeaking.value = false
            }
        }
    }

    private suspend fun synthesizeWithGeminiTts(
        text: String,
        geminiVoiceName: String
    ): CachedPcmAudio = withContext(Dispatchers.IO) {
        val model = modelForVoice(geminiVoiceName)
        val response = model.generateContent(text)

        val rawStream = ByteArrayOutputStream()
        var detectedMime = "audio/pcm"
        for (candidate in response.candidates) {
            for (part in candidate.content.parts) {
                if (part is InlineDataPart) {
                    detectedMime = part.mimeType
                    rawStream.write(part.inlineData)
                }
            }
        }

        val rawBytes = rawStream.toByteArray()
        if (rawBytes.isEmpty()) {
            throw IllegalStateException("Gemini TTS lieferte keine Audiodaten zurück.")
        }

        decodePcmPayload(rawBytes, detectedMime)
    }

    private fun decodePcmPayload(bytes: ByteArray, mimeType: String): CachedPcmAudio {
        val isRiffWav = bytes.size > 44 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()

        if (isRiffWav || mimeType.contains("wav", ignoreCase = true)) {
            val sampleRate = if (bytes.size >= 28) {
                ByteBuffer.wrap(bytes, 24, 4).order(ByteOrder.LITTLE_ENDIAN).int.coerceIn(8000, 48000)
            } else {
                DEFAULT_SAMPLE_RATE
            }
            // Locate "data" subchunk cleanly instead of assuming 44 bytes blindly
            var offset = 12
            var pcmStart = 44.coerceAtMost(bytes.size)
            var pcmLength = (bytes.size - pcmStart).coerceAtLeast(0)
            while (offset + 8 <= bytes.size) {
                val id = String(bytes, offset, 4, Charsets.US_ASCII)
                val chunkSize = ByteBuffer.wrap(bytes, offset + 4, 4)
                    .order(ByteOrder.LITTLE_ENDIAN)
                    .int
                    .coerceAtLeast(0)
                if (id == "data") {
                    pcmStart = offset + 8
                    pcmLength = chunkSize.coerceAtMost(bytes.size - pcmStart)
                    break
                }
                offset += 8 + chunkSize + (chunkSize % 2)
            }
            val pcmOnly = bytes.copyOfRange(pcmStart, pcmStart + pcmLength)
            return CachedPcmAudio(pcmBytes = pcmOnly, sampleRate = sampleRate)
        }

        // Parse optional rate parameter from mimeType like "audio/L16;rate=24000" or "audio/pcm;rate=24000"
        val rateMatch = RATE_REGEX.find(mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val sampleRate = rateMatch?.coerceIn(8000, 48000) ?: DEFAULT_SAMPLE_RATE
        return CachedPcmAudio(pcmBytes = bytes, sampleRate = sampleRate)
    }

    private suspend fun playPcmAudio(audio: CachedPcmAudio) = withContext(Dispatchers.IO) {
        val pcm = audio.pcmBytes
        if (pcm.isEmpty()) return@withContext

        val minBuf = AudioTrack.getMinBufferSize(
            audio.sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(audio.sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeAudioTrack = track
        try {
            track.play()
            var offset = 0
            val chunkSize = minBuf
            while (offset < pcm.size && isActive) {
                val toWrite = minOf(chunkSize, pcm.size - offset)
                val written = track.write(pcm, offset, toWrite, AudioTrack.WRITE_BLOCKING)
                if (written <= 0) break
                offset += written
            }
            if (isActive) {
                // Allow remaining buffered tail samples to finish playing smoothly
                val tailMs = ((minBuf.toLong() * 1000L) / (audio.sampleRate * 2L)).coerceIn(80L, 260L)
                kotlinx.coroutines.delay(tailMs)
            }
        } finally {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.release()
            }
            if (activeAudioTrack === track) {
                activeAudioTrack = null
            }
        }
    }

    fun stop() {
        activeSpeakJob?.cancel()
        activeSpeakJob = null
        activeAudioTrack?.let { track ->
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                    track.stop()
                }
            }
        }
        _isLoadingVoice.value = false
        _isSpeaking.value = false
    }

    fun release() {
        stop()
        scope.cancel()
        audioCache.clear()
        modelCache.clear()
    }

    private data class CachedPcmAudio(
        val pcmBytes: ByteArray,
        val sampleRate: Int
    )

    private companion object {
        const val TAG = "CompanionVoiceEngine"
        const val TTS_MODEL_NAME = "gemini-3.1-flash-tts-preview"
        const val DEFAULT_SAMPLE_RATE = 24000
        const val TTS_TIMEOUT_MS = 25_000L
        val RATE_REGEX = Regex("rate=(\\d+)")
    }
}
