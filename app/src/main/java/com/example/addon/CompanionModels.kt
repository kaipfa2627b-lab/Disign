package com.example.addon

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

/**
 * Registers UI targets inside any host app so 2nd-layer Companion characters
 * can walk to exact button coordinates and point at them dynamically.
 */
@Stable
class CompanionAnchorRegistry {
    private val anchors = mutableStateMapOf<String, Rect>()

    fun register(anchorId: String, bounds: Rect) {
        if (!bounds.isEmpty) {
            anchors[anchorId] = bounds
        }
    }

    fun unregister(anchorId: String) {
        anchors.remove(anchorId)
    }

    fun getBounds(anchorId: String): Rect? = anchors[anchorId]

    fun allAnchorIds(): List<String> = anchors.keys.toList()
}

fun Modifier.companionAnchor(
    anchorId: String,
    registry: CompanionAnchorRegistry
): Modifier = this.onGloballyPositioned { coordinates ->
    if (coordinates.isAttached) {
        registry.register(anchorId, coordinates.boundsInRoot())
    }
}

enum class CompanionPhase {
    HIDDEN,
    POPUP_IDLE,
    WALKING,
    POINTING_AND_SPEAKING,
    FREE_ROAM
}

/**
 * Extensible step definition: later tours can attach arbitrary explanations,
 * start positions, target UI anchors, and characters without changing the engine.
 */
data class CompanionGuideStep(
    val stepId: String,
    val characterId: String,
    val targetAnchorId: String,
    val startNormalized: Offset = Offset(0.14f, 0.84f),
    val fallbackTargetNormalized: Offset = Offset(0.10f, 0.08f),
    val customSpeechText: String? = null
)

data class CompanionOverlayState(
    val isVisible: Boolean = false,
    val activeCharacterId: String = "shankzz",
    val phase: CompanionPhase = CompanionPhase.HIDDEN,
    val startNormalized: Offset = Offset(0.14f, 0.84f),
    val targetAnchorId: String? = null,
    val manualTargetNormalized: Offset? = null,
    val speechText: String = "",
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false,
    val isFreeRoamActive: Boolean = false,
    val showControlPanel: Boolean = false,
    val stepQueue: List<CompanionGuideStep> = emptyList(),
    val stepIndex: Int = 0,
    val actionNonce: Long = 0L
)
