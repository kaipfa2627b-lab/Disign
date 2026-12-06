package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DesignIconSpec
import com.example.model.IconFrameStyle
import com.example.model.StudioCatalog
import com.example.ui.components.DesignIconBadge
import com.example.ui.components.NeonPillChip
import com.example.ui.components.ShankzzGlassCard
import com.example.ui.theme.CarbonGlass
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.LocalFormFactor
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SurfaceStroke
import com.example.ui.viewmodel.StudioUiModel

@Composable
fun IconsScreen(
    studioModel: StudioUiModel,
    onToggleDockIcon: (String) -> Unit,
    onToggleFavoriteIcon: (String) -> Unit,
    onSelectFrameStyle: (IconFrameStyle) -> Unit = {}
) {
    val formFactor = LocalFormFactor.current
    val isTablet = formFactor == DeviceFormFactor.TABLET
    var search by remember { mutableStateOf("") }
    val accentColor = studioModel.activeAuraTone.primaryColor

    val filteredIcons = remember(search) {
        if (search.isBlank()) {
            StudioCatalog.icons
        } else {
            StudioCatalog.icons.filter {
                it.title.contains(search, ignoreCase = true) ||
                    it.category.contains(search, ignoreCase = true)
            }
        }
    }
    val dockIcons = remember(studioModel.dockIconIds) {
        studioModel.dockIconIds.map { StudioCatalog.iconById(it) }
    }

    if (isTablet) {
        // Tablet Supporting-Pane Layout: Left Dock & Frame Style Preview, Right 12-Icon Grid
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.78f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.section_icons),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SoftWhite
                )
                Text(
                    text = "12 eigene Neon-Smoke-Icons · Tippe auf das Lesezeichen, um bis zu 4 Icons ins Studio-Dock zu heften.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver
                )
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(stringResource(R.string.search_icons_hint)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = MutedSilver)
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CarbonGlass,
                        unfocusedContainerColor = CarbonGlass,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = SurfaceStroke,
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("icons_search_input")
                )

                ShankzzGlassCard(
                    accentColor = NeonAmber,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Aktives Studio-Dock (${dockIcons.size}/4)",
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
                        Text(
                            text = "Rahmenstil wählen:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedSilver
                        )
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
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                modifier = Modifier
                    .weight(1.22f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(bottom = 84.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredIcons, key = { it.id }) { iconSpec ->
                    IconCatalogCard(
                        iconSpec = iconSpec,
                        studioModel = studioModel,
                        onToggleDockIcon = onToggleDockIcon,
                        onToggleFavoriteIcon = onToggleFavoriteIcon
                    )
                }
            }
        }
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.section_icons),
                            style = MaterialTheme.typography.headlineMedium,
                            color = SoftWhite
                        )
                        Text(
                            text = "12 eigene Neon-Smoke-Icons · Tippe auf das Lesezeichen, um bis zu 4 Icons ins Studio-Dock zu heften.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text(stringResource(R.string.search_icons_hint)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = MutedSilver)
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CarbonGlass,
                                unfocusedContainerColor = CarbonGlass,
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = SurfaceStroke,
                                focusedTextColor = SoftWhite,
                                unfocusedTextColor = SoftWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("icons_search_input")
                        )
                    }
                }

                items(filteredIcons, key = { it.id }) { iconSpec ->
                    IconCatalogCard(
                        iconSpec = iconSpec,
                        studioModel = studioModel,
                        onToggleDockIcon = onToggleDockIcon,
                        onToggleFavoriteIcon = onToggleFavoriteIcon
                    )
                }
            }
        }
    }
}

@Composable
private fun IconCatalogCard(
    iconSpec: DesignIconSpec,
    studioModel: StudioUiModel,
    onToggleDockIcon: (String) -> Unit,
    onToggleFavoriteIcon: (String) -> Unit
) {
    val inDock = studioModel.dockIconIds.contains(iconSpec.id)
    val isFavorite = studioModel.favoriteIconIds.contains(iconSpec.id)
    ShankzzGlassCard(
        accentColor = if (inDock) iconSpec.accentColor else SurfaceStroke,
        onClick = { onToggleDockIcon(iconSpec.id) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("design_icon_card_${iconSpec.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onToggleFavoriteIcon(iconSpec.id) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Icon favorisieren",
                        tint = if (isFavorite) NeonMagenta else MutedSilver
                    )
                }
                IconButton(
                    onClick = { onToggleDockIcon(iconSpec.id) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (inDock) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (inDock) "Aus Dock entfernen" else "Ins Dock heften",
                        tint = if (inDock) iconSpec.accentColor else MutedSilver
                    )
                }
            }

            DesignIconBadge(
                iconSpec = iconSpec,
                frameStyle = studioModel.iconFrameStyle,
                isSelected = inDock,
                showLabel = false
            )

            Text(
                text = iconSpec.title,
                style = MaterialTheme.typography.titleMedium,
                color = SoftWhite
            )
            Text(
                text = if (inDock) "${iconSpec.category} · Im Dock" else iconSpec.category,
                style = MaterialTheme.typography.bodyMedium,
                color = if (inDock) iconSpec.accentColor else MutedSilver
            )
        }
    }
}
