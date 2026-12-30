package com.doxart.aurakit.components.toggle

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Unified Frost Glass toggle switch across Android and iOS.
 * Renders a 51x31dp Frost Glass track with specular highlight border, bouncy spring thumb sliding,
 * press-down thumb stretch, and light haptic feedback.
 */
@Composable
expect fun AuraGlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
)
