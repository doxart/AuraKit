package com.doxart.aurakit.components.appbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.components.button.AuraBarIconButton
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

/**
 * Sheet / modal top bar ported 1-to-1 from EasyWalletKMP's PopTopBar, adapted to AuraTheme.
 * Features a circular [AuraBarIconButton] on the leading edge, a centered title, and an optional
 * primary confirm/next [AuraBarIconButton] or custom [trailing] slot on the trailing edge.
 */
@Composable
fun AuraPopTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backIcon: ImageVector = AuraIcons.Close,
    backContentDescription: String? = "Back",
    continueIcon: ImageVector? = null,
    continueContentDescription: String? = "Confirm",
    continueEnabled: Boolean = true,
    onContinue: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    titleColor: Color = AuraTheme.colors.onSurface,
    titleStyle: TextStyle = AuraTheme.typography.titleLarge
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AuraBarIconButton(
            icon = backIcon,
            contentDescription = backContentDescription,
            enabled = true,
            isPrimary = false,
            onClick = onBack
        )

        Text(
            text = title,
            style = titleStyle,
            color = titleColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (trailing != null) {
            trailing()
        } else if (onContinue != null) {
            AuraBarIconButton(
                icon = continueIcon ?: AuraIcons.Check,
                contentDescription = continueContentDescription,
                enabled = continueEnabled,
                isPrimary = true,
                onClick = onContinue
            )
        } else {
            Spacer(Modifier.size(38.dp))
        }
    }
}
