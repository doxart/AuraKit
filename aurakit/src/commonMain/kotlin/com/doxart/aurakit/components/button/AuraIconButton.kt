package com.doxart.aurakit.components.button

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

/**
 * Elevated or flat icon button (ported from EasyWalletKMP's IconButton).
 * Supports loading state, custom shape, colors, and size.
 */
@Composable
fun AuraIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = AuraIcons.Plus,
    contentDescription: String? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    elevated: Boolean = true,
    size: Dp = 42.dp,
    iconPadding: Dp = 8.dp,
    shape: Shape = AuraTheme.shapes.pill,
    containerColor: Color = AuraTheme.colors.surfaceElevated,
    contentColor: Color = AuraTheme.colors.onSurface
) {
    val isClickable = enabled && !isLoading
    Card(
        modifier = modifier.size(size),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.4f),
            disabledContentColor = contentColor.copy(alpha = 0.45f)
        ),
        shape = shape,
        onClick = { if (isClickable) onClick() },
        enabled = enabled,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (elevated && enabled) 4.dp else 0.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(iconPadding),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = contentColor,
                    strokeWidth = 2.dp,
                    trackColor = contentColor.copy(alpha = 0.2f)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Icon button with an optional notification indicator dot (ported from EasyWalletKMP's DotIconButton).
 */
@Composable
fun AuraDotIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = AuraIcons.Bell,
    contentDescription: String? = null,
    showDot: Boolean = false,
    dotColor: Color = AuraTheme.colors.error,
    dotSize: Dp = 6.dp,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    elevated: Boolean = true,
    size: Dp = 42.dp,
    iconPadding: Dp = 8.dp,
    shape: Shape = CircleShape,
    containerColor: Color = AuraTheme.colors.surfaceElevated,
    contentColor: Color = AuraTheme.colors.onSurface
) {
    val isClickable = enabled && !isLoading
    Card(
        modifier = modifier.size(size),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.4f),
            disabledContentColor = contentColor.copy(alpha = 0.45f)
        ),
        shape = shape,
        onClick = { if (isClickable) onClick() },
        enabled = enabled,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (elevated && enabled) 4.dp else 0.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(iconPadding)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.Center),
                    color = contentColor,
                    strokeWidth = 2.dp,
                    trackColor = contentColor.copy(alpha = 0.2f)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                )
            }
            if (showDot && !isLoading) {
                Surface(
                    color = dotColor,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(2.dp)
                        .size(dotSize)
                        .zIndex(1f)
                        .align(Alignment.TopEnd)
                ) {}
            }
        }
    }
}

/**
 * Lightweight app bar action icon button (ported from EasyWalletKMP's AppBarActionIcon).
 */
@Composable
fun AuraAppBarActionIcon(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = AuraIcons.ChevronLeft,
    contentDescription: String? = null,
    enabled: Boolean = true,
    iconSize: Dp = 24.dp,
    containerColor: Color = Color.Transparent,
    contentColor: Color = AuraTheme.colors.onSurface
) {
    IconButton(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.3f),
            disabledContentColor = contentColor.copy(alpha = 0.4f)
        )
    ) {
        Icon(
            modifier = Modifier.size(iconSize),
            imageVector = icon,
            contentDescription = contentDescription
        )
    }
}
