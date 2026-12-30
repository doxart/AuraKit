package com.doxart.aurakit.components.button

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Circular Frost Glass bar icon button with unified rendering across Android and iOS.
 * Renders vertical Frost Glass body gradient, specular top highlight border, spring bounce on touch, and light haptic feedback.
 */
@Composable
expect fun AuraBarIconButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    contentDescription: String? = null,
    enabled: Boolean = true,
    isPrimary: Boolean = false,
    size: Dp = 38.dp,
    iconSize: Dp = 18.dp,
    onClick: () -> Unit
)

/**
 * Circular platform-adaptive bar button with custom slot content.
 */
@Composable
expect fun AuraBarIconButton(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    enabled: Boolean = true,
    isPrimary: Boolean = false,
    size: Dp = 38.dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit
)
