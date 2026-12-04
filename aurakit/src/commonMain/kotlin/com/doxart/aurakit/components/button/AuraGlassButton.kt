package com.doxart.aurakit.components.button

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.doxart.aurakit.theme.AuraTheme

/**
 * Platform-adaptive glass button.
 * On iOS, renders with a frosted liquid-glass gradient, specular border, bouncy spring press expansion,
 * and light haptic feedback.
 * On Android, renders a clean Material 3 [androidx.compose.material3.Surface] matching AuraTheme.
 */
@Composable
expect fun AuraGlassButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    backgroundColor: Color = Color.Unspecified,
    contentColor: Color = AuraTheme.colors.onSurface,
    shape: Shape = AuraTheme.shapes.xl,
    content: @Composable () -> Unit
)
