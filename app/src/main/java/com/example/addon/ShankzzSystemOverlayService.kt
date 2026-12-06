package com.example.addon

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.model.StudioCatalog
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ShankzzTheme
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VoidObsidian
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

object SystemOverlayManager {
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    internal fun setRunning(running: Boolean) {
        _isRunning.value = running
    }

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun createOverlayPermissionIntent(context: Context): Intent =
        Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun startOverlay(context: Context, characterId: String = "shankzz") {
        if (!canDrawOverlays(context)) return
        val intent = Intent(context, ShankzzSystemOverlayService::class.java).apply {
            action = ShankzzSystemOverlayService.ACTION_START
            putExtra(ShankzzSystemOverlayService.EXTRA_CHARACTER_ID, characterId)
        }
        context.startForegroundService(intent)
    }

    fun stopOverlay(context: Context) {
        val intent = Intent(context, ShankzzSystemOverlayService::class.java).apply {
            action = ShankzzSystemOverlayService.ACTION_STOP
        }
        context.startService(intent)
    }
}

private class OverlayComposeOwner :
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}

class ShankzzSystemOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var voiceEngine: CompanionVoiceEngine
    private var overlayView: ComposeView? = null
    private var composeOwner: OverlayComposeOwner? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private val activeCharacterIdState = MutableStateFlow("shankzz")

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        voiceEngine = CompanionVoiceEngine(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        intent?.getStringExtra(EXTRA_CHARACTER_ID)?.let {
            activeCharacterIdState.value = it
        }
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        if (overlayView == null && Settings.canDrawOverlays(this)) {
            attachOverlayWindow()
        }
        SystemOverlayManager.setRunning(true)
        return START_STICKY
    }

    private fun attachOverlayWindow() {
        val owner = OverlayComposeOwner().also { it.onCreate() }
        composeOwner = owner

        val params = WindowManager.LayoutParams(
            resources.displayMetrics.widthPixels.coerceAtMost(900),
            (resources.displayMetrics.density * 300).roundToInt(),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 140
        }
        layoutParams = params

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                ShankzzTheme {
                    val charId by activeCharacterIdState.collectAsStateWithLifecycle()
                    val isSpeaking by voiceEngine.isSpeaking.collectAsStateWithLifecycle()
                    SystemOverlayContent(
                        characterId = charId,
                        isSpeaking = isSpeaking,
                        onSelectCharacter = { nextId ->
                            activeCharacterIdState.value = nextId
                            val nextChar = StudioCatalog.characterById(nextId)
                            voiceEngine.speak(nextChar.voiceProfile.introLine, nextChar.voiceProfile, false)
                        },
                        onSpeakExitLine = { currentId ->
                            val c = StudioCatalog.characterById(currentId)
                            voiceEngine.speak(c.voiceProfile.exitLine, c.voiceProfile, false)
                        },
                        onDragBy = { dx, dy ->
                            params.x += dx.roundToInt()
                            params.y += dy.roundToInt()
                            runCatching { windowManager.updateViewLayout(this, params) }
                        },
                        onClose = { stopSelf() }
                    )
                }
            }
        }
        overlayView = view
        windowManager.addView(view, params)
    }

    override fun onDestroy() {
        SystemOverlayManager.setRunning(false)
        overlayView?.let { view ->
            runCatching { windowManager.removeView(view) }
        }
        overlayView = null
        composeOwner?.onDestroy()
        composeOwner = null
        voiceEngine.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.system_overlay_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, ShankzzSystemOverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("2.-Ebene System-Overlay aktiv")
            .setContentIntent(openIntent)
            .addAction(0, "Beenden", stopIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val ACTION_START = "com.example.addon.START_OVERLAY"
        const val ACTION_STOP = "com.example.addon.STOP_OVERLAY"
        const val EXTRA_CHARACTER_ID = "extra_character_id"
        private const val CHANNEL_ID = "shankzz_system_overlay"
        private const val NOTIFICATION_ID = 4201
    }
}

@Composable
private fun SystemOverlayContent(
    characterId: String,
    isSpeaking: Boolean,
    onSelectCharacter: (String) -> Unit,
    onSpeakExitLine: (String) -> Unit,
    onDragBy: (Float, Float) -> Unit,
    onClose: () -> Unit
) {
    val density = LocalDensity.current
    val character = remember(characterId) { StudioCatalog.characterById(characterId) }
    var isMuted by remember { mutableStateOf(false) }
    var isWalking by remember { mutableStateOf(false) }
    var walkNonce by remember { mutableStateOf(0) }

    val startPos = remember(density) {
        Offset(with(density) { 74.dp.toPx() }, with(density) { 188.dp.toPx() })
    }
    val endPos = remember(density) {
        Offset(with(density) { 126.dp.toPx() }, with(density) { 64.dp.toPx() })
    }
    val xCenter = remember(density) {
        Offset(with(density) { 36.dp.toPx() }, with(density) { 44.dp.toPx() })
    }
    val posAnim = remember { Animatable(endPos, Offset.VectorConverter) }

    LaunchedEffect(walkNonce) {
        if (walkNonce > 0) {
            isWalking = true
            posAnim.snapTo(startPos)
            posAnim.animateTo(endPos, tween(1350, easing = FastOutSlowInEasing))
            isWalking = false
            if (!isMuted) {
                onSpeakExitLine(characterId)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDragBy(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        // Floating top-left X close target inside the system overlay
        Surface(
            onClick = onClose,
            shape = CircleShape,
            color = CarbonElevated.copy(alpha = 0.92f),
            border = BorderStroke(1.5.dp, character.accentColor),
            modifier = Modifier
                .padding(start = 12.dp, top = 20.dp)
                .size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Overlay schließen",
                    tint = SoftWhite
                )
            }
        }

        CompanionCharacter3DSprite(
            character = character,
            characterCenterPx = posAnim.value,
            targetCenterPx = xCenter,
            containerHeightPx = with(density) { 260.dp.toPx() },
            isWalking = isWalking,
            isPointing = !isWalking,
            isSpeaking = isSpeaking,
            facingRight = false
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CarbonElevated.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioCatalog.characters.forEach { profile ->
                        Surface(
                            onClick = { onSelectCharacter(profile.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (profile.id == characterId) profile.accentColor else VoidObsidian
                        ) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (profile.id == characterId) VoidObsidian else MutedSilver,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { walkNonce++ },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = "Lauf-Demo",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = "Ton umschalten",
                            tint = SoftWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
