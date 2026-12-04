package com.doxart.aurakit.components.toggle

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
actual fun AuraGlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    enabled: Boolean
) {
    val colors = AuraTheme.colors
    val glassHighlight = if (colors.isDark) Color.White else colors.onSurface
    var isVisualPressed by remember { mutableStateOf(false) }

    LaunchedEffect(enabled) {
        if (!enabled) isVisualPressed = false
    }

    val switchScale by animateFloatAsState(
        targetValue = if (isVisualPressed && enabled) 1.05f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AuraIOSGlassSwitchScale"
    )

    val thumbWidth by animateDpAsState(
        targetValue = if (isVisualPressed && enabled) 31.dp else 27.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "AuraIOSGlassSwitchThumbWidth"
    )

    val targetThumbOffset = if (checked) (51.dp - 2.dp - thumbWidth) else 2.dp
    val thumbOffset by animateDpAsState(
        targetValue = targetThumbOffset,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AuraIOSGlassSwitchThumbOffset"
    )

    val gestureModifier = if (enabled && onCheckedChange != null) {
        Modifier.pointerInput(enabled, checked) {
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
                            onCheckedChange(!checked)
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

    val trackBrush = if (checked) {
        when {
            !enabled -> Brush.verticalGradient(
                listOf(
                    colors.primary.copy(alpha = 0.35f),
                    colors.primary.copy(alpha = 0.25f)
                )
            )
            isVisualPressed -> Brush.verticalGradient(
                listOf(
                    colors.primary.copy(alpha = 0.98f),
                    colors.primary.copy(alpha = 0.88f)
                )
            )
            else -> Brush.verticalGradient(
                listOf(
                    colors.primary.copy(alpha = 0.92f),
                    colors.primary.copy(alpha = 0.80f)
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
                    glassHighlight.copy(alpha = 0.22f),
                    glassHighlight.copy(alpha = 0.10f)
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
                    alpha = if (checked) {
                        if (isVisualPressed) 0.55f else 0.40f
                    } else {
                        if (isVisualPressed) 0.45f else 0.22f
                    }
                ),
                glassHighlight.copy(alpha = 0.06f),
                Color.Transparent
            )
        )
    )

    Box(
        modifier = modifier
            .scale(switchScale)
            .size(width = 51.dp, height = 31.dp)
            .clip(CircleShape)
            .background(trackBrush)
            .border(borderStroke, CircleShape)
            .semantics {
                role = Role.Switch
                this.onClick {
                    if (enabled && onCheckedChange != null) {
                        onCheckedChange(!checked)
                        true
                    } else false
                }
            }
            .then(gestureModifier)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset, y = 2.dp)
                .size(width = thumbWidth, height = 27.dp)
                .shadow(elevation = 2.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .border(BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.04f)), CircleShape)
        )
    }
}
