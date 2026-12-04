package com.doxart.aurakit.components.button

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.theme.AuraTheme
import kotlin.time.Clock
import kotlinx.coroutines.delay
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle

@Composable
actual fun AuraGlassButton(
    modifier: Modifier,
    onClick: () -> Unit,
    enabled: Boolean,
    backgroundColor: Color,
    contentColor: Color,
    shape: Shape,
    content: @Composable () -> Unit
) {
    var isVisualPressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)
    val glassHighlight = if (AuraTheme.colors.isDark) Color.White else AuraTheme.colors.onSurface

    LaunchedEffect(enabled) {
        if (!enabled) isVisualPressed = false
    }

    val scale by animateFloatAsState(
        targetValue = if (isVisualPressed && enabled) 1.07f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AuraIOSGlassButtonScale"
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

    val bodyBrush = when {
        backgroundColor == Color.Transparent -> {
            if (isVisualPressed) {
                Brush.verticalGradient(
                    listOf(
                        glassHighlight.copy(alpha = 0.18f),
                        glassHighlight.copy(alpha = 0.08f)
                    )
                )
            } else {
                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
            }
        }
        backgroundColor != Color.Unspecified -> {
            val baseAlpha = backgroundColor.alpha
            val (topAlpha, bottomAlpha) = if (baseAlpha == 1f) {
                0.90f to 0.80f
            } else {
                baseAlpha to (baseAlpha * 0.75f).coerceAtLeast(0.04f)
            }
            when {
                !enabled -> Brush.verticalGradient(
                    listOf(
                        backgroundColor.copy(alpha = topAlpha * 0.30f),
                        backgroundColor.copy(alpha = bottomAlpha * 0.30f)
                    )
                )
                isVisualPressed -> Brush.verticalGradient(
                    listOf(
                        backgroundColor.copy(alpha = (topAlpha * 1.35f).coerceAtMost(1f)),
                        backgroundColor.copy(alpha = (bottomAlpha * 1.35f).coerceAtMost(1f))
                    )
                )
                else -> Brush.verticalGradient(
                    listOf(
                        backgroundColor.copy(alpha = topAlpha),
                        backgroundColor.copy(alpha = bottomAlpha)
                    )
                )
            }
        }
        else -> {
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
    }

    val hasBorder = backgroundColor != Color.Transparent || isVisualPressed
    val borderStroke = if (hasBorder) {
        BorderStroke(
            width = 0.5.dp,
            brush = Brush.verticalGradient(
                listOf(
                    glassHighlight.copy(
                        alpha = when {
                            backgroundColor != Color.Unspecified && backgroundColor != Color.Transparent -> {
                                if (isVisualPressed) 0.55f else 0.40f
                            }
                            else -> {
                                if (isVisualPressed) 0.45f else 0.22f
                            }
                        }
                    ),
                    glassHighlight.copy(alpha = 0.08f),
                    Color.Transparent
                )
            )
        )
    } else null

    val baseModifier = modifier
        .scale(scale)
        .clip(shape)
        .background(bodyBrush)

    val borderedModifier = if (borderStroke != null) {
        baseModifier.border(borderStroke, shape)
    } else {
        baseModifier
    }

    val resolvedContent = if (enabled) contentColor else contentColor.copy(alpha = 0.45f)

    Box(
        modifier = borderedModifier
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
        CompositionLocalProvider(LocalContentColor provides resolvedContent) {
            content()
        }
    }
}
