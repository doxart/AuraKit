package com.doxart.aurakit.components.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.theme.AuraTheme

@Composable
actual fun AuraBarIconButton(
    modifier: Modifier,
    icon: ImageVector,
    contentDescription: String?,
    enabled: Boolean,
    isPrimary: Boolean,
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    AuraBarIconButton(
        modifier = modifier,
        contentDescription = contentDescription,
        enabled = enabled,
        isPrimary = isPrimary,
        size = size,
        onClick = onClick
    ) {
        Icon(
            modifier = Modifier.size(iconSize),
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) {
                if (enabled) colors.onPrimary else colors.onPrimary.copy(alpha = 0.4f)
            } else {
                if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.4f)
            }
        )
    }
}

@Composable
actual fun AuraBarIconButton(
    modifier: Modifier,
    contentDescription: String?,
    enabled: Boolean,
    isPrimary: Boolean,
    size: Dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = AuraTheme.colors
    if (isPrimary) {
        val contentTint = if (enabled) colors.onPrimary else colors.onPrimary.copy(alpha = 0.4f)
        Surface(
            modifier = modifier.size(size),
            shape = CircleShape,
            color = if (enabled) colors.primary else colors.primary.copy(alpha = 0.3f),
            contentColor = contentTint,
            shadowElevation = 4.dp,
            onClick = onClick,
            enabled = enabled
        ) {
            CompositionLocalProvider(LocalContentColor provides contentTint) {
                Box(contentAlignment = Alignment.Center) {
                    content()
                }
            }
        }
    } else {
        val contentTint = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.4f)
        Surface(
            modifier = modifier.size(size),
            color = colors.surfaceElevated,
            contentColor = contentTint,
            shape = CircleShape,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.outline.copy(alpha = 0.65f),
                        colors.outline.copy(alpha = 0.15f)
                    )
                )
            ),
            shadowElevation = 4.dp,
            onClick = onClick,
            enabled = enabled
        ) {
            CompositionLocalProvider(LocalContentColor provides contentTint) {
                Box(contentAlignment = Alignment.Center) {
                    content()
                }
            }
        }
    }
}
