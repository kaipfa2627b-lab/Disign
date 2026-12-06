package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.addon.CompanionAnchorRegistry
import com.example.addon.CompanionGuideStep
import com.example.addon.CompanionOverlayState
import com.example.addon.companionAnchor
import com.example.model.AuraTone
import com.example.model.IconFrameStyle
import com.example.model.StudioCatalog
import com.example.ui.components.CharacterArtwork
import com.example.ui.components.DesignIconBadge
import com.example.ui.components.NeonPillChip
import com.example.ui.components.ShankzzGlassCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.LocalFormFactor
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.VoidObsidian
import com.example.ui.viewmodel.StudioUiModel

@Composable
fun TrailerScreen(
    studioModel: StudioUiModel,
    companionState: CompanionOverlayState,
    anchorRegistry: CompanionAnchorRegistry,
    onStartFullTrailer: (List<CompanionGuideStep>) -> Unit,
    onLaunchExitDemo: (String) -> Unit,
    onPreviewCharacter: (String) -> Unit,
    onToggleFreeRoam: () -> Unit,
    onSelectAuraTone: (AuraTone) -> Unit,
    onSmokeIntensityChange: (Float) -> Unit,
    onSelectFrameStyle: (IconFrameStyle) -> Unit,
    onOpenCharacter: (String) -> Unit,
    onOpenIconsTab: () -> Unit,
    onOpenStudioTab: () -> Unit
) {
    val formFactor = LocalFormFactor.current
    val isTablet = formFactor == DeviceFormFactor.TABLET
    val listState = rememberLazyListState()
    val featured = remember(studioModel.featuredCharacterId) {
        StudioCatalog.characterById(studioModel.featuredCharacterId)
    }
    val accentColor = studioModel.activeAuraTone.primaryColor

    val trailerSteps = remember {
        listOf(
            CompanionGuideStep(
                stepId = "scene_exit",
                characterId = "shankzz",
                targetAnchorId = "exit_app",
                startNormalized = Offset(0.14f, 0.84f),
                customSpeechText = "Hier oben links beendest du die App, wenn du auf das X drückst."
            ),
            CompanionGuideStep(
                stepId = "scene_aura",
                characterId = "blub",
                targetAnchorId = "trailer_aura_card",
                startNormalized = Offset(0.78f, 0.72f),
                customSpeechText = "Das Neon-Smoke Design kombiniert tiefes Obsidian mit leuchtenden Aura-Farben und Glaskarten."
            ),
            CompanionGuideStep(
                stepId = "scene_3d",
                characterId = "spark",
                targetAnchorId = "trailer_3d_card",
                startNormalized = Offset(0.16f, 0.80f),
                customSpeechText = "Wir laufen in 3D mit Tiefenperspektive, Lauf-Wippen und Bodenschatten über die zweite Ebene!"
            ),
            CompanionGuideStep(
                stepId = "scene_voice",
                characterId = "mouse",
                targetAnchorId = "trailer_voice_card",
                startNormalized = Offset(0.80f, 0.76f),
                customSpeechText = "Jeder von uns sechs besitzt eine eigene, echte Studio-Stimme und animierte Sprechblase."
            ),
            CompanionGuideStep(
                stepId = "scene_dock",
                characterId = "cone",
                targetAnchorId = "trailer_dock_card",
                startNormalized = Offset(0.18f, 0.78f),
                customSpeechText = "Zwölf Custom Vektor-Icons passen sich live an deine Rahmenstile und Aura-Farben an."
            ),
            CompanionGuideStep(
                stepId = "scene_overlay",
                characterId = "edge",
                targetAnchorId = "trailer_overlay_card",
                startNormalized = Offset(0.76f, 0.80f),
                customSpeechText = "Als Add-on läuft die zweite Ebene auf Handy, Tablet und Uhr direkt über jeder App."
            )
        )
    }

    // Automatically scroll the trailer chapter into view when a tour step targets it
    LaunchedEffect(companionState.targetAnchorId, companionState.stepQueue.size, isTablet) {
        if (companionState.stepQueue.isNotEmpty()) {
            val targetItemIndex = if (isTablet) {
                when (companionState.targetAnchorId) {
                    "exit_app" -> 0
                    "trailer_aura_card", "trailer_3d_card" -> 1
                    "trailer_voice_card", "trailer_dock_card" -> 2
                    "trailer_overlay_card" -> 3
                    else -> null
                }
            } else {
                when (companionState.targetAnchorId) {
                    "exit_app" -> 0
                    "trailer_aura_card" -> 1
                    "trailer_3d_card" -> 2
                    "trailer_voice_card" -> 3
                    "trailer_dock_card" -> 4
                    "trailer_overlay_card" -> 5
                    else -> null
                }
            }
            if (targetItemIndex != null) {
                listState.animateScrollToItem(targetItemIndex)
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = if (isTablet) 1140.dp else 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Item 0: Hero Trailer Stage
            item(key = "hero_stage") {
                ShankzzGlassCard(
                    accentColor = featured.accentColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(if (isTablet) 24.dp else 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accentColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "INTERAKTIVER DESIGN & CHARAKTER TRAILER",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accentColor
                                    )
                                }
                            }

                            if (isTablet) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = NeonCyan.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Devices,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "HANDY · TABLET · UHR",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonCyan
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (isTablet) 24.dp else 16.dp)
                        ) {
                            CharacterArtwork(
                                drawableRes = featured.drawableRes,
                                contentDescription = featured.name,
                                accentColor = featured.accentColor,
                                neonGlowEnabled = studioModel.neonGlowEnabled,
                                modifier = Modifier.size(if (isTablet) 172.dp else 132.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Shankzz 2nd-Layer Studio",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = SoftWhite
                                )
                                Text(
                                    text = "Erlebe das gesamte Neon-Smoke Design, freigestellte 3D-Charaktere, echte KI-Stimmen und den schwebenden App-Guide auf Handy, Tablet und Uhr.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onStartFullTrailer(trailerSteps) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = VoidObsidian
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("start_full_trailer_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Trailer-Tour starten",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = { onLaunchExitDemo(featured.id) },
                                border = BorderStroke(1.dp, featured.accentColor.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("trailer_x_demo_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.DirectionsWalk,
                                    contentDescription = null,
                                    tint = featured.accentColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "X-Demo",
                                    color = SoftWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (isTablet) {
                // Tablet Bento Row 1: Chapter 1 + Chapter 2
                item(key = "tablet_row_1") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ChapterDesignCard(
                            studioModel = studioModel,
                            anchorRegistry = anchorRegistry,
                            onSelectAuraTone = onSelectAuraTone,
                            onSmokeIntensityChange = onSmokeIntensityChange,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        Chapter3DCard(
                            featuredId = featured.id,
                            companionState = companionState,
                            anchorRegistry = anchorRegistry,
                            onLaunchExitDemo = onLaunchExitDemo,
                            onToggleFreeRoam = onToggleFreeRoam,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }

                // Tablet Bento Row 2: Chapter 3 + Chapter 4
                item(key = "tablet_row_2") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ChapterVoicesCard(
                            studioModel = studioModel,
                            anchorRegistry = anchorRegistry,
                            onPreviewCharacter = onPreviewCharacter,
                            onOpenCharacter = onOpenCharacter,
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight()
                        )
                        ChapterIconsCard(
                            studioModel = studioModel,
                            anchorRegistry = anchorRegistry,
                            onSelectFrameStyle = onSelectFrameStyle,
                            onOpenIconsTab = onOpenIconsTab,
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight()
                        )
                    }
                }

                // Tablet Row 3: Chapter 5 Full Width
                item(key = "chapter_overlay") {
                    ChapterOverlayCard(
                        anchorRegistry = anchorRegistry,
                        onOpenStudioTab = onOpenStudioTab
                    )
                }
            } else {
                // Phone Vertical Stack
                item(key = "chapter_design") {
                    ChapterDesignCard(
                        studioModel = studioModel,
                        anchorRegistry = anchorRegistry,
                        onSelectAuraTone = onSelectAuraTone,
                        onSmokeIntensityChange = onSmokeIntensityChange,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item(key = "chapter_3d") {
                    Chapter3DCard(
                        featuredId = featured.id,
                        companionState = companionState,
                        anchorRegistry = anchorRegistry,
                        onLaunchExitDemo = onLaunchExitDemo,
                        onToggleFreeRoam = onToggleFreeRoam,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item(key = "chapter_voices") {
                    ChapterVoicesCard(
                        studioModel = studioModel,
                        anchorRegistry = anchorRegistry,
                        onPreviewCharacter = onPreviewCharacter,
                        onOpenCharacter = onOpenCharacter,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item(key = "chapter_icons") {
                    ChapterIconsCard(
                        studioModel = studioModel,
                        anchorRegistry = anchorRegistry,
                        onSelectFrameStyle = onSelectFrameStyle,
                        onOpenIconsTab = onOpenIconsTab,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item(key = "chapter_overlay") {
                    ChapterOverlayCard(
                        anchorRegistry = anchorRegistry,
                        onOpenStudioTab = onOpenStudioTab
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@Composable
private fun ChapterDesignCard(
    studioModel: StudioUiModel,
    anchorRegistry: CompanionAnchorRegistry,
    onSelectAuraTone: (AuraTone) -> Unit,
    onSmokeIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = studioModel.activeAuraTone.primaryColor
    ShankzzGlassCard(
        accentColor = accentColor,
        modifier = modifier.companionAnchor("trailer_aura_card", anchorRegistry)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChapterHeader(
                badge = "KAPITEL 01 · DESIGN-SYSTEM",
                title = "Neon-Smoke Ästhetik & Glasmorphismus",
                icon = Icons.Rounded.Brush,
                accentColor = accentColor
            )
            Text(
                text = "Tiefe Obsidian-Flächen (#090A10) treffen auf farbige Nebel-Gradienten, feine Neon-Rahmen und gekoppelte Typografie aus Space Grotesk & Plus Jakarta Sans.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver
            )

            Text(
                text = "Live Aura-Farbwelt testen:",
                style = MaterialTheme.typography.labelLarge,
                color = SoftWhite
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AuraTone.entries.forEach { tone ->
                    NeonPillChip(
                        label = tone.label,
                        selected = studioModel.activeAuraTone == tone,
                        accentColor = tone.primaryColor,
                        leadingDotColor = tone.primaryColor,
                        onClick = { onSelectAuraTone(tone) }
                    )
                }
            }

            Text(
                text = "Smoke-Intensität im Hintergrund (${(studioModel.smokeIntensity * 100).toInt()}%)",
                style = MaterialTheme.typography.labelLarge,
                color = SoftWhite
            )
            Slider(
                value = studioModel.smokeIntensity,
                onValueChange = onSmokeIntensityChange,
                valueRange = 0.25f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor
                )
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CarbonElevated.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = NeonEmerald,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "UI-Karten-Beispiel · Priorität Hoch",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftWhite
                        )
                        Text(
                            text = "Abgerundete Glaskarte mit Neon-Badge & Status-Akzent",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NeonMagenta.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonMagenta,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Chapter3DCard(
    featuredId: String,
    companionState: CompanionOverlayState,
    anchorRegistry: CompanionAnchorRegistry,
    onLaunchExitDemo: (String) -> Unit,
    onToggleFreeRoam: () -> Unit,
    modifier: Modifier = Modifier
) {
    ShankzzGlassCard(
        accentColor = NeonMagenta,
        modifier = modifier.companionAnchor("trailer_3d_card", anchorRegistry)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChapterHeader(
                badge = "KAPITEL 02 · 3D-BEWEGUNG",
                title = "3D-Lauf-Engine & Zielgenauer Zeigearm",
                icon = Icons.Rounded.Animation,
                accentColor = NeonMagenta
            )

            FeatureSpecBullet(
                title = "100% Freigestellte Charaktere",
                body = "Alle 6 Figuren schweben ohne weißen Hintergrund oder harte Box direkt über jedem Layout.",
                color = NeonCyan
            )
            FeatureSpecBullet(
                title = "Echte 3D-Tiefenperspektive",
                body = "Dynamische Skalierung nach Bildschirmhöhe, 3D-RotationY, Lauf-Wippen und mitlaufender Bodenschatten.",
                color = NeonMagenta
            )
            FeatureSpecBullet(
                title = "Schräg nach unten zeigender Arm",
                body = "Der animierte Comic-Handschuh richtet sich exakt auf jedes registrierte Ziel – etwa das X oben links.",
                color = NeonAmber
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onLaunchExitDemo(featuredId) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonMagenta,
                        contentColor = VoidObsidian
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Zum X laufen", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onToggleFreeRoam,
                    border = BorderStroke(
                        1.dp,
                        if (companionState.isFreeRoamActive) NeonCyan else SurfaceStroke
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = if (companionState.isFreeRoamActive) NeonCyan else SoftWhite
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (companionState.isFreeRoamActive) "Free-Roam an" else "Frei laufen",
                        color = SoftWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterVoicesCard(
    studioModel: StudioUiModel,
    anchorRegistry: CompanionAnchorRegistry,
    onPreviewCharacter: (String) -> Unit,
    onOpenCharacter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ShankzzGlassCard(
        accentColor = NeonViolet,
        modifier = modifier.companionAnchor("trailer_voice_card", anchorRegistry)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChapterHeader(
                badge = "KAPITEL 03 · CREW & STIMMEN",
                title = "Sechs Charaktere, sechs eigene Stimmen",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                accentColor = NeonViolet
            )
            Text(
                text = "Jeder Charakter spricht mit einer eigenen, echten KI-Stimme (Gemini Neural Audio) statt Roboter-TTS. Tippe auf eine Figur, um sie sofort sprechen zu hören:",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioCatalog.characters.forEach { character ->
                    Surface(
                        onClick = { onPreviewCharacter(character.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = CarbonElevated.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("trailer_voice_${character.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CharacterArtwork(
                                drawableRes = character.drawableRes,
                                contentDescription = character.name,
                                accentColor = character.accentColor,
                                neonGlowEnabled = studioModel.neonGlowEnabled,
                                modifier = Modifier.size(60.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${character.name} · ${character.voiceProfile.voiceName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SoftWhite
                                )
                                Text(
                                    text = "Stimme: ${character.voiceProfile.geminiVoiceName} · ${character.voiceProfile.speakingStyleHint}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = character.accentColor
                                )
                                Text(
                                    text = "„${character.voiceProfile.introLine}“",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onOpenCharacter(character.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "${character.name} Details",
                                    tint = character.accentColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterIconsCard(
    studioModel: StudioUiModel,
    anchorRegistry: CompanionAnchorRegistry,
    onSelectFrameStyle: (IconFrameStyle) -> Unit,
    onOpenIconsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockIcons = remember(studioModel.dockIconIds) {
        studioModel.dockIconIds.map { StudioCatalog.iconById(it) }
    }
    ShankzzGlassCard(
        accentColor = NeonAmber,
        modifier = modifier.companionAnchor("trailer_dock_card", anchorRegistry)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChapterHeader(
                badge = "KAPITEL 04 · VEKTOR-ICONS",
                title = "12 Custom Icons & Live-Rahmenstile",
                icon = Icons.Rounded.GridView,
                accentColor = NeonAmber
            )
            Text(
                text = "Maßgeschneiderte Vektor-Icons mit einstellbaren Rahmenstilen (Neon Glass, Chrom Badge, Minimal Glow) für Dock und Toolbars.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                dockIcons.forEach { iconSpec ->
                    DesignIconBadge(
                        iconSpec = iconSpec,
                        frameStyle = studioModel.iconFrameStyle,
                        isSelected = true,
                        showLabel = true
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconFrameStyle.entries.forEach { style ->
                    NeonPillChip(
                        label = style.label,
                        selected = studioModel.iconFrameStyle == style,
                        accentColor = NeonAmber,
                        onClick = { onSelectFrameStyle(style) }
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenIconsTab,
                border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Text("Alle 12 Custom Icons im Detail ansehen", color = SoftWhite)
            }
        }
    }
}

@Composable
private fun ChapterOverlayCard(
    anchorRegistry: CompanionAnchorRegistry,
    onOpenStudioTab: () -> Unit
) {
    ShankzzGlassCard(
        accentColor = NeonCyan,
        modifier = Modifier
            .fillMaxWidth()
            .companionAnchor("trailer_overlay_card", anchorRegistry)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChapterHeader(
                badge = "KAPITEL 05 · MULTI-DEVICE ADD-ON",
                title = "2. Ebene In-App SDK, System-Overlay & Handy · Tablet · Uhr",
                icon = Icons.Rounded.Layers,
                accentColor = NeonCyan
            )
            FeatureSpecBullet(
                title = "In-App Overlay-Host",
                body = "Jede fremde App kann per ShankzzCompanionHost umschlossen werden. Buttons erhalten einfach einen Anchor und jeder Charakter läuft selbstständig hin.",
                color = NeonCyan
            )
            FeatureSpecBullet(
                title = "System-Overlay über andere Apps",
                body = "Optional schweben die Charaktere als eigenes Floating-Fenster (TYPE_APPLICATION_OVERLAY) sogar außerhalb dieser App.",
                color = NeonEmerald
            )
            FeatureSpecBullet(
                title = "Einheitlich auf Handy, Tablet & Smartwatch",
                body = "Responsive Zweispalt-Layouts auf Tablets, einhand-optimierte Layouts auf Handys und ein rundes Zifferblatt-Overlay für die Uhr.",
                color = NeonAmber
            )

            Button(
                onClick = onOpenStudioTab,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = VoidObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Text("Geräte-Modus & System-Overlay im Studio testen")
            }
        }
    }
}

@Composable
private fun ChapterHeader(
    badge: String,
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: androidx.compose.ui.graphics.Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = badge,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = SoftWhite
        )
    }
}

@Composable
private fun FeatureSpecBullet(
    title: String,
    body: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SoftWhite
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver
            )
        }
    }
}
