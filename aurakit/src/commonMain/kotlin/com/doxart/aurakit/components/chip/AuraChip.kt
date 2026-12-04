package com.doxart.aurakit.components.chip

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ChipColors
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doxart.aurakit.components.foundation.auraTouchBounce
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

object AuraChipDefaults {
    val Height = 42.dp
    val IconSize = 18.dp

    @Composable
    fun selectableColors(): SelectableChipColors {
        val c = AuraTheme.colors
        return InputChipDefaults.inputChipColors(
            containerColor = c.surface,
            labelColor = c.textSecondary,
            leadingIconColor = c.textSecondary,
            selectedContainerColor = c.primaryContainer,
            selectedLabelColor = c.onPrimaryContainer,
            selectedLeadingIconColor = c.primary,
            selectedTrailingIconColor = c.primary
        )
    }

    @Composable
    fun actionColors(): ChipColors {
        val c = AuraTheme.colors
        return AssistChipDefaults.assistChipColors(
            containerColor = c.surface,
            labelColor = c.textPrimary,
            leadingIconContentColor = c.primary,
            trailingIconContentColor = c.textSecondary
        )
    }
}

/**
 * Selectable chip with touch bounce and trailing checkmark when selected,
 * ported 1-to-1 from EasyWalletKMP's CategoryChip and adapted to AuraTheme.
 */
@Composable
fun AuraSelectableChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.height(AuraChipDefaults.Height),
    icon: ImageVector? = null,
    selectedTrailingIcon: ImageVector = AuraIcons.Check,
    enabled: Boolean = true,
    shape: Shape = AuraTheme.shapes.lg,
    border: BorderStroke? = BorderStroke(
        width = AuraTheme.sizing.strokeThin,
        color = if (selected) AuraTheme.colors.primary else AuraTheme.colors.outline
    ),
    colors: SelectableChipColors = AuraChipDefaults.selectableColors()
) {
    InputChip(
        modifier = modifier.auraTouchBounce(enabled = enabled),
        onClick = onClick,
        enabled = enabled,
        selected = selected,
        shape = shape,
        border = border,
        colors = colors,
        label = {
            Text(
                text = title,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp
            )
        },
        leadingIcon = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(AuraChipDefaults.IconSize)
                )
            }
        },
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = selectedTrailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(AuraChipDefaults.IconSize)
                )
            }
        } else null
    )
}

/**
 * Action chip with touch bounce and optional trailing slot (e.g. badge or icon),
 * ported 1-to-1 from EasyWalletKMP's ExtraChip and adapted to AuraTheme.
 */
@Composable
fun AuraActionChip(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.height(AuraChipDefaults.Height),
    icon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    shape: Shape = AuraTheme.shapes.lg,
    border: BorderStroke = BorderStroke(AuraTheme.sizing.strokeThin, AuraTheme.colors.outline),
    colors: ChipColors = AuraChipDefaults.actionColors()
) {
    AssistChip(
        modifier = modifier.auraTouchBounce(enabled = enabled),
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        border = border,
        colors = colors,
        label = {
            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        },
        leadingIcon = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(AuraChipDefaults.IconSize)
                )
            }
        },
        trailingIcon = trailingIcon
    )
}
