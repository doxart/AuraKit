package com.doxart.aurakit.components.modal

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import com.doxart.aurakit.components.button.AuraButton
import com.doxart.aurakit.components.button.AuraButtonLoaderStyle
import com.doxart.aurakit.components.button.AuraButtonVariant
import com.doxart.aurakit.getFullScreenDialogProperties
import com.doxart.aurakit.theme.AuraTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

private fun auraSmoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private object AuraSheetMorphDefaults {
    val FallbackHorizontalMargin = 20.dp
    val FallbackBottomPadding = 6.dp
    val FallbackBarHeight = 64.dp
    val FallbackRowGap = 10.dp
    val CenterOriginPillWidth = 76.dp
    val CenterOriginPillHeight = 58.dp
    val ContentRevealSlideOffset = 16.dp
    val GlassStrokeWidth = 0.75.dp

    val WidthExpandEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val HeightCollapseEasing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)
    val WidthCollapseEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1.0f)

    const val OpenWidthDurationMs = 220
    const val OpenHeightStartDelayMs = 190L
    const val OpenContentDelayMs = 55L
    const val OpenContentDurationMs = 220
    const val OpenScrimDurationMs = 340

    const val CloseContentDurationMs = 120
    const val CloseHeightDurationMs = 230
    const val CloseWidthDurationMs = 200
    const val CloseShellCrossfadeMs = 55
    const val CloseScrimDurationMs = 400
}

private data class AuraSheetMorphGeometry(
    val startLeft: Float,
    val startRight: Float,
    val phase1Left: Float,
    val phase1Right: Float,
    val startHeight: Float,
    val startBottomY: Float,
    val targetLeft: Float,
    val targetRight: Float,
    val targetBottomY: Float,
    val maxContentHeight: Int,
    val isCenteredOrigin: Boolean = false,
) {
    fun currentLeft(wP: Float, hP: Float): Float {
        val stage1Left = lerp(startLeft, phase1Left, wP)
        return lerp(stage1Left, targetLeft, hP)
    }

    fun currentRight(wP: Float, hP: Float): Float {
        val stage1Right = lerp(startRight, phase1Right, wP)
        return lerp(stage1Right, targetRight, hP)
    }
}

private class AuraSheetMorphLayoutCache {
    var geometry: AuraSheetMorphGeometry? = null
    var contentHeight: Int = 0
}

/**
 * Full-screen animated sheet/modal dialog container with nested-scroll & drag-to-dismiss physics
 * and two-phase bottom-bar morphing animation.
 *
 * When an [com.doxart.aurakit.components.navigation.AuraExpandableBottomBar] is active on screen:
 * 1. **Phase 1 (Horizontal):** Expands smoothly from the active wide bottom bar pill (left tabs or
 *    right search bar) to the bottom bar's outer span with the anchored edge locked.
 * 2. **Phase 2 (Vertical):** Expands smoothly upward to the sheet's requested height while
 *    breathing outward to [cardHorizontalInset] and transitioning smoothly from the bottom bar's
 *    surface (or live liquid-glass [AuraBottomBarSheetOverlay]) into [sheetContainerColor].
 *
 * On screens without a bottom bar, the sheet expands symmetrically from bottom-center.
 */
