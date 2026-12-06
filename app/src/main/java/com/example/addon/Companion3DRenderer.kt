package com.example.addon

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.model.CharacterProfile
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonGlass
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.LocalFormFactor
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VoidObsidian
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a pulsing neon target ring around the UI element (such as the top-left X)
 * so users see exactly where the 2nd-layer character is pointing.
 */
@Composable
fun TargetHighlightReticle(
    targetCenterPx: Offset,
    accentColor: Color,
    visible: Boolean
) {
    if (!visible) return
    val infiniteTransition = rememberInfiniteTransition(label = "target_reticle")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    val isWatch = LocalFormFactor.current == DeviceFormFactor.WATCH
    Canvas(modifier = Modifier.fillMaxSize()) {
        val baseRadius = (if (isWatch) 18.dp else 28.dp).toPx()
        drawCircle(
            color = accentColor.copy(alpha = ringAlpha * 0.35f),
            radius = baseRadius * pulse * 1.18f,
            center = targetCenterPx
        )
        drawCircle(
            color = accentColor.copy(alpha = ringAlpha),
            radius = baseRadius * pulse,
            center = targetCenterPx,
            style = Stroke(width = (if (isWatch) 2.dp else 3.dp).toPx())
        )
    }
}

/**
 * Renders the transparent crew character with 3D perspective depth scaling,
 * walk bounce + 3D lean, dynamic ground shadow, and an articulated pointing
 * arm + neon gloved hand aiming straight at [targetCenterPx].
 */
@Composable
fun CompanionCharacter3DSprite(
    character: CharacterProfile,
    characterCenterPx: Offset,
    targetCenterPx: Offset?,
    containerHeightPx: Float,
    isWalking: Boolean,
    isPointing: Boolean,
    isSpeaking: Boolean,
    facingRight: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "char_3d")

    val walkCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "walk_cycle"
    )

    val idleFloat by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_float"
    )

    val pointPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "point_pulse"
    )

    val depthFraction = (characterCenterPx.y / containerHeightPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
    // 3D depth scaling: larger in foreground (bottom), smaller further up in 3D space
    val depthScale = 0.78f + (depthFraction * 0.32f)

    val walkBounceDp = if (isWalking) -abs(sin(walkCycle)) * 12f else idleFloat
    val walkTiltZ = if (isWalking) sin(walkCycle) * 5.5f else 0f
    val walkYawY = if (isWalking) {
        cos(walkCycle) * 14f
    } else if (isSpeaking) {
        sin(idleFloat) * 6f
    } else {
        0f
    }
    val speakScale = if (isSpeaking) 1.03f + (abs(idleFloat) * 0.008f) else 1f
    val spriteFlipX = if (facingRight) 1f else -1f

    val formFactor = LocalFormFactor.current
    val isWatch = formFactor == DeviceFormFactor.WATCH
    val boxSizeDp = when (formFactor) {
        DeviceFormFactor.WATCH -> 74.dp
        DeviceFormFactor.PHONE -> 128.dp
        DeviceFormFactor.TABLET -> 142.dp
    }
    val boxSizePx = with(density) { boxSizeDp.toPx() }
    val halfBoxPx = boxSizePx / 2f

    // Shoulder pivot relative to character center (in root coordinates)
    val shoulderOffsetFromCenterPx = Offset(
        x = if (targetCenterPx != null && targetCenterPx.x < characterCenterPx.x) {
            -boxSizePx * 0.14f * depthScale
        } else {
            boxSizePx * 0.14f * depthScale
        },
        y = -boxSizePx * 0.21f * depthScale
    )
    val shoulderWorldPx = characterCenterPx + shoulderOffsetFromCenterPx

    val popScale = remember(character.id) { Animatable(0.75f) }
    androidx.compose.runtime.LaunchedEffect(character.id) {
        popScale.snapTo(0.72f)
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = characterCenterPx.x - halfBoxPx
                translationY = characterCenterPx.y - halfBoxPx + (walkBounceDp * density.density)
                scaleX = depthScale * speakScale * popScale.value
                scaleY = depthScale * speakScale * popScale.value
                rotationY = walkYawY
                rotationZ = walkTiltZ
                cameraDistance = 14f * density.density
            }
            .size(boxSizeDp),
        contentAlignment = Alignment.Center
    ) {
        // Dynamic 3D ground shadow directly below transparent character
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(
                    width = if (isWatch) 56.dp else 94.dp,
                    height = if (isWatch) 14.dp else 24.dp
                )
        ) {
            val bounceShrink = if (isWalking) 1f - (abs(sin(walkCycle)) * 0.24f) else 1f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VoidObsidian.copy(alpha = 0.56f),
                        character.accentColor.copy(alpha = 0.22f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(size.width * (1f - bounceShrink) / 2f, 0f),
                size = androidx.compose.ui.geometry.Size(size.width * bounceShrink, size.height)
            )
        }

        // Transparent character cutout (never wrapped in opaque circle)
        Image(
            painter = painterResource(character.drawableRes),
            contentDescription = character.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 10.dp)
                .graphicsLayer {
                    scaleX = spriteFlipX
                }
        )
    }

    // Articulated 3D pointing arm & gloved comic hand overlay aimed straight at targetCenterPx
    if (isPointing && targetCenterPx != null) {
        val dx = targetCenterPx.x - shoulderWorldPx.x
        val dy = targetCenterPx.y - shoulderWorldPx.y
        val angleRad = atan2(dy, dx)
        val distancePx = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
        val armReachPx = (distancePx * 0.68f).coerceIn(
            with(density) { (if (isWatch) 22.dp else 42.dp).toPx() },
            with(density) { (if (isWatch) 50.dp else 96.dp).toPx() }
        ) + (pointPulse * with(density) { (if (isWatch) 3.dp else 6.dp).toPx() })

        Canvas(modifier = Modifier.fillMaxSize()) {
            val dir = Offset(cos(angleRad), sin(angleRad))
            val perp = Offset(-dir.y, dir.x)
            val elbowPx = shoulderWorldPx + dir * (armReachPx * 0.45f) + perp * 6.dp.toPx()
            val wristPx = shoulderWorldPx + dir * (armReachPx * 0.80f)
            val fingerTipPx = shoulderWorldPx + dir * armReachPx

            // Soft glow along pointing ray
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        character.accentColor.copy(alpha = 0.45f),
                        character.accentColor.copy(alpha = 0.1f)
                    ),
                    start = fingerTipPx,
                    end = targetCenterPx
                ),
                start = fingerTipPx,
                end = targetCenterPx,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Stylized neon sleeve (3D shaded)
            drawLine(
                color = VoidObsidian.copy(alpha = 0.85f),
                start = shoulderWorldPx,
                end = elbowPx,
                strokeWidth = 14.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = character.accentColor,
                start = shoulderWorldPx,
                end = elbowPx,
                strokeWidth = 9.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = VoidObsidian.copy(alpha = 0.85f),
                start = elbowPx,
                end = wristPx,
                strokeWidth = 12.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = character.accentColor.copy(alpha = 0.92f),
                start = elbowPx,
                end = wristPx,
                strokeWidth = 7.5.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Neon wrist cuff
            drawCircle(
                color = character.accentColor,
                radius = 7.dp.toPx(),
                center = wristPx
            )

            // Comic gloved pointing hand + index finger aimed at target
            val palmCenter = wristPx + dir * 7.dp.toPx()
            val handPath = Path().apply {
                val p1 = palmCenter + perp * 7.dp.toPx() - dir * 2.dp.toPx()
                val p2 = palmCenter + perp * 4.dp.toPx() + dir * 7.dp.toPx()
                val tip = fingerTipPx + dir * 8.dp.toPx()
                val p3 = palmCenter - perp * 2.5.dp.toPx() + dir * 7.dp.toPx()
                val p4 = palmCenter - perp * 7.dp.toPx() - dir * 1.dp.toPx()
                moveTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(tip.x, tip.y)
                lineTo(p3.x, p3.y)
                lineTo(p4.x, p4.y)
                close()
            }
            drawPath(
                path = handPath,
                color = SoftWhite
            )
            drawPath(
                path = handPath,
                color = VoidObsidian,
                style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
            )
            // Highlight dot at fingertip
            drawCircle(
                color = character.accentColor,
                radius = 4.dp.toPx(),
                center = fingerTipPx + dir * 8.dp.toPx()
            )
        }
    }
}

