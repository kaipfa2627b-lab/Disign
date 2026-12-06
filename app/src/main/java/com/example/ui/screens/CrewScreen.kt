package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CharacterProfile
import com.example.model.StudioCatalog
import com.example.ui.components.CharacterArtwork
import com.example.ui.components.ShankzzGlassCard
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.LocalFormFactor
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VoidObsidian
import com.example.ui.viewmodel.StudioUiModel

@Composable
fun CrewScreen(
    studioModel: StudioUiModel,
    onSelectCharacter: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSetFeatured: (String) -> Unit,
    onTestCompanionDemo: (String) -> Unit,
    onPreviewVoice: (String) -> Unit = onTestCompanionDemo
) {
    val formFactor = LocalFormFactor.current
    val isTablet = formFactor == DeviceFormFactor.TABLET
    var selectedTabletCharacterId by remember(studioModel.featuredCharacterId) {
        mutableStateOf(studioModel.featuredCharacterId)
    }
    val featured = remember(studioModel.featuredCharacterId) {
        StudioCatalog.characterById(studioModel.featuredCharacterId)
    }

    if (isTablet) {
        // Tablet Canonical List-Detail Layout
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 158.dp),
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(bottom = 84.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = stringResource(R.string.section_characters),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SoftWhite,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(StudioCatalog.characters, key = { it.id }) { character ->
                    CharacterGridCard(
                        character = character,
                        isFeatured = character.id == studioModel.featuredCharacterId,
                        isSelected = character.id == selectedTabletCharacterId,
                        isFavorite = studioModel.favoriteCharacterIds.contains(character.id),
                        neonGlowEnabled = studioModel.neonGlowEnabled,
                        onOpen = { selectedTabletCharacterId = character.id },
                        onToggleFavorite = { onToggleFavorite(character.id) },
                        onSetFeatured = { onSetFeatured(character.id) },
                        onTestDemo = { onTestCompanionDemo(character.id) }
                    )
                }
            }

            // Right Detail Pane
            val inspected = remember(selectedTabletCharacterId) {
                StudioCatalog.characterById(selectedTabletCharacterId)
            }
            TabletCharacterDetailPane(
                character = inspected,
                isFeatured = inspected.id == studioModel.featuredCharacterId,
                isFavorite = studioModel.favoriteCharacterIds.contains(inspected.id),
                neonGlowEnabled = studioModel.neonGlowEnabled,
                onToggleFavorite = { onToggleFavorite(inspected.id) },
                onSetFeatured = { onSetFeatured(inspected.id) },
                onPreviewVoice = { onPreviewVoice(inspected.id) },
                onTestDemo = { onTestCompanionDemo(inspected.id) },
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
            )
        }
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 164.dp),
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ShankzzGlassCard(
                        accentColor = featured.accentColor,
                        onClick = { onSelectCharacter(featured.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CharacterArtwork(
                                drawableRes = featured.drawableRes,
                                contentDescription = featured.name,
                                accentColor = featured.accentColor,
                                neonGlowEnabled = studioModel.neonGlowEnabled,
                                modifier = Modifier.size(136.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = featured.accentColor.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "ACTIVE HERO · ${featured.voiceProfile.geminiVoiceName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = featured.accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = featured.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = SoftWhite
                                )
                                Text(
                                    text = featured.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = stringResource(R.string.section_characters),
                        style = MaterialTheme.typography.titleLarge,
                        color = SoftWhite,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(StudioCatalog.characters, key = { it.id }) { character ->
                    CharacterGridCard(
                        character = character,
                        isFeatured = character.id == studioModel.featuredCharacterId,
                        isSelected = false,
                        isFavorite = studioModel.favoriteCharacterIds.contains(character.id),
                        neonGlowEnabled = studioModel.neonGlowEnabled,
                        onOpen = { onSelectCharacter(character.id) },
                        onToggleFavorite = { onToggleFavorite(character.id) },
                        onSetFeatured = { onSetFeatured(character.id) },
                        onTestDemo = { onTestCompanionDemo(character.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TabletCharacterDetailPane(
    character: CharacterProfile,
    isFeatured: Boolean,
    isFavorite: Boolean,
    neonGlowEnabled: Boolean,
    onToggleFavorite: () -> Unit,
    onSetFeatured: () -> Unit,
    onPreviewVoice: () -> Unit,
    onTestDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    ShankzzGlassCard(
        accentColor = character.accentColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${character.role} · ${character.voiceProfile.voiceName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = character.accentColor
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorit",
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
                    neonGlowEnabled = neonGlowEnabled,
                    modifier = Modifier.size(180.dp)
                )
            }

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

            Button(
                onClick = onTestDemo,
                colors = ButtonDefaults.buttonColors(
                    containerColor = character.accentColor,
                    contentColor = VoidObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Auf 2. Ebene: Zum X laufen & sprechen")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPreviewVoice,
                    border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = character.accentColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Stimme", color = SoftWhite)
                }
                Button(
                    onClick = onSetFeatured,
                    enabled = !isFeatured,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = character.accentColor.copy(alpha = 0.85f),
                        contentColor = VoidObsidian,
                        disabledContainerColor = character.accentColor.copy(alpha = 0.24f),
                        disabledContentColor = SoftWhite
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isFeatured) "Aktiv" else "Als Hero")
                }
            }
        }
    }
}

@Composable
private fun CharacterGridCard(
    character: CharacterProfile,
    isFeatured: Boolean,
    isSelected: Boolean,
    isFavorite: Boolean,
    neonGlowEnabled: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSetFeatured: () -> Unit,
    onTestDemo: () -> Unit
) {
    ShankzzGlassCard(
        accentColor = if (isFeatured || isSelected) character.accentColor else character.accentColor.copy(alpha = 0.45f),
        onClick = onOpen,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("character_card_${character.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isFeatured) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Aktiver Hero",
                        tint = character.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Aus Favoriten entfernen" else "Als Favorit markieren",
                        tint = if (isFavorite) NeonMagenta else MutedSilver
                    )
                }
            }

            CharacterArtwork(
                drawableRes = character.drawableRes,
                contentDescription = character.name,
                accentColor = character.accentColor,
                neonGlowEnabled = neonGlowEnabled,
                modifier = Modifier.size(120.dp)
            )

            Text(
                text = character.name,
                style = MaterialTheme.typography.titleMedium,
                color = SoftWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${character.role} · ${character.voiceProfile.geminiVoiceName}",
                style = MaterialTheme.typography.bodyMedium,
                color = character.accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onSetFeatured,
                enabled = !isFeatured,
                colors = ButtonDefaults.buttonColors(
                    containerColor = character.accentColor,
                    contentColor = VoidObsidian,
                    disabledContainerColor = character.accentColor.copy(alpha = 0.22f),
                    disabledContentColor = SoftWhite
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Text(
                    text = if (isFeatured) "Aktiv" else "Als Hero",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedButton(
                onClick = onTestDemo,
                border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.6f)),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("crew_demo_${character.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    contentDescription = null,
                    tint = character.accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "X zeigen",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
