package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AuraTone
import com.example.model.DesignIconSpec
import com.example.model.IconFrameStyle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonGlass
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.VoidObsidian

enum class MainTab(
    val routeKey: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TRAILER("trailer", "Trailer", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    CREW("crew", "Crew", Icons.Filled.Group, Icons.Outlined.Group),
    ICONS("icons", "Icons", Icons.Filled.GridView, Icons.Outlined.GridView),
    STUDIO("studio", "Studio", Icons.Filled.Brush, Icons.Outlined.Brush)
}

@Composable
fun NeonSmokeBackdrop(
    auraTone: AuraTone,
    smokeIntensity: Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        Image(
            painter = painterResource(R.drawable.img_smoke_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(smokeIntensity.coerceIn(0.25f, 1.0f))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            VoidObsidian.copy(alpha = 0.42f),
                            auraTone.primaryColor.copy(alpha = 0.08f),
                            auraTone.secondaryColor.copy(alpha = 0.12f),
                            VoidObsidian.copy(alpha = 0.78f)
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun CharacterArtwork(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    accentColor: Color,
    neonGlowEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawBehind {
            if (neonGlowEnabled) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.28f),
                            accentColor.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    ),
                    radius = size.minDimension * 0.52f
                )
            }
        },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun ShankzzGlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = SurfaceStroke,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = MaterialTheme.shapes.large
    val cardModifier = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = CarbonGlass,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        tonalElevation = 2.dp
    ) {
        content()
    }
}

@Composable
fun NeonPillChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingDotColor: Color? = null
) {
    val containerColor = if (selected) {
        CarbonElevated
    } else {
        CarbonGlass.copy(alpha = 0.72f)
    }
    val borderColor = if (selected) accentColor else SurfaceStroke
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(leadingDotColor)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) SoftWhite else MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DesignIconBadge(
    iconSpec: DesignIconSpec,
    frameStyle: IconFrameStyle,
    isSelected: Boolean = false,
    showLabel: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val containerColor = when (frameStyle) {
        IconFrameStyle.NEON_GLASS -> CarbonGlass
        IconFrameStyle.CHROME_BADGE -> Color(0xFF1F2333)
        IconFrameStyle.MINIMAL_GLOW -> Color.Transparent
    }
    val borderStroke = when (frameStyle) {
        IconFrameStyle.NEON_GLASS -> BorderStroke(
            if (isSelected) 1.5.dp else 1.dp,
            if (isSelected) iconSpec.accentColor else iconSpec.accentColor.copy(alpha = 0.45f)
        )
        IconFrameStyle.CHROME_BADGE -> BorderStroke(
            if (isSelected) 1.5.dp else 1.dp,
            if (isSelected) iconSpec.accentColor else Color(0x66DCE3F7)
        )
        IconFrameStyle.MINIMAL_GLOW -> if (isSelected) {
            BorderStroke(1.5.dp, iconSpec.accentColor)
        } else {
            BorderStroke(1.dp, Color.Transparent)
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = containerColor,
            border = borderStroke,
            modifier = Modifier
                .size(56.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(10.dp)
            ) {
                Image(
                    painter = painterResource(iconSpec.drawableRes),
                    contentDescription = iconSpec.title,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = iconSpec.title,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) SoftWhite else MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ShankzzBottomNav(
    activeTab: MainTab,
    accentColor: Color,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = VoidObsidian.copy(alpha = 0.94f),
        contentColor = SoftWhite,
        windowInsets = WindowInsets.navigationBars
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.routeKey}"),
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VoidObsidian,
                    selectedTextColor = SoftWhite,
                    indicatorColor = accentColor,
                    unselectedIconColor = MutedSilver,
                    unselectedTextColor = MutedSilver
                )
            )
        }
    }
}

@Composable
fun ShankzzNavigationRail(
    activeTab: MainTab,
    accentColor: Color,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = VoidObsidian.copy(alpha = 0.94f),
        contentColor = SoftWhite,
        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        MainTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .testTag("rail_${tab.routeKey}"),
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = VoidObsidian,
                    selectedTextColor = SoftWhite,
                    indicatorColor = accentColor,
                    unselectedIconColor = MutedSilver,
                    unselectedTextColor = MutedSilver
                )
            )
        }
    }
}
