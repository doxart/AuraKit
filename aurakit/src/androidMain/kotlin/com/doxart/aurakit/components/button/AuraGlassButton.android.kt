package com.doxart.aurakit.components.button

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.theme.AuraTheme

@Composable
actual fun AuraGlassButton(
    modifier: Modifier,
    onClick: () -> Unit,
    enabled: Boolean,
    backgroundColor: Color,
    contentColor: Color,
    shape: Shape,
    content: @Composable () -> Unit
) {
    val resolvedBg = when {
        backgroundColor != Color.Unspecified -> if (enabled) backgroundColor else backgroundColor.copy(alpha = 0.35f)
        else -> if (enabled) AuraTheme.colors.surfaceElevated else AuraTheme.colors.surfaceElevated.copy(alpha = 0.35f)
    }
    val resolvedContent = if (enabled) contentColor else contentColor.copy(alpha = 0.45f)

    Surface(
        modifier = modifier,
        shape = shape,
        color = resolvedBg,
        contentColor = resolvedContent,
        shadowElevation = 0.dp,
        onClick = onClick,
        enabled = enabled
    ) {
        CompositionLocalProvider(LocalContentColor provides resolvedContent) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}
