package com.doxart.aurakit.components.swipe

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.components.button.AuraGlassButton
import com.doxart.aurakit.theme.AuraTheme
import kotlinx.coroutines.launch

@Immutable
data class AuraSwipeAction(
    val id: String,
    val icon: ImageVector,
    val contentDescription: String? = null,
    val containerColor: Color,
    val contentColor: Color = Color.White,
    val onClick: () -> Unit
)

object AuraSwipeableDefaults {
    val ActionButtonSize = 44.dp
    val ActionSpacing = 8.dp
    val ActionEndPadding = 16.dp
    val ActionIconSize = 22.dp
    val ActionPadding = 10.dp
    val ActionCornerRadius = 24.dp

    val CardCornerRevealed = 24.dp
    val CardCornerDefault = 0.dp
    val DividerStartPadding = 76.dp

    const val FullSwipeItemFactor = 0.55f
    val FullSwipeExtraActionsWidth = 60.dp
    val FullSwipeFallbackThreshold = 80.dp
    const val ActionFadeFactor = 1.5f
    const val ActionTranslationX = -24f
    const val ActionScaleFactor = 0.2f
    const val RevealThreshold = -4f
    const val PrimaryActionThreshold = -16f
    const val DragBackgroundAlpha = 0.5f

    const val AnimationDurationFast = 150
    const val AnimationDurationNormal = 200
    const val AnimationDurationDismiss = 250
}

/**
 * Swipe-to-reveal list item ported 1-to-1 from EasyWalletKMP's ControllableSubscriptionItem
 * and adapted dynamically to AuraTheme.
 *
 * - Supports any number of [actions] ordered left-to-right; the rightmost action pops in first.
 * - When [enableFullSwipe] is true, dragging past the full-swipe threshold smoothly expands the
 *   rightmost action across the row while fading & scaling secondary actions, then triggers it on release.
 * - Coordinates cleanly with sibling items via [isOtherSwiped] and dialog cancellations via [isPendingFullSwipe].
 */
