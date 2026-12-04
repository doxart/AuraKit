package com.doxart.aurakit.components.button

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Circular platform-adaptive bar icon button (inspired by EasyWalletKMP PopBarButton).
 * On iOS, renders with Apple Liquid Glass styling, 10% spring bounce on touch, and light haptic feedback.
 * On Android, renders a circular Material 3 Surface with subtle gradient border and elevation.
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
