package com.example.addon

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.StudioCatalog
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonGlass
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.LocalFormFactor
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.VoidObsidian
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Reusable 2nd-layer Add-on host container.
 * Any external Android/Compose app can wrap its root UI inside [ShankzzCompanionHost],
 * tag UI buttons with `Modifier.companionAnchor("exit_app", controller.anchorRegistry)`,
 * and let all 6 transparent 3D characters walk, point, and speak across Layer 2.
 */
@Composable
fun ShankzzCompanionHost(
    controller: CompanionOverlayController,
    modifier: Modifier = Modifier,
    content: @Composable (CompanionAnchorRegistry) -> Unit
) {
    val state by controller.state.collectAsStateWithLifecycle()
    val isSpeaking by controller.isSpeaking.collectAsStateWithLifecycle()
    val isLoadingVoice by controller.isLoadingVoice.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        // Layer 1: Host Application
        content(controller.anchorRegistry)

        // Layer 2: Full-Screen Transparent Companion Add-on Overlay
        if (state.isVisible && state.phase != CompanionPhase.HIDDEN) {
            CompanionSecondLayer(
                state = state,
                isSpeaking = isSpeaking,
                isLoadingVoice = isLoadingVoice,
                controller = controller
            )
        } else {
            val isWatch = LocalFormFactor.current == DeviceFormFactor.WATCH
            // Subtle launcher pill when Layer 2 is minimized
            Surface(
                onClick = { controller.showPopup() },
                shape = RoundedCornerShape(50),
                color = CarbonElevated.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(if (isWatch) Alignment.BottomCenter else Alignment.BottomStart)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(
                        start = if (isWatch) 0.dp else 12.dp,
                        bottom = if (isWatch) 12.dp else 84.dp
                    )
                    .minimumInteractiveComponentSize()
                    .testTag("companion_summon_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Guide",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanionSecondLayer(
    state: CompanionOverlayState,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    controller: CompanionOverlayController
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val formFactor = LocalFormFactor.current
    val isWatch = formFactor == DeviceFormFactor.WATCH
    val character = remember(state.activeCharacterId) {
        StudioCatalog.characterById(state.activeCharacterId)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
        val navBarBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()

        val marginX = with(density) { (if (isWatch) 36.dp else 64.dp).toPx() }
        val minX = marginX
        val maxX = (widthPx - marginX).coerceAtLeast(minX + 1f)
        val minY = statusBarTopPx + with(density) { (if (isWatch) 26.dp else 32.dp).toPx() }
        val maxY = (heightPx - navBarBottomPx - with(density) { (if (isWatch) 38.dp else 96.dp).toPx() })
            .coerceAtLeast(minY + 1f)

        val animatedPos = remember {
            Animatable(
                Offset(widthPx * 0.16f, heightPx * 0.80f),
                Offset.VectorConverter
            )
        }
        var facingRight by remember { mutableStateOf(true) }

        val targetAnchorBounds = state.targetAnchorId?.let { controller.anchorRegistry.getBounds(it) }
        val targetCenterPx: Offset? = when {
            targetAnchorBounds != null -> targetAnchorBounds.center
            state.manualTargetNormalized != null -> Offset(
                state.manualTargetNormalized.x * widthPx,
                state.manualTargetNormalized.y * heightPx
            )
            state.targetAnchorId == "exit_app" -> Offset(
                with(density) { (if (isWatch) 48.dp else 40.dp).toPx() },
                statusBarTopPx + with(density) { (if (isWatch) 32.dp else 30.dp).toPx() }
            )
            else -> null
        }

        // Compute optimal stand point beside target so shoulder sits higher and hand points diagonally down at X
        val desiredStandPx: Offset = if (targetCenterPx != null) {
            val standOffsetX = if (targetCenterPx.x < widthPx * 0.5f) {
                with(density) { (if (isWatch) 50.dp else 84.dp).toPx() }
            } else {
                -with(density) { (if (isWatch) 50.dp else 84.dp).toPx() }
            }
            val standOffsetY = if (targetCenterPx.y < heightPx * 0.35f) {
                with(density) { (if (isWatch) 2.dp else 4.dp).toPx() }
            } else {
                -with(density) { (if (isWatch) 20.dp else 36.dp).toPx() }
            }
            Offset(
                x = (targetCenterPx.x + standOffsetX).coerceIn(minX, maxX),
                y = (targetCenterPx.y + standOffsetY).coerceIn(minY, maxY)
            )
        } else {
            Offset(
                x = (state.startNormalized.x * widthPx).coerceIn(minX, maxX),
                y = (state.startNormalized.y * heightPx).coerceIn(minY, maxY)
            )
        }

        // Trigger 3D walk animation whenever actionNonce changes
        LaunchedEffect(state.actionNonce, state.phase, desiredStandPx) {
            if (state.phase == CompanionPhase.WALKING) {
                val startPx = Offset(
                    x = (state.startNormalized.x * widthPx).coerceIn(minX, maxX),
                    y = (state.startNormalized.y * heightPx).coerceIn(minY, maxY)
                )
                if (state.targetAnchorId == "exit_app" && state.stepIndex == 0) {
                    animatedPos.snapTo(startPx)
                }
                val dx = desiredStandPx.x - animatedPos.value.x
                facingRight = if (targetCenterPx != null) {
                    targetCenterPx.x >= desiredStandPx.x
                } else {
                    dx >= 0f
                }
                animatedPos.animateTo(
                    targetValue = desiredStandPx,
                    animationSpec = tween(durationMillis = 1650, easing = FastOutSlowInEasing)
                )
                if (targetCenterPx != null) {
                    facingRight = targetCenterPx.x >= animatedPos.value.x
                }
                controller.onWalkArrived()
            } else if (state.phase == CompanionPhase.POPUP_IDLE) {
                val popPx = Offset(
                    x = (state.startNormalized.x * widthPx).coerceIn(minX, maxX),
                    y = (state.startNormalized.y * heightPx).coerceIn(minY, maxY)
                )
                animatedPos.animateTo(
                    targetValue = popPx,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                )
            }
        }

        // Autonomous Free-Roam loop across the entire 2nd layer
        LaunchedEffect(state.isFreeRoamActive, state.activeCharacterId) {
            if (!state.isFreeRoamActive) return@LaunchedEffect
            val waypoints = listOf(
                Offset(0.16f, 0.80f),
                Offset(0.78f, 0.72f),
                Offset(0.75f, 0.25f),
                Offset(0.28f, 0.14f)
            )
            var idx = 0
            while (state.isFreeRoamActive) {
                val wp = waypoints[idx % waypoints.size]
                val nextPx = Offset(
                    x = (wp.x * widthPx).coerceIn(minX, maxX),
                    y = (wp.y * heightPx).coerceIn(minY, maxY)
                )
                facingRight = nextPx.x >= animatedPos.value.x
                animatedPos.animateTo(
                    targetValue = nextPx,
                    animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing)
                )
                val line = character.voiceProfile.roamLines.getOrNull(idx % character.voiceProfile.roamLines.size)
                    ?: character.voiceProfile.introLine
                controller.voiceEngine.speak(
                    text = line,
                    profile = character.voiceProfile,
                    isMuted = state.isMuted
                )
                delay(2400L)
                idx++
            }
        }

        val isWalkingNow = state.phase == CompanionPhase.WALKING ||
            (state.isFreeRoamActive && animatedPos.isRunning)
        val isPointingNow = state.phase == CompanionPhase.POINTING_AND_SPEAKING && targetCenterPx != null

        // Tap anywhere in Free-Roam mode to send the character walking there
        if (state.isFreeRoamActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(widthPx, heightPx) {
                        detectTapGestures { tapOffset ->
                            controller.walkToNormalizedPoint(
                                targetNormalized = Offset(
                                    x = tapOffset.x / widthPx.coerceAtLeast(1f),
                                    y = tapOffset.y / heightPx.coerceAtLeast(1f)
                                )
                            )
                        }
                    }
            )
        }

        // Pulsing ring around target (e.g. X exit button)
        if (targetCenterPx != null && (state.phase == CompanionPhase.POINTING_AND_SPEAKING || state.phase == CompanionPhase.WALKING)) {
            TargetHighlightReticle(
                targetCenterPx = targetCenterPx,
                accentColor = character.accentColor,
                visible = true
            )
        }

        // 3D Transparent Character + Pointing Arm
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            CompanionCharacter3DSprite(
                character = character,
                characterCenterPx = animatedPos.value,
                targetCenterPx = targetCenterPx,
                containerHeightPx = heightPx,
                isWalking = isWalkingNow,
                isPointing = isPointingNow,
                isSpeaking = isSpeaking,
                facingRight = facingRight
            )

            // Invisible drag handle over the character sprite so users can also drag them freely
            val handleSizeDp = if (isWatch) 72.dp else 116.dp
            val halfHandlePx = with(density) { (handleSizeDp / 2f).toPx() }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (animatedPos.value.x - halfHandlePx).roundToInt(),
                            (animatedPos.value.y - halfHandlePx).roundToInt()
                        )
                    }
                    .size(handleSizeDp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val next = Offset(
                                    x = (animatedPos.value.x + dragAmount.x).coerceIn(minX, maxX),
                                    y = (animatedPos.value.y + dragAmount.y).coerceIn(minY, maxY)
                                )
                                facingRight = dragAmount.x >= 0f
                                animatedPos.snapTo(next)
                            }
                        }
                    }
                    .pointerInput(character.id) {
                        detectTapGestures {
                            controller.replaySpeech()
                        }
                    }
            )

            // Speech bubble anchored smartly inside screen bounds
            val bubbleOffsetPx = remember(animatedPos.value, widthPx, heightPx, isWatch) {
                val bubbleW = with(density) { (if (isWatch) 172.dp else 250.dp).toPx() }
                val pad = with(density) { (if (isWatch) 10.dp else 12.dp).toPx() }
                val bx = (animatedPos.value.x - bubbleW * (if (isWatch) 0.5f else 0.3f))
                    .coerceIn(pad, (widthPx - bubbleW - pad).coerceAtLeast(pad + 4f))
                val by = if (animatedPos.value.y < heightPx * 0.44f) {
                    (animatedPos.value.y + with(density) { (if (isWatch) 42.dp else 68.dp).toPx() })
                        .coerceAtMost((heightPx - with(density) { (if (isWatch) 92.dp else 130.dp).toPx() }).coerceAtLeast(statusBarTopPx + 8f))
                } else {
                    (animatedPos.value.y - with(density) { (if (isWatch) 110.dp else 172.dp).toPx() })
                        .coerceAtLeast(statusBarTopPx + 12f)
                }
                Offset(bx, by)
            }

            if ((state.phase == CompanionPhase.POINTING_AND_SPEAKING || state.phase == CompanionPhase.POPUP_IDLE) && state.speechText.isNotBlank()) {
                CompanionSpeechBubble(
                    character = character,
                    text = state.speechText,
                    isSpeaking = isSpeaking,
                    isLoadingVoice = isLoadingVoice,
                    isMuted = state.isMuted,
                    onReplay = { controller.replaySpeech() },
                    onToggleMute = { controller.toggleMute() },
                    tourStepNumber = if (state.stepQueue.isNotEmpty()) state.stepIndex + 1 else 0,
                    tourTotalSteps = state.stepQueue.size,
                    onNextTourStep = { controller.nextTourStep() },
                    onStopTour = { controller.stopTour() },
                    modifier = Modifier.offset {
                        IntOffset(bubbleOffsetPx.x.roundToInt(), bubbleOffsetPx.y.roundToInt())
                    }
                )
            }
        }

        // Compact floating 2nd-layer Add-on control pill & expandable switcher
        Column(
            modifier = Modifier
                .align(if (isWatch) Alignment.BottomCenter else Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(
                    end = if (isWatch) 0.dp else 12.dp,
                    bottom = if (isWatch) 12.dp else 84.dp
                ),
            horizontalAlignment = if (isWatch) Alignment.CenterHorizontally else Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(
                visible = state.showControlPanel,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CarbonGlass.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.padding(start = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Add-on 2. Ebene",
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftWhite
                            )
                            IconButton(
                                onClick = { controller.setVisible(false) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Add-on ausblenden",
                                    tint = MutedSilver
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StudioCatalog.characters.forEach { profile ->
                                val selected = profile.id == state.activeCharacterId
                                Surface(
                                    onClick = { controller.switchCharacter(profile.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) CarbonElevated else ColorTransparent,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) profile.accentColor else SurfaceStroke
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Image(
                                            painter = painterResource(profile.drawableRes),
                                            contentDescription = profile.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Text(
                                            text = profile.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) SoftWhite else MutedSilver
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { controller.launchExitDemo(state.activeCharacterId) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = character.accentColor,
                                    contentColor = VoidObsidian
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("addon_walk_to_x_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.DirectionsWalk,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Zum X laufen", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { controller.toggleFreeRoam() },
                                border = BorderStroke(
                                    1.dp,
                                    if (state.isFreeRoamActive) character.accentColor else SurfaceStroke
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("addon_freeroam_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Explore,
                                    contentDescription = null,
                                    tint = if (state.isFreeRoamActive) character.accentColor else SoftWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.isFreeRoamActive) "Roam an" else "Frei laufen",
                                    color = SoftWhite,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = { controller.launchExitDemo(state.activeCharacterId) },
                    shape = RoundedCornerShape(50),
                    color = character.accentColor,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quick_walk_to_x_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = "Zum X laufen",
                            tint = VoidObsidian,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "X zeigen",
                            style = MaterialTheme.typography.labelLarge,
                            color = VoidObsidian
                        )
                    }
                }

                Surface(
                    onClick = { controller.toggleControlPanel() },
                    shape = RoundedCornerShape(50),
                    color = CarbonElevated.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("companion_controls_pill")
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Add-on Steuerung",
                            tint = SoftWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private val ColorTransparent = androidx.compose.ui.graphics.Color.Transparent
