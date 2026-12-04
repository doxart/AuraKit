package com.doxart.aurakit.components.toggle

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.doxart.aurakit.theme.AuraTheme

@Composable
actual fun AuraGlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    enabled: Boolean
) {
    val colors = AuraTheme.colors
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.onPrimary,
            checkedTrackColor = colors.primary,
            checkedBorderColor = colors.primary,
            uncheckedThumbColor = colors.onSurface,
            uncheckedTrackColor = colors.surfaceElevated,
            uncheckedBorderColor = colors.outline,
            disabledCheckedTrackColor = colors.primary.copy(alpha = 0.35f),
            disabledCheckedThumbColor = colors.onPrimary.copy(alpha = 0.6f),
            disabledUncheckedTrackColor = colors.surfaceElevated.copy(alpha = 0.4f),
            disabledUncheckedThumbColor = colors.onSurface.copy(alpha = 0.4f)
        )
    )
}
