package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.addon.CompanionAnchorRegistry
import com.example.addon.CompanionGuideStep
import com.example.addon.CompanionOverlayState
import com.example.addon.companionAnchor
import com.example.model.AuraTone
import com.example.model.IconFrameStyle
import com.example.model.StudioCatalog
import com.example.ui.components.CharacterArtwork
import com.example.ui.components.DesignIconBadge
import com.example.ui.components.MainTab
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonGlass
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.VoidObsidian
import com.example.ui.viewmodel.StudioUiModel

/**
 * Watch-native Neon-Smoke Companion & Design Trailer experience.
 * Designed for circular and compact square Android Watches, preserving
 * the exact same 3D walk-to-X, real Gemini voices, Aura customization,
 * 6 crew characters, and 12 custom vector icons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WatchCompanionExperience(
    studioModel: StudioUiModel,
    companionState: CompanionOverlayState,
    anchorRegistry: CompanionAnchorRegistry,
    onExitClick: () -> Unit,
    onStartFullTrailer: (List<CompanionGuideStep>) -> Unit,
    onLaunchExitDemo: (String) -> Unit,
    onPreviewCharacter: (String) -> Unit,
    onSelectAuraTone: (AuraTone) -> Unit,
    onSelectFrameStyle: (IconFrameStyle) -> Unit,
    onToggleCompanionVisible: (Boolean) -> Unit,
    onToggleFreeRoam: () -> Unit,
    onToggleMute: () -> Unit,
    onSwitchToPhoneLayout: (() -> Unit)? = null
) {
    var activeTab by remember { mutableStateOf(MainTab.TRAILER) }
    val featured = remember(studioModel.featuredCharacterId) {
        StudioCatalog.characterById(studioModel.featuredCharacterId)
    }
    val accentColor = studioModel.activeAuraTone.primaryColor

    val watchTrailerSteps = remember {
        listOf(
            CompanionGuideStep(
                stepId = "watch_exit",
                characterId = "shankzz",
                targetAnchorId = "exit_app",
                startNormalized = Offset(0.20f, 0.80f),
                customSpeechText = "Hier oben beendest du die App, wenn du auf das X drückst."
            ),
            CompanionGuideStep(
                stepId = "watch_aura",
                characterId = "blub",
                targetAnchorId = "watch_primary_card",
                startNormalized = Offset(0.75f, 0.72f),
                customSpeechText = "Das komplette Neon-Smoke Design funktioniert auch auf deiner Uhr!"
            ),
            CompanionGuideStep(
                stepId = "watch_voice",
                characterId = "spark",
                targetAnchorId = "watch_primary_card",
                startNormalized = Offset(0.20f, 0.78f),
                customSpeechText = "Jeder Charakter läuft in 3D über das Zifferblatt und spricht mit echter Stimme."
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Watch Top Header with X Exit Anchor (kept safe inside round bezel)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onExitClick,
                shape = CircleShape,
                color = CarbonGlass.copy(alpha = 0.92f),
                border = BorderStroke(1.2.dp, DangerCoral.copy(alpha = 0.75f)),
                modifier = Modifier
                    .companionAnchor("exit_app", anchorRegistry)
                    .size(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("watch_exit_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.exit_app_desc),
                        tint = SoftWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = activeTab.label,
                style = MaterialTheme.typography.titleMedium,
                color = accentColor
            )

            Surface(
                onClick = { onLaunchExitDemo(featured.id) },
                shape = CircleShape,
                color = accentColor,
                modifier = Modifier
                    .size(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("watch_quick_demo")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        contentDescription = "3D Demo",
                        tint = VoidObsidian,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Compact Watch Tab Switcher
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Surface(
                    onClick = { activeTab = tab },
                    shape = CircleShape,
                    color = if (selected) accentColor else CarbonElevated.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, if (selected) accentColor else SurfaceStroke),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = if (selected) VoidObsidian else SoftWhite,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(18.dp)
                    )
                }
            }
        }

        when (activeTab) {
            MainTab.TRAILER -> {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CarbonGlass.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .companionAnchor("watch_primary_card", anchorRegistry)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CharacterArtwork(
                            drawableRes = featured.drawableRes,
                            contentDescription = featured.name,
                            accentColor = featured.accentColor,
                            neonGlowEnabled = studioModel.neonGlowEnabled,
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            text = "Shankzz Watch Trailer",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftWhite,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "3D-Walk, echte Stimmen & Neon-Smoke auf der Uhr.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { onStartFullTrailer(watchTrailerSteps) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = VoidObsidian
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Trailer", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val tones = AuraTone.entries
                                val next = tones[(tones.indexOf(studioModel.activeAuraTone) + 1) % tones.size]
                                onSelectAuraTone(next)
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Brush, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Aura: ${studioModel.activeAuraTone.label}", color = SoftWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            MainTab.CREW -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioCatalog.characters.forEach { character ->
                        Surface(
                            onClick = { onPreviewCharacter(character.id) },
                            shape = CircleShape,
                            color = CarbonGlass.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CharacterArtwork(
                                    drawableRes = character.drawableRes,
                                    contentDescription = character.name,
                                    accentColor = character.accentColor,
                                    neonGlowEnabled = studioModel.neonGlowEnabled,
                                    modifier = Modifier.size(40.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = character.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SoftWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = character.voiceProfile.geminiVoiceName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = character.accentColor,
                                        maxLines = 1
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Stimme testen",
                                    tint = character.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            MainTab.ICONS -> {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CarbonGlass.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val styles = IconFrameStyle.entries
                                val next = styles[(styles.indexOf(studioModel.iconFrameStyle) + 1) % styles.size]
                                onSelectFrameStyle(next)
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.GridView, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(studioModel.iconFrameStyle.label, color = SoftWhite, maxLines = 1)
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StudioCatalog.icons.forEach { iconSpec ->
                                DesignIconBadge(
                                    iconSpec = iconSpec,
                                    frameStyle = studioModel.iconFrameStyle,
                                    isSelected = studioModel.dockIconIds.contains(iconSpec.id),
                                    showLabel = false
                                )
                            }
                        }
                    }
                }
            }

            MainTab.STUDIO -> {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CarbonGlass.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("2. Ebene", style = MaterialTheme.typography.labelLarge, color = SoftWhite)
                            Switch(
                                checked = companionState.isVisible,
                                onCheckedChange = onToggleCompanionVisible,
                                colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = NeonCyan)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Free Roam", style = MaterialTheme.typography.labelLarge, color = SoftWhite)
                            Switch(
                                checked = companionState.isFreeRoamActive,
                                onCheckedChange = { onToggleFreeRoam() },
                                colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = accentColor)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Gemini Ton", style = MaterialTheme.typography.labelLarge, color = SoftWhite)
                            Switch(
                                checked = !companionState.isMuted,
                                onCheckedChange = { onToggleMute() },
                                colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = accentColor)
                            )
                        }
                    }
                }
            }
        }

        if (onSwitchToPhoneLayout != null) {
            OutlinedButton(
                onClick = onSwitchToPhoneLayout,
                shape = CircleShape,
                border = BorderStroke(1.dp, SurfaceStroke),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Zurück zu Auto", style = MaterialTheme.typography.labelMedium, color = MutedSilver)
            }
        }

        Spacer(modifier = Modifier.height(42.dp))
    }
}
