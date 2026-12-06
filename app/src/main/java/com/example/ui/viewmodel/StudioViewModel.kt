package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.AuraTone
import com.example.model.IconFrameStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StudioUiModel(
    val featuredCharacterId: String = "shankzz",
    val activeAuraTone: AuraTone = AuraTone.SPECTRUM,
    val smokeIntensity: Float = 0.85f,
    val neonGlowEnabled: Boolean = true,
    val iconFrameStyle: IconFrameStyle = IconFrameStyle.NEON_GLASS,
    val favoriteCharacterIds: Set<String> = setOf("shankzz"),
    val favoriteIconIds: Set<String> = setOf("beats", "spray"),
    val dockIconIds: List<String> = listOf("beats", "spray", "snap", "crew")
)

class StudioViewModel : ViewModel() {

    private val _studioModel = MutableStateFlow(StudioUiModel())
    val studioModel: StateFlow<StudioUiModel> = _studioModel.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun selectFeaturedCharacter(characterId: String) {
        _studioModel.update { it.copy(featuredCharacterId = characterId) }
        _statusMessage.value = "Hero-Charakter im Trailer gewechselt."
    }

    fun setAuraTone(tone: AuraTone) {
        _studioModel.update { it.copy(activeAuraTone = tone) }
    }

    fun setSmokeIntensity(intensity: Float) {
        val clamped = intensity.coerceIn(0.25f, 1.0f)
        _studioModel.update { it.copy(smokeIntensity = clamped) }
    }

    fun setNeonGlowEnabled(enabled: Boolean) {
        _studioModel.update { it.copy(neonGlowEnabled = enabled) }
    }

    fun setIconFrameStyle(style: IconFrameStyle) {
        _studioModel.update { it.copy(iconFrameStyle = style) }
    }

    fun toggleFavoriteCharacter(characterId: String) {
        _studioModel.update { current ->
            val updated = current.favoriteCharacterIds.toMutableSet()
            if (!updated.add(characterId)) {
                updated.remove(characterId)
            }
            current.copy(favoriteCharacterIds = updated.take(10).toSet())
        }
    }

    fun toggleFavoriteIcon(iconId: String) {
        _studioModel.update { current ->
            val updated = current.favoriteIconIds.toMutableSet()
            if (!updated.add(iconId)) {
                updated.remove(iconId)
            }
            current.copy(favoriteIconIds = updated.take(20).toSet())
        }
    }

    fun toggleDockIcon(iconId: String) {
        _studioModel.update { current ->
            val list = current.dockIconIds.toMutableList()
            if (list.contains(iconId)) {
                if (list.size > 1) {
                    list.remove(iconId)
                } else {
                    _statusMessage.value = "Mindestens 1 Icon bleibt im Dock."
                }
            } else {
                if (list.size >= 4) {
                    list.removeAt(0)
                }
                list.add(iconId)
            }
            current.copy(dockIconIds = list)
        }
    }

    fun resetDefaults() {
        _studioModel.value = StudioUiModel()
        _statusMessage.value = "Trailer-Design auf Standard zurückgesetzt."
    }
}
