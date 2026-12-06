package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.addon.CompanionOverlayState
import com.example.addon.SystemOverlayManager
import com.example.model.AuraTone
import com.example.model.IconFrameStyle
import com.example.model.StudioCatalog
import com.example.ui.components.CharacterArtwork
import com.example.ui.components.DesignIconBadge
import com.example.ui.components.NeonPillChip
import com.example.ui.components.ShankzzGlassCard
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.FormFactorOverride
import com.example.ui.theme.LocalFormFactor
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VoidObsidian
import com.example.ui.viewmodel.StudioUiModel

@Composable
fun StudioScreen(
    studioModel: StudioUiModel,
    companionState: CompanionOverlayState,
    formFactorOverride: FormFactorOverride,
    onSelectFormFactorOverride: (FormFactorOverride) -> Unit,
    onSelectAuraTone: (AuraTone) -> Unit,
    onSmokeIntensityChange: (Float) -> Unit,
    onNeonGlowToggle: (Boolean) -> Unit,
    onSelectFrameStyle: (IconFrameStyle) -> Unit,
    onToggleCompanionVisible: (Boolean) -> Unit,
    onLaunchExitDemo: (String) -> Unit,
    onToggleFreeRoam: () -> Unit,
    onToggleMute: () -> Unit,
    onResetDefaults: () -> Unit
) {
    val context = LocalContext.current
    val formFactor = LocalFormFactor.current
    val isTablet = formFactor == DeviceFormFactor.TABLET
    val systemOverlayRunning by SystemOverlayManager.isRunning.collectAsStateWithLifecycle()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        if (SystemOverlayManager.canDrawOverlays(context)) {
            SystemOverlayManager.startOverlay(context, companionState.activeCharacterId)
        }
    }

    val startSystemOverlaySafely = {
        if (!SystemOverlayManager.canDrawOverlays(context)) {
            context.startActivity(SystemOverlayManager.createOverlayPermissionIntent(context))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            SystemOverlayManager.startOverlay(context, companionState.activeCharacterId)
        }
    }

    val featured = remember(studioModel.featuredCharacterId) {
        StudioCatalog.characterById(studioModel.featuredCharacterId)
    }
    val dockIcons = remember(studioModel.dockIconIds) {
        studioModel.dockIconIds.map { StudioCatalog.iconById(it) }
    }
    val accentColor = studioModel.activeAuraTone.primaryColor

    val companionAddonCard: @Composable () -> Unit = {
        ShankzzGlassCard(
            accentColor = NeonCyan,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = NeonCyan
                    )
                    Text(
                        text = "Companion Add-on (2. Ebene)",
                        style = MaterialTheme.typography.titleLarge,
                        color = SoftWhite
                    )
                }
                Text(
                    text = "Alle 6 Charaktere schweben transparent als 2. Ebene auf Handy, Tablet und Uhr, laufen in 3D zum X oben links und sprechen mit eigener KI-Stimme.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("In-App 2. Ebene aktiv", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                    Switch(
                        checked = companionState.isVisible,
                        onCheckedChange = onToggleCompanionVisible,
                        colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = NeonCyan),
                        modifier = Modifier.testTag("studio_companion_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Freies Herumlaufen (Free Roam)", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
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
                    Text("Echte Charakterstimmen (Gemini TTS)", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                    Switch(
                        checked = !companionState.isMuted,
                        onCheckedChange = { onToggleMute() },
                        colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = accentColor)
                    )
                }

                Button(
                    onClick = { onLaunchExitDemo(studioModel.featuredCharacterId) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = VoidObsidian),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("studio_launch_x_demo")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("3D-Demo: Von unten links zum X laufen")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("System-Overlay über andere Apps", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                        Text(
                            text = if (SystemOverlayManager.canDrawOverlays(context)) {
                                "Overlay-Berechtigung erteilt"
                            } else {
                                "Benötigt beim Einschalten System-Overlay-Freigabe"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                    Switch(
                        checked = systemOverlayRunning,
                        onCheckedChange = { checked ->
                            if (checked) startSystemOverlaySafely() else SystemOverlayManager.stopOverlay(context)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = NeonCyan),
                        modifier = Modifier.testTag("studio_system_overlay_switch")
                    )
                }
            }
        }
    }

    val formFactorCard: @Composable () -> Unit = {
        ShankzzGlassCard(
            accentColor = accentColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Devices, contentDescription = null, tint = accentColor)
                    Text(
                        text = "Geräte-Modus (Handy · Tablet · Uhr)",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftWhite
                    )
                }
                Text(
                    text = "Aktives Layout: ${formFactor.label}. Teste hier live alle drei Formfaktoren inklusive runder Smartwatch-Vorschau.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FormFactorOverride.entries.forEach { option ->
                        NeonPillChip(
                            label = option.label,
                            selected = formFactorOverride == option,
                            accentColor = accentColor,
                            onClick = { onSelectFormFactorOverride(option) }
                        )
                    }
                }
            }
        }
    }

    val livePreviewCard: @Composable () -> Unit = {
        ShankzzGlassCard(
            accentColor = accentColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CharacterArtwork(
                    drawableRes = featured.drawableRes,
                    contentDescription = featured.name,
                    accentColor = featured.accentColor,
                    neonGlowEnabled = studioModel.neonGlowEnabled,
                    modifier = Modifier.size(164.dp)
                )
                Text(
                    text = "${featured.name} · ${studioModel.activeAuraTone.label}",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftWhite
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
            }
        }
    }

    val designControlsCard: @Composable () -> Unit = {
        ShankzzGlassCard(
            accentColor = accentColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Aura-Farbe", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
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
                            onClick = { onSelectAuraTone(tone) },
                            modifier = Modifier.testTag("aura_pill_${tone.key.lowercase()}")
                        )
                    }
                }

                Text(
                    text = "Smoke-Intensität (${(studioModel.smokeIntensity * 100).toInt()}%)",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftWhite
                )
                Slider(
                    value = studioModel.smokeIntensity,
                    onValueChange = onSmokeIntensityChange,
                    valueRange = 0.25f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                    modifier = Modifier.testTag("smoke_intensity_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Neon-Glow hinter Charakteren", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                        Text(
                            text = "Bleibt immer komplett transparent ohne weißen Kreis",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                    Switch(
                        checked = studioModel.neonGlowEnabled,
                        onCheckedChange = onNeonGlowToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = accentColor)
                    )
                }

                Text("Icon-Rahmenstil", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconFrameStyle.entries.forEach { style ->
                        NeonPillChip(
                            label = style.label,
                            selected = studioModel.iconFrameStyle == style,
                            accentColor = accentColor,
                            onClick = { onSelectFrameStyle(style) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = onResetDefaults,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Standard-Design wiederherstellen")
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.studio_title),
                style = MaterialTheme.typography.headlineMedium,
                color = SoftWhite
            )
            Text(
                text = stringResource(R.string.studio_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver
            )

            if (isTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        companionAddonCard()
                        formFactorCard()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        livePreviewCard()
                        designControlsCard()
                    }
                }
            } else {
                companionAddonCard()
                formFactorCard()
                livePreviewCard()
                designControlsCard()
            }
        }
    }
}
