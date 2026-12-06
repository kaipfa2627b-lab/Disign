package com.example.addon

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import com.example.model.StudioCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Stable
class CompanionOverlayController(
    val anchorRegistry: CompanionAnchorRegistry,
    val voiceEngine: CompanionVoiceEngine
) {
    private val _state = MutableStateFlow(CompanionOverlayState())
    val state: StateFlow<CompanionOverlayState> = _state.asStateFlow()

    val isSpeaking: StateFlow<Boolean> = voiceEngine.isSpeaking
    val isLoadingVoice: StateFlow<Boolean> = voiceEngine.isLoadingVoice
    val voiceError: StateFlow<String?> = voiceEngine.voiceError

    fun clearVoiceError() {
        voiceEngine.clearError()
    }

    fun showPopup(characterId: String = _state.value.activeCharacterId) {
        val character = StudioCatalog.characterById(characterId)
        voiceEngine.stop()
        _state.update {
            it.copy(
                isVisible = true,
                activeCharacterId = character.id,
                phase = CompanionPhase.POPUP_IDLE,
                startNormalized = Offset(0.14f, 0.84f),
                targetAnchorId = null,
                manualTargetNormalized = null,
                speechText = character.voiceProfile.introLine,
                isFreeRoamActive = false,
                stepQueue = emptyList(),
                stepIndex = 0,
                actionNonce = it.actionNonce + 1L
            )
        }
        voiceEngine.speak(
            text = character.voiceProfile.introLine,
            profile = character.voiceProfile,
            isMuted = _state.value.isMuted
        )
    }

    fun launchExitDemo(characterId: String = _state.value.activeCharacterId) {
        val character = StudioCatalog.characterById(characterId)
        voiceEngine.stop()
        _state.update {
            it.copy(
                isVisible = true,
                activeCharacterId = character.id,
                phase = CompanionPhase.WALKING,
                startNormalized = Offset(0.14f, 0.84f),
                targetAnchorId = "exit_app",
                manualTargetNormalized = null,
                speechText = character.voiceProfile.exitLine,
                isFreeRoamActive = false,
                stepQueue = emptyList(),
                stepIndex = 0,
                actionNonce = it.actionNonce + 1L
            )
        }
    }

    fun walkToAnchor(
        characterId: String = _state.value.activeCharacterId,
        anchorId: String,
        speechText: String,
        startFromBottomLeft: Boolean = true
    ) {
        val character = StudioCatalog.characterById(characterId)
        voiceEngine.stop()
        _state.update {
            it.copy(
                isVisible = true,
                activeCharacterId = character.id,
                phase = CompanionPhase.WALKING,
                startNormalized = if (startFromBottomLeft) Offset(0.14f, 0.84f) else it.startNormalized,
                targetAnchorId = anchorId,
                manualTargetNormalized = null,
                speechText = speechText,
                isFreeRoamActive = false,
                stepQueue = emptyList(),
                stepIndex = 0,
                actionNonce = it.actionNonce + 1L
            )
        }
    }

    fun walkToNormalizedPoint(
        targetNormalized: Offset,
        speechText: String? = null,
        characterId: String = _state.value.activeCharacterId
    ) {
        val character = StudioCatalog.characterById(characterId)
        voiceEngine.stop()
        val line = speechText ?: character.voiceProfile.roamLines.randomOrNull()
            ?: character.voiceProfile.introLine
        _state.update {
            it.copy(
                isVisible = true,
                activeCharacterId = character.id,
                phase = CompanionPhase.WALKING,
                targetAnchorId = null,
                manualTargetNormalized = Offset(
                    targetNormalized.x.coerceIn(0.08f, 0.92f),
                    targetNormalized.y.coerceIn(0.08f, 0.88f)
                ),
                speechText = line,
                stepQueue = emptyList(),
                stepIndex = 0,
                actionNonce = it.actionNonce + 1L
            )
        }
    }

    fun startTour(steps: List<CompanionGuideStep>) {
        if (steps.isEmpty()) return
        val first = steps.first()
        val character = StudioCatalog.characterById(first.characterId)
        voiceEngine.stop()
        _state.update {
            it.copy(
                isVisible = true,
                activeCharacterId = character.id,
                phase = CompanionPhase.WALKING,
                startNormalized = first.startNormalized,
                targetAnchorId = first.targetAnchorId,
                manualTargetNormalized = null,
                speechText = first.customSpeechText ?: character.voiceProfile.exitLine,
                isFreeRoamActive = false,
                stepQueue = steps,
                stepIndex = 0,
                actionNonce = it.actionNonce + 1L
            )
        }
    }

    fun nextTourStep() {
        val current = _state.value
        if (current.stepQueue.isEmpty()) {
            launchExitDemo(current.activeCharacterId)
            return
        }
        val nextIndex = (current.stepIndex + 1) % current.stepQueue.size
        val step = current.stepQueue[nextIndex]
        val character = StudioCatalog.characterById(step.characterId)
        voiceEngine.stop()
        _state.update {
            it.copy(
                isVisible = true,
                activeCharacterId = character.id,
                phase = CompanionPhase.WALKING,
                startNormalized = step.startNormalized,
                targetAnchorId = step.targetAnchorId,
                manualTargetNormalized = null,
                speechText = step.customSpeechText ?: character.voiceProfile.exitLine,
                stepIndex = nextIndex,
                actionNonce = it.actionNonce + 1L
            )
        }
    }

    fun stopTour() {
        voiceEngine.stop()
        _state.update {
            it.copy(
                stepQueue = emptyList(),
                stepIndex = 0,
                phase = CompanionPhase.POPUP_IDLE,
                targetAnchorId = null
            )
        }
    }

    fun onWalkArrived() {
        val current = _state.value
        if (current.phase != CompanionPhase.WALKING) return
        val character = StudioCatalog.characterById(current.activeCharacterId)
        _state.update {
            it.copy(
                phase = if (it.isFreeRoamActive) CompanionPhase.FREE_ROAM else CompanionPhase.POINTING_AND_SPEAKING
            )
        }
        voiceEngine.speak(
            text = current.speechText,
            profile = character.voiceProfile,
            isMuted = current.isMuted
        )
    }

    fun replaySpeech() {
        val current = _state.value
        val character = StudioCatalog.characterById(current.activeCharacterId)
        if (current.speechText.isNotBlank()) {
            voiceEngine.speak(
                text = current.speechText,
                profile = character.voiceProfile,
                isMuted = current.isMuted
            )
        }
    }

    fun switchCharacter(characterId: String) {
        val character = StudioCatalog.characterById(characterId)
        val current = _state.value
        voiceEngine.stop()
        val nextSpeech = if (current.targetAnchorId == "exit_app") {
            character.voiceProfile.exitLine
        } else {
            character.voiceProfile.introLine
        }
        _state.update {
            it.copy(
                isVisible = true,
                activeCharacterId = character.id,
                speechText = nextSpeech
            )
        }
        voiceEngine.speak(
            text = nextSpeech,
            profile = character.voiceProfile,
            isMuted = current.isMuted
        )
    }

    fun toggleFreeRoam() {
        val next = !_state.value.isFreeRoamActive
        voiceEngine.stop()
        _state.update {
            it.copy(
                isVisible = true,
                isFreeRoamActive = next,
                phase = if (next) CompanionPhase.FREE_ROAM else CompanionPhase.POPUP_IDLE,
                targetAnchorId = if (next) null else it.targetAnchorId
            )
        }
    }

    fun toggleMute() {
        val nextMuted = !_state.value.isMuted
        if (nextMuted) {
            voiceEngine.stop()
        }
        _state.update { it.copy(isMuted = nextMuted) }
        if (!nextMuted) {
            replaySpeech()
        }
    }

    fun toggleControlPanel() {
        _state.update { it.copy(showControlPanel = !it.showControlPanel) }
    }

    fun setVisible(visible: Boolean) {
        if (!visible) {
            voiceEngine.stop()
        }
        _state.update {
            it.copy(
                isVisible = visible,
                phase = if (visible) CompanionPhase.POPUP_IDLE else CompanionPhase.HIDDEN,
                isFreeRoamActive = if (!visible) false else it.isFreeRoamActive
            )
        }
    }
}

@Composable
fun rememberCompanionOverlayController(): CompanionOverlayController {
    val context = LocalContext.current
    val anchorRegistry = remember { CompanionAnchorRegistry() }
    val voiceEngine = remember(context) { CompanionVoiceEngine(context) }
    val controller = remember(anchorRegistry, voiceEngine) {
        CompanionOverlayController(anchorRegistry, voiceEngine)
    }
    DisposableEffect(voiceEngine) {
        onDispose {
            voiceEngine.release()
        }
    }
    return controller
}