@Composable
fun CompanionSpeechBubble(
    character: CharacterProfile,
    text: String,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean = false,
    isMuted: Boolean,
    onReplay: () -> Unit,
    onToggleMute: () -> Unit,
    tourStepNumber: Int = 0,
    tourTotalSteps: Int = 0,
    onNextTourStep: (() -> Unit)? = null,
    onStopTour: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (text.isBlank()) return
    val infiniteTransition = rememberInfiniteTransition(label = "voice_wave")
    val wave by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(280, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    val formFactor = LocalFormFactor.current
    val isWatch = formFactor == DeviceFormFactor.WATCH
    val minBubbleWidth = when (formFactor) {
        DeviceFormFactor.WATCH -> 132.dp
        DeviceFormFactor.PHONE -> 210.dp
        DeviceFormFactor.TABLET -> 230.dp
    }
    val maxBubbleWidth = when (formFactor) {
        DeviceFormFactor.WATCH -> 192.dp
        DeviceFormFactor.PHONE -> 285.dp
        DeviceFormFactor.TABLET -> 320.dp
    }

    Surface(
        modifier = modifier.widthIn(min = minBubbleWidth, max = maxBubbleWidth),
        shape = RoundedCornerShape(if (isWatch) 16.dp else 20.dp),
        color = CarbonElevated.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, character.accentColor.copy(alpha = 0.85f)),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (isWatch) 10.dp else 14.dp,
                vertical = if (isWatch) 6.dp else 10.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (isWatch) 4.dp else 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(character.accentColor)
                    )
                    Text(
                        text = if (tourTotalSteps > 0) {
                            "${character.name} · Szene $tourStepNumber/$tourTotalSteps"
                        } else {
                            "${character.name} · ${character.voiceProfile.voiceName}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = character.accentColor
                    )
                }

                if (isLoadingVoice && !isMuted) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = character.accentColor
                    )
                } else if (isSpeaking && !isMuted) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0.55f, 1.0f, 0.72f, 0.9f).forEachIndexed { idx, factor ->
                            val barH = (6f + (10f * factor * if (idx % 2 == 0) wave else (1.25f - wave)))
                                .coerceIn(4f, 16f)
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(barH.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(character.accentColor)
                            )
                        }
                    }
                }
            }

            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftWhite
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (tourTotalSteps > 0 && onNextTourStep != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onNextTourStep,
                            shape = RoundedCornerShape(50),
                            color = character.accentColor,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Weiter",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VoidObsidian
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Nächste Trailer-Szene",
                                    tint = VoidObsidian,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        if (onStopTour != null) {
                            IconButton(
                                onClick = onStopTour,
                                modifier = Modifier
                                    .size(36.dp)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tour beenden",
                                    tint = MutedSilver,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onReplay,
                        modifier = Modifier
                            .size(36.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Nochmal sprechen",
                            tint = character.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .size(36.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = if (isMuted) "Stimme aktivieren" else "Stumm schalten",
                            tint = if (isMuted) MutedSilver else SoftWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
