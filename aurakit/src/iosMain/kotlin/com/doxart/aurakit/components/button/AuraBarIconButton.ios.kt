package com.doxart.aurakit.components.button

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.theme.AuraTheme
import kotlin.time.Clock
import kotlinx.coroutines.delay
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle

@Composable
actual fun AuraBarIconButton(
    modifier: Modifier,
    icon: ImageVector,
    contentDescription: String?,
    enabled: Boolean,
    isPrimary: Boolean,
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    AuraBarIconButton(
        modifier = modifier,
        contentDescription = contentDescription,
        enabled = enabled,
        isPrimary = isPrimary,
        size = size,
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) {
                if (enabled) colors.onPrimary else colors.onPrimary.copy(alpha = 0.45f)
            } else {
                if (enabled) colors.onSurface.copy(alpha = 0.92f) else colors.onSurface.copy(alpha = 0.35f)
            },
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
actual fun AuraBarIconButton(
    modifier: Modifier,
    contentDescription: String?,
    enabled: Boolean,
    isPrimary: Boolean,
    size: Dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = AuraTheme.colors
    val glassHighlight = if (colors.isDark) Color.White else colors.onSurface
    var isVisualPressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)

    LaunchedEffect(enabled) {
        if (!enabled) isVisualPressed = false
    }

    val scale by animateFloatAsState(
        targetValue = if (isVisualPressed && enabled) 1.10f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AuraIOSBarIconButtonScale"
    )

    val gestureModifier = if (enabled) {
        Modifier.pointerInput(enabled) {
            detectTapGestures(
                onPress = {
                    val pressStart = Clock.System.now().toEpochMilliseconds()
                    try {
                        val generator = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight)
                        generator.impactOccurred()
                    } catch (_: Throwable) {}

                    isVisualPressed = true
                    try {
                        val released = tryAwaitRelease()
                        if (released) {
                            currentOnClick()
                            val elapsed = Clock.System.now().toEpochMilliseconds() - pressStart
                            val remaining = 180L - elapsed
                            if (remaining > 0) {
                                delay(remaining)
                            }
                        }
                    } finally {
                        isVisualPressed = false
                    }
                }
            )
        }
    } else Modifier

    val bodyBrush = if (isPrimary) {
        when {
            !enabled -> Brush.verticalGradient(
                listOf(
                    colors.primary.copy(alpha = 0.22f),
                    colors.primary.copy(alpha = 0.12f)
                )
            )
            isVisualPressed -> Brush.verticalGradient(
                listOf(
                    colors.primary.copy(alpha = 0.96f),
                    colors.primary.copy(alpha = 0.86f)
                )
            )
            else -> Brush.verticalGradient(
                listOf(
                    colors.primary.copy(alpha = 0.88f),
                    colors.primary.copy(alpha = 0.78f)
                )
            )
        }
    } else {
        when {
            !enabled -> Brush.verticalGradient(
                listOf(
                    glassHighlight.copy(alpha = 0.05f),
                    glassHighlight.copy(alpha = 0.02f)
                )
            )
            isVisualPressed -> Brush.verticalGradient(
                listOf(
                    glassHighlight.copy(alpha = 0.28f),
                    glassHighlight.copy(alpha = 0.14f)
                )
            )
            else -> Brush.verticalGradient(
                listOf(
                    glassHighlight.copy(alpha = 0.13f),
                    glassHighlight.copy(alpha = 0.05f)
                )
            )
        }
    }

    val borderStroke = BorderStroke(
        width = 0.5.dp,
        brush = Brush.verticalGradient(
            listOf(
                glassHighlight.copy(
                    alpha = if (isPrimary) {
                        if (isVisualPressed) 0.55f else if (enabled) 0.42f else 0.15f
                    } else {
                        if (isVisualPressed) 0.50f else 0.22f
                    }
                ),
                glassHighlight.copy(alpha = if (isPrimary) 0.10f else 0.08f),
                Color.Transparent
            )
        )
    )

    val contentTint = if (isPrimary) {
        if (enabled) colors.onPrimary else colors.onPrimary.copy(alpha = 0.45f)
    } else {
        if (enabled) colors.onSurface.copy(alpha = 0.92f) else colors.onSurface.copy(alpha = 0.35f)
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(bodyBrush)
            .border(borderStroke, CircleShape)
            .semantics {
                role = Role.Button
                this.onClick {
                    if (enabled) {
                        onClick()
                        true
                    } else false
                }
            }
            .then(gestureModifier),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentTint) {
            content()
        }
    }
}
