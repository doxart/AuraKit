package com.doxart.aurakit.components.foundation

import androidx.compose.ui.Modifier

/**
 * Adds a platform-adaptive touch bounce animation and subtle haptic feedback on press.
 * On iOS, scales up with a bouncy spring and triggers a light UIImpactFeedbackGenerator tick.
 * On Android, acts as a no-op to preserve native ripple feedback.
 */
expect fun Modifier.auraTouchBounce(
    enabled: Boolean = true,
    scaleTarget: Float = 1.06f
): Modifier
