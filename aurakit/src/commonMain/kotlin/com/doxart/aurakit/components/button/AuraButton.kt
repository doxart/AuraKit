package com.doxart.aurakit.components.button

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.AuraPlatformOs
import com.doxart.aurakit.getPlatform
import com.doxart.aurakit.theme.AuraTheme

enum class AuraButtonVariant {
    Primary,
    Secondary,
    Surface,
    Glass,
    Outlined,
    Ghost,
    Destructive
}

enum class AuraButtonSize {
    Small,
    Medium,
    Large
}

@Immutable
data class AuraButtonColors(
    val containerColor: Color,
    val contentColor: Color,
    val borderColor: Color = Color.Transparent
)

object AuraButtonDefaults {
    @Composable
    fun colorsFor(
        variant: AuraButtonVariant,
        containerColor: Color = Color.Unspecified,
        contentColor: Color = Color.Unspecified
    ): AuraButtonColors {
        val c = AuraTheme.colors
        val base = when (variant) {
            AuraButtonVariant.Primary -> AuraButtonColors(
                containerColor = c.primary,
                contentColor = c.onPrimary
            )
            AuraButtonVariant.Secondary -> AuraButtonColors(
                containerColor = c.secondary,
                contentColor = c.onSecondary
            )
            AuraButtonVariant.Surface -> AuraButtonColors(
                containerColor = c.surfaceElevated,
                contentColor = c.onSurface
            )
            AuraButtonVariant.Glass -> AuraButtonColors(
                containerColor = Color.Unspecified,
                contentColor = c.onSurface,
                borderColor = c.outline.copy(alpha = 0.5f)
            )
            AuraButtonVariant.Outlined -> AuraButtonColors(
                containerColor = Color.Transparent,
                contentColor = c.onSurface,
                borderColor = c.outline
            )
            AuraButtonVariant.Ghost -> AuraButtonColors(
                containerColor = Color.Transparent,
                contentColor = c.primary
            )
            AuraButtonVariant.Destructive -> AuraButtonColors(
                containerColor = c.error,
                contentColor = c.onError
            )
        }
        return base.copy(
            containerColor = if (containerColor != Color.Unspecified) containerColor else base.containerColor,
            contentColor = if (contentColor != Color.Unspecified) contentColor else base.contentColor
        )
    }

    @Composable
    fun minHeight(size: AuraButtonSize): Dp = when (size) {
        AuraButtonSize.Small -> AuraTheme.sizing.controlSm
        AuraButtonSize.Medium -> 46.dp
        AuraButtonSize.Large -> AuraTheme.sizing.controlLg
    }

    @Composable
    fun contentPadding(size: AuraButtonSize): PaddingValues = when (size) {
        AuraButtonSize.Small -> PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        AuraButtonSize.Medium -> PaddingValues(horizontal = 16.dp, vertical = 10.dp)
        AuraButtonSize.Large -> PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    }

    @Composable
    fun iconSize(size: AuraButtonSize): Dp = when (size) {
        AuraButtonSize.Small -> 16.dp
        AuraButtonSize.Medium -> 20.dp
        AuraButtonSize.Large -> 22.dp
    }

    @Composable
    fun textStyle(size: AuraButtonSize): TextStyle = when (size) {
        AuraButtonSize.Small -> AuraTheme.typography.labelMedium
        AuraButtonSize.Medium -> AuraTheme.typography.labelLarge
        AuraButtonSize.Large -> AuraTheme.typography.titleMedium
    }
}

/**
 * Primary horizontal button component for AuraKit, adapted from EasyWalletKMP's button system.
 * Supports icons, variants, sizes, loading indicators (dots or circular), elevation, and iOS Liquid Glass.
 */
