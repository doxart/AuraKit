package com.doxart.aurakit.components.foundation

import android.view.HapticFeedbackConstants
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
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

actual fun Modifier.auraTouchBounce(
    enabled: Boolean,
    scaleTarget: Float
): Modifier = this.composed {
    if (!enabled) return@composed this

    var isVisualPressed by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val view = LocalView.current

    val scale by animateFloatAsState(
        targetValue = if (isVisualPressed) scaleTarget else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AuraAndroidTouchBounce"
    )

    this
        .scale(scale)
        .pointerInput(enabled) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val pressStart = System.currentTimeMillis()

                try {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                } catch (_: Throwable) {}

                isVisualPressed = true

                val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                coroutineScope.launch {
                    if (up != null) {
                        val elapsed = System.currentTimeMillis() - pressStart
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
