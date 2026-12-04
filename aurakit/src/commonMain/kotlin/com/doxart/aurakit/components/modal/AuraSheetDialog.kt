package com.doxart.aurakit.components.modal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.doxart.aurakit.components.button.AuraButton
import com.doxart.aurakit.components.button.AuraButtonLoaderStyle
import com.doxart.aurakit.components.button.AuraButtonVariant
import com.doxart.aurakit.getFullScreenDialogProperties
import com.doxart.aurakit.theme.AuraTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Full-screen animated sheet/modal dialog container with nested-scroll & drag-to-dismiss physics,
 * ported 1-to-1 from EasyWalletKMP's MainPop and adapted to AuraTheme.
 */
@Composable
fun AuraSheetDialog(
    onDismiss: () -> Unit,
    alignment: Alignment = Alignment.BottomCenter,
    enableDrag: Boolean = true,
    maxHeightFraction: Float = 0.94f,
    scrimColor: Color = Color.Black.copy(alpha = 0.6f),
    onPullDown: (() -> Boolean)? = null,
    content: @Composable BoxScope.(close: () -> Unit) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val offsetY = remember { Animatable(0f) }
    var contentHeight by remember { mutableIntStateOf(0) }
    var settleJob by remember { mutableStateOf<Job?>(null) }

    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        isVisible = true
    }

    val requestClose: () -> Unit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        coroutineScope.launch {
            offsetY.snapTo(0f)
            isVisible = false
        }
    }

    val handleFlingOrDragStop: (velocity: Float) -> Unit = { velocity ->
        settleJob?.cancel()
        settleJob = coroutineScope.launch {
            val threshold = if (contentHeight > 0) contentHeight * 0.38f else 180f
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
                    offsetY.animateTo(
                        targetValue = if (contentHeight > 0) contentHeight.toFloat() else 800f,
                        initialVelocity = velocity,
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    )
                    onDismiss()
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

    val nestedScrollConnection = remember(enableDrag, contentHeight, onPullDown) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!enableDrag) return Offset.Zero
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
                if (!enableDrag) return Offset.Zero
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
                if (!enableDrag) return Velocity.Zero
                if (offsetY.value > 0f) {
                    handleFlingOrDragStop(available.y)
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!enableDrag) return Velocity.Zero
                if (offsetY.value > 0f) {
                    handleFlingOrDragStop(available.y)
                }
                return Velocity.Zero
            }
        }
    }

    Dialog(
        onDismissRequest = requestClose,
        properties = getFullScreenDialogProperties()
    ) {
        val insets = WindowInsets.safeDrawing.asPaddingValues()
        val topPadding = insets.calculateTopPadding()
        val bottomPadding = insets.calculateBottomPadding()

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
                .background(scrimColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    requestClose()
                },
            contentAlignment = alignment
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight(maxHeightFraction)
                    .imePadding(),
                contentAlignment = alignment
            ) {
                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(
                        initialOffsetY = { fullHeight -> fullHeight },
                        animationSpec = tween(350, easing = FastOutSlowInEasing)
                    ) + fadeIn(tween(250)),
                    exit = slideOutVertically(
                        targetOffsetY = { fullHeight -> fullHeight },
                        animationSpec = tween(280, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(200))
                ) {
                    DisposableEffect(Unit) {
                        onDispose {
                            if (!isVisible) {
                                onDismiss()
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .onSizeChanged { contentHeight = it.height }
                            .offset { IntOffset(0, offsetY.value.roundToInt()) }
                            .nestedScroll(nestedScrollConnection)
                            .pointerInput(enableDrag) {
                                if (!enableDrag) return@pointerInput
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
                                if (enableDrag) {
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
        enableDrag = enableDrag && !isLoading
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