@Composable
fun AuraButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    isLoading: Boolean = false,
    loadingText: String? = null,
    loaderStyle: AuraButtonLoaderStyle = AuraButtonLoaderStyle.Dots,
    enabled: Boolean = true,
    variant: AuraButtonVariant = AuraButtonVariant.Primary,
    size: AuraButtonSize = AuraButtonSize.Medium,
    shape: Shape = AuraTheme.shapes.pill,
    elevated: Boolean = false,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    textStyle: TextStyle? = null,
    contentPadding: PaddingValues? = null,
    useGlassOnIos: Boolean = true
) {
    val isIos = remember { getPlatform().os == AuraPlatformOs.IOS }
    val resolvedColors = AuraButtonDefaults.colorsFor(
        variant = variant,
        containerColor = containerColor,
        contentColor = contentColor
    )
    val resolvedMinHeight = AuraButtonDefaults.minHeight(size)
    val resolvedPadding = contentPadding ?: AuraButtonDefaults.contentPadding(size)
    val resolvedIconSize = AuraButtonDefaults.iconSize(size)
    val resolvedTextStyle = textStyle ?: AuraButtonDefaults.textStyle(size)
    val isClickable = enabled && !isLoading
    val visualContentColor = if (enabled) resolvedColors.contentColor else resolvedColors.contentColor.copy(alpha = 0.45f)

    val buttonContent: @Composable () -> Unit = {
        AnimatedContent(
            targetState = isLoading,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
            },
            label = "AuraButtonLoadingTransition"
        ) { loading ->
            if (loading) {
                Row(
                    modifier = Modifier.padding(resolvedPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    AuraButtonLoaderContent(
                        loaderStyle = loaderStyle,
                        color = visualContentColor,
                        loadingText = loadingText,
                        textStyle = resolvedTextStyle,
                        spinnerSize = resolvedIconSize
                    )
                }
            } else {
                Row(
                    modifier = Modifier.padding(resolvedPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(resolvedIconSize),
                            tint = visualContentColor
                        )
                    }
                    if (!text.isNullOrEmpty()) {
                        Text(
                            text = text,
                            style = resolvedTextStyle,
                            color = visualContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (trailingIcon != null) {
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(resolvedIconSize),
                            tint = visualContentColor
                        )
                    }
                }
            }
        }
    }

    val useGlass = variant == AuraButtonVariant.Glass || (isIos && useGlassOnIos && variant != AuraButtonVariant.Outlined)

    if (useGlass) {
        AuraGlassButton(
            modifier = modifier.heightIn(min = resolvedMinHeight),
            onClick = { if (isClickable) onClick() },
            enabled = enabled,
            backgroundColor = resolvedColors.containerColor,
            contentColor = visualContentColor,
            shape = shape,
            content = buttonContent
        )
    } else {
        val bg = when {
            resolvedColors.containerColor == Color.Transparent -> Color.Transparent
            resolvedColors.containerColor == Color.Unspecified -> AuraTheme.colors.surfaceElevated
            enabled -> resolvedColors.containerColor
            else -> resolvedColors.containerColor.copy(alpha = 0.38f)
        }
        val border = if (resolvedColors.borderColor != Color.Transparent) {
            BorderStroke(
                width = AuraTheme.sizing.strokeThin,
                color = if (enabled) resolvedColors.borderColor else resolvedColors.borderColor.copy(alpha = 0.4f)
            )
        } else null

        Surface(
            modifier = modifier.heightIn(min = resolvedMinHeight),
            shape = shape,
            color = bg,
            contentColor = visualContentColor,
            border = border,
            shadowElevation = if (elevated && enabled) 4.dp else 0.dp,
            onClick = { if (isClickable) onClick() },
            enabled = enabled
        ) {
            buttonContent()
        }
    }
}

/**
 * Vertical icon-above-label button (ported from EasyWalletKMP's ButtonVertical).
 */
@Composable
fun AuraVerticalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    text: String? = null,
    isLoading: Boolean = false,
    loaderStyle: AuraButtonLoaderStyle = AuraButtonLoaderStyle.Dots,
    enabled: Boolean = true,
    elevated: Boolean = true,
    shape: Shape = AuraTheme.shapes.xl,
    iconSize: Dp = 28.dp,
    containerColor: Color = AuraTheme.colors.surfaceElevated,
    contentColor: Color = AuraTheme.colors.onSurface,
    textStyle: TextStyle = AuraTheme.typography.labelMedium
) {
    val effectiveEnabled = enabled && !isLoading
    Card(
        modifier = modifier.wrapContentWidth(),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.4f),
            disabledContentColor = contentColor.copy(alpha = 0.45f)
        ),
        shape = shape,
        onClick = onClick,
        enabled = effectiveEnabled,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (elevated && effectiveEnabled) 4.dp else 0.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                AuraButtonLoaderContent(
                    loaderStyle = loaderStyle,
                    color = contentColor,
                    spinnerSize = iconSize
                )
            } else {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = text,
                        modifier = Modifier.size(iconSize)
                    )
                }
                if (!text.isNullOrEmpty()) {
                    Text(
                        text = text,
                        style = textStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