@Composable
fun AuraSheetDialog(
    onDismiss: () -> Unit,
    alignment: Alignment = Alignment.BottomCenter,
    enableDrag: Boolean = true,
    maxHeightFraction: Float = 0.94f,
    scrimColor: Color = Color.Black.copy(alpha = 0.6f),
    sheetContainerColor: Color = AuraTheme.colors.surfaceVariant,
    cardHorizontalInset: Dp = 8.dp,
    morphCornerRadius: Dp = AuraTheme.shapes.corners.xxl,
    sheetController: AuraBottomBarSheetController? = LocalAuraBottomBarSheetController.current,
    onPullDown: (() -> Boolean)? = null,
    content: @Composable BoxScope.(close: () -> Unit) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val themeColors = AuraTheme.colors

    val sheetId = remember { sheetController?.registerSheet() ?: -1L }
    val capturedAnchor = remember { sheetController?.activeAnchorForNewSheet }

    DisposableEffect(sheetId) {
        onDispose {
            if (sheetId >= 0L) {
                sheetController?.releaseSheet(sheetId)
            }
        }
    }

    val widthProgress = remember { Animatable(0f) }
    val heightProgress = remember { Animatable(0f) }
    val contentProgress = remember { Animatable(0f) }
    val scrimProgress = remember { Animatable(0f) }
    val shellFadeOut = remember { Animatable(1f) }
    val offsetY = remember { Animatable(0f) }
    val layoutCache = remember { AuraSheetMorphLayoutCache() }

    var isSettled by remember { mutableStateOf(false) }
    var isClosing by remember { mutableStateOf(false) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    var morphJob by remember { mutableStateOf<Job?>(null) }
    var hostOriginInWindow by remember { mutableStateOf<Offset?>(null) }

    val useLiveOverlayHost = sheetId >= 0L && sheetController?.isPrimaryOverlayMorph(sheetId) == true

    fun pushOverlayMorphFrame(active: Boolean, glassAlpha: Float = 1f) {
        if (sheetId < 0L || sheetController?.isPrimaryOverlayMorph(sheetId) != true) return
        val geom = layoutCache.geometry
        if (!active || geom == null) {
            sheetController.updateGlassMorph(
                id = sheetId,
                leftInWindowPx = 0f,
                topInWindowPx = 0f,
                widthPx = 0f,
                heightPx = 0f,
                glassAlpha = 0f,
                active = false,
            )
            return
        }
        val wP = widthProgress.value.coerceIn(0f, 1f)
        val hP = heightProgress.value.coerceIn(0f, 1f)
        val curLeft = geom.currentLeft(wP, hP)
        val curRight = geom.currentRight(wP, hP)
        val curW = (curRight - curLeft).coerceAtLeast(1f)
        val targetH = layoutCache.contentHeight.toFloat().coerceAtLeast(geom.startHeight)
        val curH = lerp(geom.startHeight, targetH, hP).coerceAtLeast(1f)
        val curBottomY = lerp(geom.startBottomY, geom.targetBottomY, hP)
        val curTop = curBottomY - curH + offsetY.value
        val dialogOrigin = hostOriginInWindow ?: Offset.Zero

        sheetController.updateGlassMorph(
            id = sheetId,
            leftInWindowPx = curLeft + dialogOrigin.x,
            topInWindowPx = curTop + dialogOrigin.y,
            widthPx = curW,
            heightPx = curH,
            glassAlpha = glassAlpha,
            active = true,
        )
    }

    val requestClose: () -> Unit = {
        if (!isClosing) {
            isClosing = true
            isSettled = false
            keyboardController?.hide()
            focusManager.clearFocus()
            settleJob?.cancel()
            morphJob?.cancel()
            pushOverlayMorphFrame(active = true, glassAlpha = 1f)
            morphJob = coroutineScope.launch {
                launch {
                    scrimProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = AuraSheetMorphDefaults.CloseScrimDurationMs,
                            easing = FastOutSlowInEasing
                        )
                    ) {
                        sheetController?.updateScrim(sheetId, value, scrimColor)
                    }
                }

                launch {
                    contentProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = AuraSheetMorphDefaults.CloseContentDurationMs,
                            easing = FastOutSlowInEasing
                        )
                    )
                }

                if (offsetY.value > 0f) {
                    launch {
                        offsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(
                                durationMillis = AuraSheetMorphDefaults.CloseHeightDurationMs,
                                easing = FastOutSlowInEasing
                            )
                        ) {
                            pushOverlayMorphFrame(active = true, glassAlpha = 1f)
                        }
                    }
                }

                // Reverse Phase 1: Collapse vertically back down to bottom bar height
                if (heightProgress.value > 0.01f) {
                    heightProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = AuraSheetMorphDefaults.CloseHeightDurationMs,
                            easing = AuraSheetMorphDefaults.HeightCollapseEasing
                        )
                    ) {
                        pushOverlayMorphFrame(active = true, glassAlpha = 1f)
                    }
                } else {
                    heightProgress.snapTo(0f)
                    pushOverlayMorphFrame(active = true, glassAlpha = 1f)
                }

                // Reverse Phase 2: Retract horizontally back into the anchor pill (or center)
                if (widthProgress.value > 0.01f) {
                    widthProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = AuraSheetMorphDefaults.CloseWidthDurationMs,
                            easing = AuraSheetMorphDefaults.WidthCollapseEasing
                        )
                    ) {
                        pushOverlayMorphFrame(active = true, glassAlpha = 1f)
                    }
                } else {
                    widthProgress.snapTo(0f)
                    pushOverlayMorphFrame(active = true, glassAlpha = 1f)
                }

                val isPrimaryOverlay = sheetId >= 0L && sheetController?.isPrimaryOverlayMorph(sheetId) == true
                if (sheetId >= 0L) {
                    sheetController?.releaseSheet(sheetId)
                }

                if (!isPrimaryOverlay) {
                    shellFadeOut.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = AuraSheetMorphDefaults.CloseShellCrossfadeMs,
                            easing = FastOutSlowInEasing
                        )
                    )
                }

                onDismiss()
            }
        }
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        pushOverlayMorphFrame(active = true, glassAlpha = 1f)
        if (sheetId >= 0L) {
            sheetController?.claimAnchorPill(sheetId)
        }
        morphJob = coroutineScope.launch {
            launch {
                scrimProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = AuraSheetMorphDefaults.OpenScrimDurationMs,
                        easing = FastOutSlowInEasing
                    )
                ) {
                    sheetController?.updateScrim(sheetId, value, scrimColor)
                }
            }

            // Phase 1: Horizontal expansion from anchor pill to bottom bar span (or center outward)
            launch {
                widthProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = AuraSheetMorphDefaults.OpenWidthDurationMs,
                        easing = AuraSheetMorphDefaults.WidthExpandEasing
                    )
                ) {
                    pushOverlayMorphFrame(active = true, glassAlpha = 1f)
                }
            }

            delay(AuraSheetMorphDefaults.OpenHeightStartDelayMs)

            // Phase 2: Vertical expansion upward with smooth width breathing and surface solidification
            val heightJob = launch {
                heightProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.90f,
                        stiffness = 340f
                    )
                ) {
                    pushOverlayMorphFrame(active = true, glassAlpha = 1f)
                }
            }

            launch {
                delay(AuraSheetMorphDefaults.OpenContentDelayMs)
                contentProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = AuraSheetMorphDefaults.OpenContentDurationMs,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            heightJob.join()
            widthProgress.snapTo(1f)
            heightProgress.snapTo(1f)
            contentProgress.snapTo(1f)
            scrimProgress.snapTo(1f)
            sheetController?.updateScrim(sheetId, 1f, scrimColor)
            if (!isClosing) {
                isSettled = true
                pushOverlayMorphFrame(active = false, glassAlpha = 0f)
            }
        }
    }

    val handleFlingOrDragStop: (velocity: Float) -> Unit = { velocity ->
        settleJob?.cancel()
        settleJob = coroutineScope.launch {
            val currentContentHeight = layoutCache.contentHeight
            val threshold = if (currentContentHeight > 0) currentContentHeight * 0.35f else 180f
            val shouldDismiss = when {
                velocity < -300f -> false
                velocity > 1000f && offsetY.value > 30f -> true
                offsetY.value > threshold -> true
                else -> false
            }

            if (shouldDismiss) {
                val handled = onPullDown?.invoke() ?: false
                if (handled) {
                    offsetY.animateTo(
                        targetValue = 0f,
                        initialVelocity = velocity,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                } else {
                    requestClose()
                }
            } else {
                offsetY.animateTo(
                    targetValue = 0f,
                    initialVelocity = velocity,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    val nestedScrollConnection = remember(enableDrag, isSettled, onPullDown) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!enableDrag || !isSettled) return Offset.Zero
                if (available.y < 0f && offsetY.value > 0f) {
                    val newOffset = (offsetY.value + available.y).coerceAtLeast(0f)
                    val consumedY = newOffset - offsetY.value
                    coroutineScope.launch { offsetY.snapTo(newOffset) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (!enableDrag || !isSettled) return Offset.Zero
                if (available.y > 0f) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    val resistance = 0.72f
                    val newOffset = (offsetY.value + available.y * resistance).coerceAtLeast(0f)
                    val consumedY = newOffset - offsetY.value
                    coroutineScope.launch { offsetY.snapTo(newOffset) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!enableDrag || !isSettled) return Velocity.Zero
                if (offsetY.value > 0f) {
                    handleFlingOrDragStop(available.y)
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!enableDrag || !isSettled) return Velocity.Zero
                if (offsetY.value > 0f) {
                    handleFlingOrDragStop(available.y)
                }
                return Velocity.Zero
            }
        }
    }

    val fallbackPillStartColor = capturedAnchor?.containerColor
        ?.takeIf { it != Color.Unspecified && it.alpha > 0.05f }
        ?: themeColors.surfaceElevated.copy(alpha = 0.90f)
    val fallbackPillBorderColor = capturedAnchor?.borderColor
        ?.takeIf { it != Color.Unspecified }
        ?: themeColors.outline.copy(alpha = 0.55f)
    val fallbackStrokeDp = capturedAnchor?.borderWidthDp
        ?.takeIf { it != Dp.Unspecified }
        ?: AuraSheetMorphDefaults.GlassStrokeWidth

    Dialog(
        onDismissRequest = requestClose,
        properties = getFullScreenDialogProperties()
    ) {
        val insets = WindowInsets.safeDrawing.asPaddingValues()
        val topPadding = insets.calculateTopPadding()
        val bottomPadding = insets.calculateBottomPadding()
        val statusTopPx = WindowInsets.statusBars.getTop(density)
        val navBottomPx = WindowInsets.navigationBars.getBottom(density)
        val imeBottomPx = WindowInsets.ime.getBottom(density)

        val fallbackLeftPx = with(density) { AuraSheetMorphDefaults.FallbackHorizontalMargin.toPx() }
        val fallbackBottomPadPx = with(density) { AuraSheetMorphDefaults.FallbackBottomPadding.toPx() }
        val fallbackBarHeightPx = with(density) { AuraSheetMorphDefaults.FallbackBarHeight.toPx() }
        val fallbackRowGapPx = with(density) { AuraSheetMorphDefaults.FallbackRowGap.toPx() }
        val centerOriginWidthPx = with(density) { AuraSheetMorphDefaults.CenterOriginPillWidth.toPx() }
        val centerOriginHeightPx = with(density) { AuraSheetMorphDefaults.CenterOriginPillHeight.toPx() }
        val cardHorizontalInsetPx = with(density) { cardHorizontalInset.toPx() }
        val cardTargetCornerPx = with(density) { morphCornerRadius.toPx() }
        val contentSlideOffsetPx = with(density) { AuraSheetMorphDefaults.ContentRevealSlideOffset.toPx() }
        val glassStrokePx = with(density) { fallbackStrokeDp.toPx() }
        val safeTopPx = maxOf(statusTopPx.toFloat(), with(density) { topPadding.toPx() })
        val clampedMaxHeightFraction = maxHeightFraction.coerceIn(0.2f, 1f)

        fun resolveGeometry(hostW: Int, hostH: Int): AuraSheetMorphGeometry {
            val hostWf = hostW.toFloat().coerceAtLeast(1f)
            val hostHf = hostH.toFloat().coerceAtLeast(1f)

            val startLeft: Float
            val startWidth: Float
            val startHeight: Float
            val startBottomY: Float
            val isCenteredOrigin: Boolean

            val anchor = capturedAnchor?.takeIf {
                (it.rootWidthPx - hostWf).absoluteValue <= 4f
            }

            if (anchor != null) {
                isCenteredOrigin = false
                val origin = hostOriginInWindow
                startLeft = if (origin != null) {
                    (anchor.leftInWindow - origin.x).coerceIn(0f, (hostWf - 1f).coerceAtLeast(0f))
                } else {
                    anchor.leftFromRootPx.coerceIn(0f, (hostWf - 1f).coerceAtLeast(0f))
                }
                startWidth = anchor.widthPx.coerceIn(1f, hostWf)
                startHeight = anchor.heightPx.coerceIn(1f, hostHf)
                val anchorBottom = if (origin != null) {
                    (anchor.topInWindow + anchor.heightPx) - origin.y
                } else {
                    hostHf - anchor.bottomFromRootPx
                }
                startBottomY = anchorBottom.coerceIn(startHeight, hostHf)
            } else if (capturedAnchor != null) {
                isCenteredOrigin = false
                startHeight = fallbackBarHeightPx.coerceIn(1f, hostHf)
                startWidth = (hostWf - fallbackLeftPx * 2f - fallbackBarHeightPx - fallbackRowGapPx)
                    .coerceAtLeast(fallbackBarHeightPx)
                    .coerceAtMost(hostWf)
                startLeft = if (capturedAnchor.side == AuraBottomBarAnchorSide.Right) {
                    (hostWf - fallbackLeftPx - startWidth).coerceIn(0f, (hostWf - 1f).coerceAtLeast(0f))
                } else {
                    fallbackLeftPx.coerceIn(0f, (hostWf - 1f).coerceAtLeast(0f))
                }
                startBottomY = (hostHf - navBottomPx - fallbackBottomPadPx)
                    .coerceIn(startHeight, hostHf)
            } else {
                isCenteredOrigin = true
                startHeight = centerOriginHeightPx.coerceIn(1f, hostHf)
                startWidth = centerOriginWidthPx.coerceIn(1f, hostWf)
                startLeft = ((hostWf - startWidth) / 2f).coerceIn(0f, (hostWf - 1f).coerceAtLeast(0f))
                startBottomY = (hostHf - navBottomPx - fallbackBottomPadPx)
                    .coerceIn(startHeight, hostHf)
            }

            val startRight = (startLeft + startWidth).coerceAtMost(hostWf)
            val targetLeft = cardHorizontalInsetPx.coerceAtMost(hostWf / 2f)
            val targetRight = (hostWf - cardHorizontalInsetPx).coerceAtLeast(targetLeft + 1f)

            val anchorSide = anchor?.side ?: capturedAnchor?.side
            val phase1Left: Float
            val phase1Right: Float
            when {
                isCenteredOrigin -> {
                    phase1Left = fallbackLeftPx.coerceAtMost(hostWf / 2f)
                    phase1Right = (hostWf - fallbackLeftPx).coerceAtLeast(phase1Left + 1f)
                }
                anchorSide == AuraBottomBarAnchorSide.Right -> {
                    phase1Right = startRight
                    phase1Left = (hostWf - startRight).coerceIn(targetLeft, startLeft)
                }
                else -> {
                    phase1Left = startLeft
                    phase1Right = (hostWf - startLeft).coerceIn(startRight, targetRight)
                }
            }

            val targetBottomY = if (imeBottomPx > 0) {
                minOf(startBottomY, (hostHf - imeBottomPx - fallbackBottomPadPx).coerceAtLeast(startHeight))
            } else {
                startBottomY
            }
            val maxContentHeight = ((targetBottomY - safeTopPx) * clampedMaxHeightFraction)
                .roundToInt()
                .coerceAtLeast(startHeight.roundToInt())

            return AuraSheetMorphGeometry(
                startLeft = startLeft,
                startRight = startRight,
                phase1Left = phase1Left,
                phase1Right = phase1Right,
                startHeight = startHeight,
                startBottomY = startBottomY,
                targetLeft = targetLeft,
                targetRight = targetRight,
                targetBottomY = targetBottomY,
                maxContentHeight = maxContentHeight,
                isCenteredOrigin = isCenteredOrigin,
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen edge-to-edge backdrop scrim & outside-tap dismissal
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layout { measurable, constraints ->
                        val topPx = topPadding.roundToPx()
                        val bottomPx = bottomPadding.roundToPx()
                        val placeable = measurable.measure(
                            constraints.copy(
                                maxHeight = constraints.maxHeight + topPx + bottomPx
                            )
                        )
                        layout(placeable.width, placeable.height - topPx - bottomPx) {
                            placeable.placeRelative(0, -topPx)
                        }
                    }
                    .drawBehind {
                        if (!useLiveOverlayHost) {
                            val alpha = scrimColor.alpha * scrimProgress.value.coerceIn(0f, 1f)
                            if (alpha > 0.001f) {
                                drawRect(color = scrimColor.copy(alpha = alpha))
                            }
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        requestClose()
                    }
            )

            // Morphing sheet host positioned directly in the Dialog's window coordinate space
            Layout(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        hostOriginInWindow = coords.positionInWindow()
                    },
                content = {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                if (!isSettled) {
                                    val geom = layoutCache.geometry
                                    val startH = geom?.startHeight ?: fallbackBarHeightPx
                                    val wP = widthProgress.value.coerceIn(0f, 1f)
                                    val hP = heightProgress.value.coerceIn(0f, 1f)
                                    val cornerPx = lerp(startH * 0.5f, cardTargetCornerPx, hP)
                                    val centerOriginAlpha = if (geom?.isCenteredOrigin == true) {
                                        auraSmoothstep(0.0f, 0.35f, wP)
                                    } else {
                                        1f
                                    }
                                    clip = true
                                    shape = RoundedCornerShape(cornerPx)
                                    alpha = shellFadeOut.value.coerceIn(0f, 1f) * centerOriginAlpha
                                } else {
                                    clip = false
                                    alpha = 1f
                                }
                            }
                            .drawBehind {
                                if (!isSettled) {
                                    val geom = layoutCache.geometry
                                    val startH = geom?.startHeight ?: fallbackBarHeightPx
                                    val hP = heightProgress.value.coerceIn(0f, 1f)
                                    val cP = contentProgress.value.coerceIn(0f, 1f)
                                    val cornerPx = lerp(startH * 0.5f, cardTargetCornerPx, hP)

                                    if (useLiveOverlayHost) {
                                        // Stay 100% live glass/bar during horizontal phase (hP == 0);
                                        // smoothly solidify into sheetContainerColor as card rises upward.
                                        val solidifyAlpha = auraSmoothstep(0.0f, 0.78f, hP)
                                        val handoffFade = 1f - auraSmoothstep(0.70f, 1.0f, cP)
                                        val bgAlpha = solidifyAlpha * handoffFade
                                        if (bgAlpha > 0.001f) {
                                            drawRoundRect(
                                                color = sheetContainerColor.copy(alpha = bgAlpha),
                                                cornerRadius = CornerRadius(cornerPx, cornerPx)
                                            )
                                        }
                                    } else {
                                        val bgAlpha = 1f - auraSmoothstep(0.70f, 1.0f, cP)
                                        if (bgAlpha > 0.001f) {
                                            val fillColor = lerpColor(
                                                fallbackPillStartColor,
                                                sheetContainerColor,
                                                auraSmoothstep(0.0f, 0.78f, hP)
                                            )
                                            drawRoundRect(
                                                color = fillColor.copy(alpha = fillColor.alpha * bgAlpha),
                                                cornerRadius = CornerRadius(cornerPx, cornerPx)
                                            )
                                        }

                                        val borderAlpha = fallbackPillBorderColor.alpha *
                                            (1f - auraSmoothstep(0.0f, 0.6f, hP))
                                        if (borderAlpha > 0.001f && glassStrokePx > 0f) {
                                            val halfStroke = glassStrokePx / 2f
                                            val strokeCorner = (cornerPx - halfStroke).coerceAtLeast(0f)
                                            drawRoundRect(
                                                color = fallbackPillBorderColor.copy(alpha = borderAlpha),
                                                topLeft = Offset(halfStroke, halfStroke),
                                                size = Size(
                                                    (size.width - glassStrokePx).coerceAtLeast(0f),
                                                    (size.height - glassStrokePx).coerceAtLeast(0f)
                                                ),
                                                cornerRadius = CornerRadius(strokeCorner, strokeCorner),
                                                style = Stroke(width = glassStrokePx)
                                            )
                                        }
                                    }
                                }
                            }
                            .layout { measurable, incomingConstraints ->
                                // Measure content ONCE at full target size so text/lists never reflow
                                val placeable = measurable.measure(incomingConstraints)
                                layoutCache.contentHeight = placeable.height
                                val geom = layoutCache.geometry

                                if (isSettled || geom == null) {
                                    layout(placeable.width, placeable.height) {
                                        placeable.placeRelative(0, 0)
                                    }
                                } else {
                                    val wP = widthProgress.value.coerceIn(0f, 1f)
                                    val hP = heightProgress.value.coerceIn(0f, 1f)
                                    val cP = contentProgress.value.coerceIn(0f, 1f)

                                    val curLeft = geom.currentLeft(wP, hP)
                                    val curRight = geom.currentRight(wP, hP)
                                    val curW = (curRight - curLeft).roundToInt().coerceAtLeast(1)
                                    val targetH = placeable.height.toFloat().coerceAtLeast(geom.startHeight)
                                    val curH = lerp(geom.startHeight, targetH, hP).roundToInt().coerceAtLeast(1)

                                    val contentOffsetX = ((curW - placeable.width) / 2f).roundToInt()
                                    val slideY = lerp(contentSlideOffsetPx, 0f, cP).roundToInt()

                                    layout(curW, curH) {
                                        placeable.placeRelative(x = contentOffsetX, y = slideY)
                                    }
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    alpha = if (isSettled) 1f else contentProgress.value.coerceIn(0f, 1f)
                                }
                                .consumeWindowInsets(WindowInsets.safeDrawing)
                                .nestedScroll(nestedScrollConnection)
                                .pointerInput(enableDrag, isSettled) {
                                    if (!enableDrag || !isSettled) return@pointerInput
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        do {
                                            val event = awaitPointerEvent(PointerEventPass.Final)
                                        } while (event.changes.any { it.pressed })
                                        if (offsetY.value > 0f && settleJob?.isActive != true) {
                                            handleFlingOrDragStop(0f)
                                        }
                                    }
                                }
                                .then(
                                    if (enableDrag && isSettled) {
                                        Modifier.draggable(
                                            state = rememberDraggableState { delta ->
                                                if (delta > 0f && offsetY.value == 0f) {
                                                    keyboardController?.hide()
                                                    focusManager.clearFocus()
                                                }
                                                coroutineScope.launch {
                                                    val resistance = 0.85f
                                                    val newOffset = (offsetY.value + delta * resistance).coerceAtLeast(0f)
                                                    offsetY.snapTo(newOffset)
                                                }
                                            },
                                            orientation = Orientation.Vertical,
                                            onDragStopped = { velocity ->
                                                handleFlingOrDragStop(velocity)
                                            }
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { }
                        ) {
                            content(requestClose)
                        }
                    }
                }
            ) { measurables, constraints ->
                val hostW = constraints.maxWidth
                val hostH = constraints.maxHeight
                val geom = resolveGeometry(hostW, hostH)
                layoutCache.geometry = geom

                val childConstraints = Constraints(
                    minWidth = 0,
                    maxWidth = hostW,
                    minHeight = 0,
                    maxHeight = geom.maxContentHeight
                )
                val morphPlaceable = measurables.first().measure(childConstraints)

                layout(hostW, hostH) {
                    val dragY = offsetY.value
                    if (isSettled) {
                        val x = ((hostW - morphPlaceable.width) / 2f).roundToInt()
                        val y = (geom.targetBottomY - morphPlaceable.height + dragY).roundToInt()
                        morphPlaceable.placeRelative(x, y)
                    } else {
                        val wP = widthProgress.value.coerceIn(0f, 1f)
                        val hP = heightProgress.value.coerceIn(0f, 1f)
                        val x = geom.currentLeft(wP, hP).roundToInt()
                        val curBottomY = lerp(geom.startBottomY, geom.targetBottomY, hP)
                        val y = (curBottomY - morphPlaceable.height + dragY).roundToInt()
                        morphPlaceable.placeRelative(x, y)
                    }
                }
            }
        }
    }
}

/**
 * Ready-to-use confirmation dialog that opens at the bottom with full drag-to-dismiss sheet behavior
 * (matching EasyWalletKMP's pop dialogs).
 */
@Composable
fun AuraConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    cancelText: String = "Cancel",
    icon: ImageVector? = null,
    isDestructive: Boolean = true,
    isLoading: Boolean = false,
    loaderStyle: AuraButtonLoaderStyle = AuraButtonLoaderStyle.Dots,
    enableDrag: Boolean = true,
    alignment: Alignment = Alignment.BottomCenter,
    accentColor: Color = if (isDestructive) AuraTheme.colors.error else AuraTheme.colors.primary,
    confirmContentColor: Color = if (isDestructive) AuraTheme.colors.onError else AuraTheme.colors.onPrimary,
    containerColor: Color = AuraTheme.colors.surfaceVariant,
    shape: Shape = AuraTheme.shapes.xxl
) {
    AuraSheetDialog(
        onDismiss = onDismiss,
        alignment = alignment,
        enableDrag = enableDrag && !isLoading,
        sheetContainerColor = containerColor
    ) { close ->
        AuraConfirmDialogCard(
            title = title,
            message = message,
            confirmText = confirmText,
            onConfirm = {
                onConfirm()
                if (!isLoading) close()
            },
            onDismiss = close,
            modifier = modifier,
            cancelText = cancelText,
            icon = icon,
            isDestructive = isDestructive,
            isLoading = isLoading,
            loaderStyle = loaderStyle,
            accentColor = accentColor,
            confirmContentColor = confirmContentColor,
            containerColor = containerColor,
            shape = shape
        )
    }
}

/**
 * Confirmation dialog card ported 1-to-1 from EasyWalletKMP's DeleteSubscriptionConfirmPop
 * and adapted dynamically to AuraTheme (works for both destructive and standard confirmations).
 */
@Composable
fun AuraConfirmDialogCard(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    cancelText: String = "Cancel",
    icon: ImageVector? = null,
    isDestructive: Boolean = true,
    isLoading: Boolean = false,
    loaderStyle: AuraButtonLoaderStyle = AuraButtonLoaderStyle.Dots,
    accentColor: Color = if (isDestructive) AuraTheme.colors.error else AuraTheme.colors.primary,
    confirmContentColor: Color = if (isDestructive) AuraTheme.colors.onError else AuraTheme.colors.onPrimary,
    containerColor: Color = AuraTheme.colors.surfaceVariant,
    shape: Shape = AuraTheme.shapes.xxl
) {
    val colors = AuraTheme.colors

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = shape,
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(accentColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                fontSize = 14.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(4.dp))

            AuraButton(
                onClick = onConfirm,
                text = confirmText,
                isLoading = isLoading,
                loaderStyle = loaderStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                containerColor = accentColor,
                contentColor = confirmContentColor
            )

            AuraButton(
                onClick = onDismiss,
                text = cancelText,
                enabled = !isLoading,
                variant = AuraButtonVariant.Surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
}
