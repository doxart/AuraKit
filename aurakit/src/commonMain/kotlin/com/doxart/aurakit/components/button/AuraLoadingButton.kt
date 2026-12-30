package com.doxart.aurakit.components.button

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.theme.AuraTheme
import kotlin.math.PI
import kotlin.math.sin

/**
 * Loader visual style used inside AuraKit buttons when `isLoading` is true.
 */
enum class AuraButtonLoaderStyle {
    /** Three animated bouncing dots (ported from EasyWalletKMP's PaywallLoadingDots). */
    Dots,
    /** Material 3 indeterminate circular progress indicator. */
    Circular
}

/**
 * Animated bouncing 3-dots loading indicator (ported from EasyWalletKMP).
 */
@Composable
fun AuraLoadingDots(
    modifier: Modifier = Modifier,
    dotSize: Dp = 6.dp,
    dotSpacing: Dp = 6.dp,
    color: Color = AuraTheme.colors.onPrimary
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AuraLoadingDots")
    val dotCount = 3

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AuraLoadingDotsWaveProgress"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(dotSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until dotCount) {
            val delay = i * 0.18f
            val phase = ((progress - delay) % 1f).let { if (it < 0f) it + 1f else it }
            val bounceOffset = if (phase < 0.5f) {
                -sin(phase * 2f * PI.toFloat()) * 5.dp.value
            } else {
                0f
            }
            val alpha = if (phase < 0.5f) {
                0.40f + 0.60f * sin(phase * 2f * PI.toFloat())
            } else {
                0.40f
            }

            Box(
                modifier = Modifier
                    .offset(y = bounceOffset.dp)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(color.copy(alpha = alpha))
            )
        }
    }
}

@Composable
internal fun AuraButtonLoaderContent(
    loaderStyle: AuraButtonLoaderStyle,
    color: Color,
    loadingText: String? = null,
    textStyle: TextStyle = AuraTheme.typography.labelLarge,
    spinnerSize: Dp = 18.dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        when (loaderStyle) {
            AuraButtonLoaderStyle.Dots -> AuraLoadingDots(color = color)
            AuraButtonLoaderStyle.Circular -> CircularProgressIndicator(
                modifier = Modifier.size(spinnerSize),
                color = color,
                strokeWidth = 2.dp,
                trackColor = color.copy(alpha = 0.2f)
            )
        }
        if (!loadingText.isNullOrEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = loadingText,
                style = textStyle,
                color = color,
                maxLines = 1
            )
        }
    }
}

/**
 * Full-width or custom-sized primary CTA button with built-in loading state (bouncing dots or spinner).
 * Renders unified Frost Glass styling across Android and iOS via [AuraButton].
 */
@Composable
fun AuraLoadingButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    loadingText: String? = null,
    loaderStyle: AuraButtonLoaderStyle = AuraButtonLoaderStyle.Dots,
    enabled: Boolean = true,
    variant: AuraButtonVariant = AuraButtonVariant.Primary,
    size: AuraButtonSize = AuraButtonSize.Medium,
    shape: Shape = AuraTheme.shapes.pill,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    useGlassOnIos: Boolean = true
) {
    AuraButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        isLoading = isLoading,
        loadingText = loadingText,
        loaderStyle = loaderStyle,
        enabled = enabled,
        variant = variant,
        size = size,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        useGlassOnIos = useGlassOnIos
    )
}
