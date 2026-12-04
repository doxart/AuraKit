package com.doxart.aurakit.components.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doxart.aurakit.components.toggle.AuraGlassSwitch
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

/**
 * Settings / preference row ported 1-to-1 from EasyWalletKMP's SettingsItem.
 * Supports leading icon, title, subtitle, highlight dot, built-in [AuraGlassSwitch], or navigation chevron.
 */
@Composable
fun AuraSettingsItem(
    text: String,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(72.dp),
    description: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = AuraTheme.colors.onSurface,
    backgroundColor: Color = Color.Transparent,
    textStyle: TextStyle = AuraTheme.typography.titleLarge.copy(color = AuraTheme.colors.textPrimary),
    descriptionStyle: TextStyle = AuraTheme.typography.bodySmall.copy(color = AuraTheme.colors.textSecondary),
    isHighlighted: Boolean = false,
    highlightColor: Color = AuraTheme.colors.primary,
    hasSwitch: Boolean = false,
    switchEnabled: Boolean = true,
    checked: Boolean = false,
    switchText: String? = null,
    showChevron: Boolean = true,
    chevronIcon: ImageVector = AuraIcons.ArrowRight,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    shape: Shape = AuraTheme.shapes.pill,
    reversed: Boolean = false,
    onClick: (() -> Unit)? = null,
    onCheckedChange: (Boolean) -> Unit = {}
) {
    val colors = AuraTheme.colors
    val rowInteractive = onClick != null || (hasSwitch && switchEnabled) || (!hasSwitch && showChevron)

    Surface(
        modifier = modifier,
        enabled = rowInteractive,
        onClick = {
            if (onClick != null) {
                onClick()
            } else if (hasSwitch && switchEnabled) {
                onCheckedChange(!checked)
            }
        },
        color = backgroundColor,
        shape = shape,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (description != null && reversed) {
                    Text(
                        text = description,
                        style = descriptionStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = text,
                        style = textStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isHighlighted) {
                        Surface(
                            modifier = Modifier.size(6.dp),
                            shape = CircleShape,
                            color = highlightColor
                        ) {}
                    }
                }

                if (description != null && !reversed) {
                    Text(
                        text = description,
                        style = descriptionStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (hasSwitch) {
                Column(horizontalAlignment = Alignment.End) {
                    if (switchText != null) {
                        Text(
                            text = switchText,
                            style = descriptionStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    AuraGlassSwitch(
                        enabled = switchEnabled,
                        checked = checked,
                        onCheckedChange = if (switchEnabled) onCheckedChange else null
                    )
                }
            } else if (showChevron) {
                Icon(
                    modifier = Modifier.size(16.dp),
                    imageVector = chevronIcon,
                    contentDescription = null,
                    tint = colors.textMuted
                )
            }
        }
    }
}

/**
 * Key-value detail row ported 1-to-1 from EasyWalletKMP's DetailRow.
 */
@Composable
fun AuraDetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subValue: String? = null,
    icon: ImageVector? = null,
    labelColor: Color = AuraTheme.colors.textSecondary,
    valueColor: Color = AuraTheme.colors.textPrimary
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = labelColor,
            fontSize = 14.sp,
            lineHeight = 14.sp
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = labelColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                color = valueColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 14.sp
            )
            if (subValue != null) {
                Text(
                    text = subValue,
                    color = labelColor,
                    fontSize = 13.sp,
                    lineHeight = 13.sp
                )
            }
        }
    }
}
