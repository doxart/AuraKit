package com.doxart.aurakit.components.foundation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.time.Clock
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle

actual fun Modifier.auraTouchBounce(
    enabled: Boolean,
    scaleTarget: Float
): Modifier = this.composed {
    if (!enabled) return@composed this

    var isVisualPressed by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val scale by animateFloatAsState(
        targetValue = if (isVisualPressed) scaleTarget else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AuraIOSTouchBounce"
    )

    this
        .scale(scale)
        .pointerInput(enabled) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val pressStart = Clock.System.now().toEpochMilliseconds()

                try {
                    val generator = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight)
                    generator.impactOccurred()
                } catch (_: Throwable) {}

                isVisualPressed = true

                val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                coroutineScope.launch {
                    if (up != null) {
                        val elapsed = Clock.System.now().toEpochMilliseconds() - pressStart
                        val remaining = 180L - elapsed
                        if (remaining > 0) {
                            delay(remaining)
                        }
                    }
                    isVisualPressed = false
                }
            }
        }
}
