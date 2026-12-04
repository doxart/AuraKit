package com.doxart.aurakit.components.toggle

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Platform-adaptive toggle switch ported 1-to-1 from EasyWalletKMP's GlassSwitch.
 * On iOS, renders a 51x31dp Apple Liquid Glass switch with bouncy spring thumb sliding,
 * press-down thumb stretch, and light haptic feedback.
 * On Android, renders a Material 3 Switch styled with AuraTheme.
 */
@Composable
expect fun AuraGlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
)