@Composable
fun AuraSwipeableItem(
    actions: List<AuraSwipeAction>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    enableFullSwipe: Boolean = true,
    isOtherSwiped: Boolean = false,
    isPendingFullSwipe: Boolean = false,
    showDivider: Boolean = false,
    dividerStartPadding: Dp = AuraSwipeableDefaults.DividerStartPadding,
    dividerColor: Color = AuraTheme.colors.outlineVariant,
    dragBackgroundColor: Color = AuraTheme.colors.background.copy(alpha = AuraSwipeableDefaults.DragBackgroundAlpha),
    actionButtonSize: Dp = AuraSwipeableDefaults.ActionButtonSize,
    actionSpacing: Dp = AuraSwipeableDefaults.ActionSpacing,
    actionEndPadding: Dp = AuraSwipeableDefaults.ActionEndPadding,
    onSwipeStarted: () -> Unit = {},
    onSwipeClosed: () -> Unit = {},
    content: @Composable (isRevealed: Boolean, closeSwipe: () -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val offsetX = remember { Animatable(0f) }

    val buttonSizePx = with(density) { actionButtonSize.toPx() }
    val spacingPx = with(density) { actionSpacing.toPx() }
    val endPaddingPx = with(density) { actionEndPadding.toPx() }

    val actionsWidthPx = remember(actions.size, buttonSizePx, spacingPx, endPaddingPx) {
        if (actions.isEmpty()) {
            0f
        } else {
            (buttonSizePx * actions.size) +
                (spacingPx * (actions.size - 1).coerceAtLeast(0)) +
                (endPaddingPx * 2)
        }
    }

    var isDragging by remember { mutableStateOf(false) }
    var itemWidthPx by remember { mutableFloatStateOf(0f) }
    var isFullSwipeTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(isOtherSwiped) {
        if (isOtherSwiped && (offsetX.value != 0f || isDragging)) {
            isDragging = false
            offsetX.animateTo(0f, tween(AuraSwipeableDefaults.AnimationDurationNormal))
        }
    }

    LaunchedEffect(isPendingFullSwipe) {
        if (!isPendingFullSwipe && isFullSwipeTriggered) {
            isFullSwipeTriggered = false
            offsetX.animateTo(0f, tween(AuraSwipeableDefaults.AnimationDurationDismiss))
            onSwipeClosed()
        }
    }

    val isRevealed by remember {
        derivedStateOf {
            isDragging || offsetX.value < AuraSwipeableDefaults.RevealThreshold
        }
    }

    val fullSwipeTriggerPx by remember(itemWidthPx, actionsWidthPx) {
        derivedStateOf {
            if (itemWidthPx > 0f) {
                (itemWidthPx * AuraSwipeableDefaults.FullSwipeItemFactor).coerceAtLeast(
                    actionsWidthPx + with(density) { AuraSwipeableDefaults.FullSwipeExtraActionsWidth.toPx() }
                )
            } else {
                actionsWidthPx + with(density) { AuraSwipeableDefaults.FullSwipeFallbackThreshold.toPx() }
            }
        }
    }

    val extraDragPx by remember(actionsWidthPx) {
        derivedStateOf {
            (-offsetX.value - actionsWidthPx).coerceAtLeast(0f)
        }
    }

    val isFullSwipeActive by remember(fullSwipeTriggerPx, enableFullSwipe) {
        derivedStateOf {
            enableFullSwipe && actions.isNotEmpty() && -offsetX.value >= fullSwipeTriggerPx
        }
    }

    val maxPrimaryWidthPx = if (itemWidthPx > 0f) {
        (itemWidthPx - endPaddingPx * 2).coerceAtLeast(buttonSizePx)
    } else {
        buttonSizePx * 6
    }

    val dynamicPrimaryWidth = with(density) {
        val targetPx = if (!enableFullSwipe) {
            buttonSizePx
        } else if (isFullSwipeTriggered) {
            maxPrimaryWidthPx
        } else {
            (buttonSizePx + extraDragPx).coerceIn(buttonSizePx, maxPrimaryWidthPx)
        }
        targetPx.toDp()
    }

    val fadeProgress by remember(extraDragPx, buttonSizePx, enableFullSwipe) {
        derivedStateOf {
            if (!enableFullSwipe) 0f
            else (extraDragPx / (buttonSizePx * AuraSwipeableDefaults.ActionFadeFactor)).coerceIn(0f, 1f)
        }
    }

    val secondaryActionsAlpha by remember(fadeProgress) {
        derivedStateOf { (1f - fadeProgress).coerceIn(0f, 1f) }
    }

    val secondaryActionsTranslationX by remember(fadeProgress) {
        derivedStateOf { fadeProgress * AuraSwipeableDefaults.ActionTranslationX }
    }

    val secondaryActionsScale by remember(fadeProgress) {
        derivedStateOf { 1f - (AuraSwipeableDefaults.ActionScaleFactor * fadeProgress) }
    }

    val maxDragPx = when {
        !enableFullSwipe -> actionsWidthPx
        itemWidthPx > 0f -> itemWidthPx
        else -> actionsWidthPx * 3f
    }

    val closeSwipe: () -> Unit = {
        scope.launch {
            offsetX.animateTo(0f, tween(AuraSwipeableDefaults.AnimationDurationNormal))
            onSwipeClosed()
        }
    }

    val primaryAction = actions.lastOrNull()
    val secondaryActions = if (actions.size > 1) actions.dropLast(1) else emptyList()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { if (it.width > 0) itemWidthPx = it.width.toFloat() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .pointerInput(enabled, actionsWidthPx, maxDragPx, enableFullSwipe, primaryAction) {
                    if (!enabled || actionsWidthPx <= 0f) return@pointerInput

                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            onSwipeStarted()
                        },
                        onDragEnd = {
                            isDragging = false
                            scope.launch {
                                if (isFullSwipeActive && primaryAction != null) {
                                    isFullSwipeTriggered = true
                                    offsetX.animateTo(-itemWidthPx, tween(AuraSwipeableDefaults.AnimationDurationNormal))
                                    primaryAction.onClick()
                                } else {
                                    val target = if (offsetX.value < -actionsWidthPx / 2f) {
                                        -actionsWidthPx
                                    } else {
                                        0f
                                    }
                                    if (target == 0f) {
                                        onSwipeClosed()
                                    }
                                    offsetX.animateTo(target, tween(AuraSwipeableDefaults.AnimationDurationNormal))
                                }
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            scope.launch {
                                if (!isFullSwipeTriggered) {
                                    offsetX.animateTo(0f, tween(AuraSwipeableDefaults.AnimationDurationNormal))
                                    onSwipeClosed()
                                }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val targetOffset = (offsetX.value + dragAmount).coerceIn(-maxDragPx, 0f)
                            scope.launch {
                                offsetX.snapTo(targetOffset)
                            }
                        }
                    )
                }
        ) {
            if (actions.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(dragBackgroundColor)
                        .padding(end = actionEndPadding),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (secondaryActions.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = actionButtonSize + actionSpacing)
                                .graphicsLayer {
                                    translationX = secondaryActionsTranslationX
                                    alpha = secondaryActionsAlpha
                                    scaleX = secondaryActionsScale
                                    scaleY = secondaryActionsScale
                                },
                            horizontalArrangement = Arrangement.spacedBy(actionSpacing),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            secondaryActions.forEachIndexed { index, action ->
                                // Distance index from rightmost primary action (1 = immediately left of primary, 2 = two left, etc.)
                                val slotsFromRight = secondaryActions.size - index
                                val isActionRevealed by remember(buttonSizePx, spacingPx, endPaddingPx, slotsFromRight) {
                                    derivedStateOf {
                                        offsetX.value < -((buttonSizePx + spacingPx) * slotsFromRight + endPaddingPx * 0.5f)
                                    }
                                }
                                val animatedScale by animateFloatAsState(
                                    targetValue = if (isActionRevealed) 1f else 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "AuraSwipeActionScale_${action.id}"
                                )

                                AuraSwipeActionButton(
                                    modifier = Modifier.scale(animatedScale),
                                    action = action,
                                    size = actionButtonSize,
                                    onClick = {
                                        closeSwipe()
                                        action.onClick()
                                    }
                                )
                            }
                        }
                    }

                    if (primaryAction != null) {
                        val isPrimaryRevealed by remember {
                            derivedStateOf {
                                offsetX.value < AuraSwipeableDefaults.PrimaryActionThreshold
                            }
                        }
                        val animatedPrimaryScale by animateFloatAsState(
                            targetValue = if (isPrimaryRevealed) 1f else 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "AuraSwipePrimaryScale"
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .width(dynamicPrimaryWidth)
                                .height(actionButtonSize),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            AuraSwipeActionButton(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(animatedPrimaryScale),
                                action = primaryAction,
                                size = actionButtonSize,
                                width = dynamicPrimaryWidth,
                                onClick = {
                                    if (enableFullSwipe) {
                                        if (!isFullSwipeTriggered) {
                                            isFullSwipeTriggered = true
                                            scope.launch {
                                                offsetX.animateTo(-itemWidthPx, tween(AuraSwipeableDefaults.AnimationDurationNormal))
                                                primaryAction.onClick()
                                            }
                                        }
                                    } else {
                                        closeSwipe()
                                        primaryAction.onClick()
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = offsetX.value
                    }
            ) {
                content(isRevealed, closeSwipe)
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dividerStartPadding),
                color = if (!isRevealed) dividerColor else Color.Transparent
            )
        }
    }
}

@Composable
private fun AuraSwipeActionButton(
    action: AuraSwipeAction,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp? = null
) {
    val buttonModifier = modifier.then(
        if (width != null) Modifier.width(width).height(size) else Modifier.size(size)
    )

    AuraGlassButton(
        modifier = buttonModifier,
        onClick = onClick,
        backgroundColor = action.containerColor,
        contentColor = action.contentColor,
        shape = RoundedCornerShape(AuraSwipeableDefaults.ActionCornerRadius)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(AuraSwipeableDefaults.ActionPadding),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(AuraSwipeableDefaults.ActionIconSize),
                imageVector = action.icon,
                contentDescription = action.contentDescription,
                tint = action.contentColor
            )
        }
    }
}

/**
 * Convenience foreground card surface for [AuraSwipeableItem] that replicates EasyWalletKMP's
 * animated corner-radius (`0.dp` -> `24.dp`) and surface elevation tint on swipe reveal.
 */
@Composable
fun AuraSwipeableCard(
    isRevealed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    defaultColor: Color = AuraTheme.colors.surface,
    revealedColor: Color = AuraTheme.colors.surfaceElevated,
    defaultCorner: Dp = AuraSwipeableDefaults.CardCornerDefault,
    revealedCorner: Dp = AuraSwipeableDefaults.CardCornerRevealed,
    content: @Composable () -> Unit
) {
    val animatedColor by animateColorAsState(
        targetValue = if (isRevealed) revealedColor else defaultColor,
        animationSpec = tween(AuraSwipeableDefaults.AnimationDurationFast),
        label = "AuraSwipeCardColor"
    )
    val animatedCorner by animateDpAsState(
        targetValue = if (isRevealed) revealedCorner else defaultCorner,
        animationSpec = tween(AuraSwipeableDefaults.AnimationDurationFast),
        label = "AuraSwipeCardCorner"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = animatedColor,
        shape = RoundedCornerShape(animatedCorner),
        onClick = onClick,
        content = content
    )
}
