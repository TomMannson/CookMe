package com.tommannson.familycooking.search.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch


@Composable
fun CMNavigationRail(
    modifier: Modifier = Modifier,
    header: @Composable (ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = Modifier.fillMaxHeight(), contentAlignment = Alignment.Center){
        Box(modifier = Modifier.height(200.dp)) {
            NavigationRail(
                modifier = modifier,
                containerColor = Color.Transparent,
                contentColor = CMNavigationDefaults.navigationContentColor(),
                header = header,
                content = content,
            )
        }
    }
}

@Composable
fun RowScope.CMNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    selectedIcon: @Composable () -> Unit = icon,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    alwaysShowLabel: Boolean = true,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = if (selected) selectedIcon else icon,
        modifier = modifier,
        enabled = enabled,
        label = label,
        alwaysShowLabel = alwaysShowLabel,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = CMNavigationDefaults.navigationSelectedItemColor(),
            unselectedIconColor = CMNavigationDefaults.navigationContentColor(),
            selectedTextColor = CMNavigationDefaults.navigationSelectedItemColor(),
            unselectedTextColor = CMNavigationDefaults.navigationContentColor(),
            indicatorColor = CMNavigationDefaults.navigationIndicatorColor(),
        ),
    )
}

@Composable
fun CMNavigationRailItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    selectedIcon: @Composable () -> Unit = icon,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    alwaysShowLabel: Boolean = true,
) {
    var clicks by remember { mutableIntStateOf(0) }

    NavigationRailItem(
        selected = selected,
        onClick = {
            clicks++
            onClick()
        },
        icon = {
            AnimatedRailIcon(
                clicks = clicks,
                selected = selected,
                content = if (selected) selectedIcon else icon,
            )
        },
        modifier = modifier,
        enabled = enabled,
        label = label,
        alwaysShowLabel = alwaysShowLabel,
        colors = NavigationRailItemDefaults.colors(
            selectedIconColor = CMNavigationDefaults.navigationSelectedItemColor(),
            unselectedIconColor = CMNavigationDefaults.navigationContentColor(),
            selectedTextColor = CMNavigationDefaults.navigationSelectedItemColor(),
            unselectedTextColor = CMNavigationDefaults.navigationContentColor(),
            indicatorColor = CMNavigationDefaults.navigationIndicatorColor(),
        ),
    )
}


/**
 * On every new value of [clicks] the icon pulses once and, if selected, cycles through the rainbow.
 */
@Composable
private fun AnimatedRailIcon(
    clicks: Int,
    selected: Boolean,
    content: @Composable () -> Unit,
) {
    val scale = remember { Animatable(1f) }
    val hueProgress = remember { Animatable(0f) }

    LaunchedEffect(clicks) {
        if (clicks == 0) return@LaunchedEffect

        scale.snapTo(1f)
        hueProgress.snapTo(0f)
        launch {
            scale.animateTo(1.35f, tween(durationMillis = 120))
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioHighBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
        launch {
            hueProgress.animateTo(1f, tween(durationMillis = 700, easing = LinearEasing))
        }
    }

    val color = if (selected && hueProgress.isRunning) {
        Color.hsv(hue = hueProgress.value * 360f, saturation = 0.85f, value = 0.9f)
    } else {
        LocalContentColor.current
    }

    Box(
        modifier = Modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
    ) {
        CompositionLocalProvider(LocalContentColor provides color, content = content)
    }
}

/**
 * Now in Android navigation default values.
 */
private object CMNavigationDefaults {
    @Composable
    fun navigationContentColor() = MaterialTheme.colorScheme.onSurfaceVariant

    @Composable
    fun navigationSelectedItemColor() = MaterialTheme.colorScheme.onPrimaryContainer

    @Composable
    fun navigationIndicatorColor() = MaterialTheme.colorScheme.primaryContainer
}