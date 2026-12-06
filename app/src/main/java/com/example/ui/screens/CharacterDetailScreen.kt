package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.StudioCatalog
import com.example.ui.components.CharacterArtwork
import com.example.ui.components.ShankzzGlassCard
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VoidObsidian
import com.example.ui.viewmodel.StudioUiModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterDetailScreen(
    characterId: String,
    studioModel: StudioUiModel,
    onBack: () -> Unit,
    onSetFeatured: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTestCompanionDemo: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val character = remember(characterId) { StudioCatalog.characterById(characterId) }
    val isFeatured = studioModel.featuredCharacterId == character.id
    val isFavorite = studioModel.favoriteCharacterIds.contains(character.id)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Zurück",
                        tint = SoftWhite
                    )
                }
                IconButton(
                    onClick = { onToggleFavorite(character.id) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorit umschalten",
                        tint = if (isFavorite) NeonMagenta else MutedSilver
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CharacterArtwork(
                    drawableRes = character.drawableRes,
                    contentDescription = character.name,
                    accentColor = character.accentColor,
                    neonGlowEnabled = studioModel.neonGlowEnabled,
                    modifier = Modifier.size(230.dp)
                )
            }

            ShankzzGlassCard(
                accentColor = character.accentColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${character.role} · Stimme: ${character.voiceProfile.voiceName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = character.accentColor
                    )
                    Text(
                        text = character.name,
                        style = MaterialTheme.typography.displaySmall,
                        color = SoftWhite
                    )
                    Text(
                        text = character.tagline,
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftWhite
                    )
                    Text(
                        text = character.bio,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedSilver
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        character.traits.forEach { trait ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = character.accentColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = trait,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SoftWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Echte KI-Stimme: ${character.voiceProfile.geminiVoiceName} (${character.voiceProfile.speakingStyleHint})",
                        style = MaterialTheme.typography.labelLarge,
                        color = character.accentColor
                    )
                    Text(
                        text = "Intro: „${character.voiceProfile.introLine}“",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver
                    )

                    Button(
                        onClick = { onTestCompanionDemo(character.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = character.accentColor,
                            contentColor = VoidObsidian
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("test_companion_walk_button")
                    ) {
                        Text(
                            text = "Auf 2. Ebene: Zum X laufen & sprechen",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Button(
                        onClick = { onSetFeatured(character.id) },
                        enabled = !isFeatured,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = character.accentColor.copy(alpha = 0.85f),
                            contentColor = VoidObsidian,
                            disabledContainerColor = character.accentColor.copy(alpha = 0.24f),
                            disabledContentColor = SoftWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("set_featured_button")
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isFeatured) "Aktiver Studio-Hero" else "Als Hero aktivieren",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
