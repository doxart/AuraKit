package com.doxart.aurakit.components.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.AuraPlatformOs
import com.doxart.aurakit.getPlatform
import com.doxart.aurakit.theme.AuraTheme

/**
 * Two-step confirmation button (ported from EasyWalletKMP's ConfirmButton).
 * First tap enters confirmation state; second tap invokes [onConfirm].
 */
@Composable
fun AuraConfirmButton(
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(44.dp),
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loaderStyle: AuraButtonLoaderStyle = AuraButtonLoaderStyle.Dots,
    confirmContainerColor: Color = AuraTheme.colors.error,
    confirmContentColor: Color = AuraTheme.colors.onError,
    idleContentColor: Color = AuraTheme.colors.error,
    shape: Shape = AuraTheme.shapes.xl
) {
    var isConfirming by remember { mutableStateOf(false) }
    val isIos = remember { getPlatform().os == AuraPlatformOs.IOS }
    val effectiveEnabled = enabled && !isLoading

    val animatedBg by animateColorAsState(
        targetValue = if (isConfirming) confirmContainerColor else Color.Transparent,
        animationSpec = tween(AuraTheme.motion.durationShortMs),
        label = "AuraConfirmBg"
    )
    val animatedFg by animateColorAsState(
        targetValue = if (isConfirming) confirmContentColor else idleContentColor,
        animationSpec = tween(AuraTheme.motion.durationShortMs),
        label = "AuraConfirmFg"
    )

    val handleClick = {
        if (!isConfirming) {
            isConfirming = true
        } else {
            onConfirm()
            isConfirming = false
        }
    }

    if (isIos) {
        AuraGlassButton(
            onClick = handleClick,
            modifier = modifier,
            enabled = effectiveEnabled,
            backgroundColor = animatedBg,
            contentColor = animatedFg,
            shape = shape
        ) {
            if (isLoading) {
                AuraButtonLoaderContent(
                    loaderStyle = loaderStyle,
                    color = animatedFg
                )
            } else {
                Text(
                    text = if (!isConfirming) text else confirmText,
                    color = animatedFg,
                    style = AuraTheme.typography.labelLarge
                )
            }
        }
    } else {
        if (isConfirming) {
            AuraButton(
                onClick = handleClick,
                modifier = modifier,
                text = confirmText,
                isLoading = isLoading,
                loaderStyle = loaderStyle,
                enabled = enabled,
                shape = shape,
                containerColor = confirmContainerColor,
                contentColor = confirmContentColor,
                useGlassOnIos = false
            )
        } else {
            TextButton(
                onClick = handleClick,
                modifier = modifier,
                enabled = effectiveEnabled,
                shape = shape
            ) {
                if (isLoading) {
                    AuraButtonLoaderContent(
                        loaderStyle = loaderStyle,
                        color = idleContentColor
                    )
                } else {
                    Text(
                        text = text,
                        color = idleContentColor,
                        style = AuraTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
