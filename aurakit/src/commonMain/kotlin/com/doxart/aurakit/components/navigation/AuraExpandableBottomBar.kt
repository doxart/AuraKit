package com.doxart.aurakit.components.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.doxart.aurakit.components.modal.AuraBottomBarAnchorBounds
import com.doxart.aurakit.components.modal.AuraBottomBarAnchorSide
import com.doxart.aurakit.components.modal.AuraBottomBarSheetController
import com.doxart.aurakit.components.modal.LocalAuraBottomBarSheetController
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

@Immutable
data class AuraBottomBarItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

object AuraBottomBarDefaults {
    val PaddingHorizontal = 20.dp
    val PaddingVertical = 6.dp
    val ColumnSpacing = 6.dp
    val RowSpacing = 10.dp
    val HeightExpanded = 64.dp
    val HeightCollapsed = 48.dp
    val ItemPadding = 4.dp
    val IconSize = 26.dp
    val TextSpacing = 2.dp
    val SearchPaddingHorizontal = 16.dp
    val SearchIconSize = 22.dp
    val ActionCircleSize = 36.dp
    val ActionIconSize = 20.dp
    val SearchInputSpacer = 10.dp

    const val SpringDampingRatio = 0.82f
    const val MinWeight = 0.001f
    const val CollapsedWeight = 0.05f
    const val ExpandedWeight = 1f
    const val ScaleInitial = 0.92f
    const val IndicatorAlpha = 0.12f

    @Composable
    fun scrimBrush(color: Color = AuraTheme.colors.background): Brush = Brush.verticalGradient(
        listOf(
            Color.Transparent,
            color.copy(alpha = 0.25f),
            color.copy(alpha = 0.50f),
            color.copy(alpha = 0.75f),
            color
        )
    )
}

/**
 * State holder for [AuraExpandableBottomBar] with a built-in [nestedScrollConnection]
 * ported 1-to-1 from EasyWalletKMP's ViewController (collapses on scroll down, expands on scroll up).
 */
@Stable
class AuraBottomBarState(
    initialExpanded: Boolean = true,
    initialExtra: Boolean = false,
    private val hideThreshold: Float = 35f,
    private val showThreshold: Float = 25f
) {
    var isExpanded by mutableStateOf(initialExpanded)
    var isExtra by mutableStateOf(initialExtra)
    var isTyping by mutableStateOf(false)

    private var accumulatedScroll = 0f

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val delta = available.y
            if (delta < 0f) {
                if (accumulatedScroll > 0f) accumulatedScroll = 0f
                accumulatedScroll += delta
                if (accumulatedScroll < -hideThreshold) {
                    if (isExpanded && !isTyping) {
                        isExpanded = false
                    }
                    accumulatedScroll = 0f
                }
            } else if (delta > 0f) {
                if (accumulatedScroll < 0f) accumulatedScroll = 0f
                accumulatedScroll += delta
                if (accumulatedScroll > showThreshold && !isExpanded) {
                    isExpanded = true
                    accumulatedScroll = 0f
                }
            }
            return Offset.Zero
        }
    }

    fun expand() {
        isExpanded = true
    }

    fun collapse() {
        if (!isTyping) isExpanded = false
    }

    fun toggleExpand() {
        if (isExtra) {
            isExtra = false
            isExpanded = true
        } else {
            isExpanded = !isExpanded
        }
    }
}

@Composable
fun rememberAuraBottomBarState(
    initialExpanded: Boolean = true,
    initialExtra: Boolean = false,
    hideThreshold: Float = 35f,
    showThreshold: Float = 25f
): AuraBottomBarState = remember(hideThreshold, showThreshold) {
    AuraBottomBarState(
        initialExpanded = initialExpanded,
        initialExtra = initialExtra,
        hideThreshold = hideThreshold,
        showThreshold = showThreshold
    )
}

/**
 * Floating expandable bottom navigation & search/action bar ported 1-to-1 from EasyWalletKMP's
 * ExpandableBottomBar and adapted to AuraTheme.
 *
 * Features:
 * - Animated sliding pill selection indicator with spring physics
 * - Collapsible pill mode (`isExpanded = false`) that collapses to the active tab icon
 * - Expandable right-side search/action pill (`isExtra = true`) with integrated `BasicTextField`
 * - Optional collapsible [topContent] slot above the floating pill
 * - Optional [pillModifier] hook for custom blur/haze glass integration
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraExpandableBottomBar(
    items: List<AuraBottomBarItem>,
    selectedIndex: Int,
    onItemSelected: (Int, AuraBottomBarItem) -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = true,
    isExtra: Boolean = false,
    showActionPill: Boolean = true,
    showScrim: Boolean = true,
    applyNavigationBarsPadding: Boolean = true,
    searchPlaceholder: String = "Search...",
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    actionIcon: ImageVector = AuraIcons.Swap,
    actionContentDescription: String? = "Action",
    searchIcon: ImageVector = AuraIcons.Search,
    clearIcon: ImageVector = AuraIcons.Close,
    onTyping: (Boolean) -> Unit = {},
    onToggleExpand: () -> Unit = {},
    onActionClick: () -> Unit = {},
    topContent: (@Composable () -> Unit)? = null,
    showTopContent: Boolean = topContent != null,
    containerColor: Color = AuraTheme.colors.surfaceElevated.copy(alpha = 0.90f),
    borderColor: Color = AuraTheme.colors.outline.copy(alpha = 0.55f),
    selectedContentColor: Color = AuraTheme.colors.primary,
    unselectedContentColor: Color = AuraTheme.colors.onSurface,
    indicatorColor: Color = AuraTheme.colors.onSurface.copy(alpha = AuraBottomBarDefaults.IndicatorAlpha),
    actionCircleColor: Color = AuraTheme.colors.primary,
    actionCircleIconColor: Color = AuraTheme.colors.onPrimary,
    scrimColor: Color = AuraTheme.colors.background,
    pillModifier: Modifier = Modifier,
    sheetController: AuraBottomBarSheetController? = LocalAuraBottomBarSheetController.current,
) {
    if (items.isEmpty()) return

    val safeSelected = selectedIndex.coerceIn(0, items.lastIndex)
    val currentItem = items[safeSelected]

    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val density = LocalDensity.current

    val itemOffsets = remember { mutableStateMapOf<Int, Dp>() }
    val itemWidths = remember { mutableStateMapOf<Int, Dp>() }

    val springSpec = spring<Dp>(
        dampingRatio = AuraBottomBarDefaults.SpringDampingRatio,
        stiffness = Spring.StiffnessMediumLow
    )

    val currentHeight by animateDpAsState(
        targetValue = if (isExpanded) AuraBottomBarDefaults.HeightExpanded else AuraBottomBarDefaults.HeightCollapsed,
        animationSpec = springSpec,
        label = "AuraBottomBarHeight"
    )

    val isLeftExpanded = !isExtra && isExpanded

    val rawLeftWeight by animateFloatAsState(
        targetValue = if (isLeftExpanded) AuraBottomBarDefaults.ExpandedWeight else AuraBottomBarDefaults.CollapsedWeight,
        animationSpec = spring(
            dampingRatio = AuraBottomBarDefaults.SpringDampingRatio,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AuraBottomBarLeftWeight"
    )
    val rawRightWeight by animateFloatAsState(
        targetValue = if (isExtra) AuraBottomBarDefaults.ExpandedWeight else AuraBottomBarDefaults.CollapsedWeight,
        animationSpec = spring(
            dampingRatio = AuraBottomBarDefaults.SpringDampingRatio,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AuraBottomBarRightWeight"
    )

    val leftWeight = rawLeftWeight.coerceAtLeast(AuraBottomBarDefaults.MinWeight)
    val rightWeight = rawRightWeight.coerceAtLeast(AuraBottomBarDefaults.MinWeight)

    val pillShape = RoundedCornerShape(percent = 50)

    val targetOffset = itemOffsets[safeSelected] ?: 0.dp
    val targetWidth = itemWidths[safeSelected] ?: 0.dp

    val animatedIndicatorOffset by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = springSpec,
        label = "AuraBottomBarIndicatorOffset"
    )

    val animatedIndicatorWidth by animateDpAsState(
        targetValue = targetWidth,
        animationSpec = springSpec,
        label = "AuraBottomBarIndicatorWidth"
    )

    val colors = AuraTheme.colors
    val strokeWidth = AuraTheme.sizing.strokeThin

    DisposableEffect(sheetController) {
        sheetController?.updateBottomBarAttached(true)
        onDispose {
            sheetController?.updateBottomBarAttached(false)
        }
    }

    val hasActiveSheet = sheetController?.hasActiveSheet == true
    val isLeftPillClaimed = sheetController?.isLeftPillClaimed == true
    val isRightPillClaimed = sheetController?.isRightPillClaimed == true

    val desiredAnchorSide = if (isExtra && showActionPill) {
        AuraBottomBarAnchorSide.Right
    } else {
        AuraBottomBarAnchorSide.Left
    }
    val effectiveAnchorSide = if (hasActiveSheet) {
        sheetController.activeAnchorSide
    } else {
        desiredAnchorSide
    }

    var rootBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
    var leftPillBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
    var rightPillBoundsInWindow by remember { mutableStateOf<Rect?>(null) }

    LaunchedEffect(
        desiredAnchorSide,
        leftPillBoundsInWindow,
        rightPillBoundsInWindow,
        rootBoundsInWindow,
        containerColor,
        borderColor,
        strokeWidth
    ) {
        val root = rootBoundsInWindow ?: return@LaunchedEffect
        if (root.width <= 0f || root.height <= 0f) return@LaunchedEffect
        val pill = if (desiredAnchorSide == AuraBottomBarAnchorSide.Right) {
            rightPillBoundsInWindow
        } else {
            leftPillBoundsInWindow
        } ?: return@LaunchedEffect

        if (pill.width > 0f && pill.height > 0f) {
            sheetController?.updateAnchor(
                AuraBottomBarAnchorBounds(
                    leftInWindow = pill.left,
                    topInWindow = pill.top,
                    widthPx = pill.width,
                    heightPx = pill.height,
                    leftFromRootPx = pill.left - root.left,
                    bottomFromRootPx = root.bottom - pill.bottom,
                    rootWidthPx = root.width,
                    rootHeightPx = root.height,
                    rootLeftInWindow = root.left,
                    rootTopInWindow = root.top,
                    side = desiredAnchorSide,
                    containerColor = containerColor,
                    borderColor = borderColor,
                    borderWidthDp = strokeWidth,
                )
            )
        }
    }

    val auxUiAlpha by animateFloatAsState(
        targetValue = if (hasActiveSheet) 0f else 1f,
        animationSpec = tween(
            durationMillis = if (hasActiveSheet) 140 else 210,
            easing = FastOutSlowInEasing
        ),
        label = "AuraBottomBarAuxAlpha"
    )
    val auxUiScale by animateFloatAsState(
        targetValue = if (hasActiveSheet) 0.84f else 1f,
        animationSpec = tween(
            durationMillis = if (hasActiveSheet) 150 else 220,
            easing = FastOutSlowInEasing
        ),
        label = "AuraBottomBarAuxScale"
    )
    val anchorContentAlpha by animateFloatAsState(
        targetValue = if (hasActiveSheet) 0f else 1f,
        animationSpec = tween(
            durationMillis = if (hasActiveSheet) 90 else 190,
            easing = FastOutSlowInEasing
        ),
        label = "AuraBottomBarAnchorContentAlpha"
    )
    val topContentHideOffsetPx = with(density) { 12.dp.toPx() }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (showScrim) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .matchParentSize()
                    .background(AuraBottomBarDefaults.scrimBrush(scrimColor))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
                .padding(
                    horizontal = AuraBottomBarDefaults.PaddingHorizontal,
                    vertical = AuraBottomBarDefaults.PaddingVertical
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AuraBottomBarDefaults.ColumnSpacing)
            ) {
                if (topContent != null) {
                    AnimatedVisibility(
                        visible = isExpanded && !isExtra && showTopContent,
                        enter = fadeIn(animationSpec = tween(220)) +
                            expandVertically(
                                expandFrom = Alignment.Bottom,
                                animationSpec = tween(250, easing = FastOutSlowInEasing)
                            ),
                        exit = fadeOut(animationSpec = tween(160)) +
                            shrinkVertically(
                                shrinkTowards = Alignment.Bottom,
                                animationSpec = tween(220, easing = FastOutSlowInEasing)
                            )
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                alpha = auxUiAlpha
                                translationY = (1f - auxUiAlpha) * topContentHideOffsetPx
                            }
                        ) {
                            topContent()
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(1f),
                        horizontalArrangement = if (!isExpanded && !isExtra && showActionPill) {
                            Arrangement.SpaceBetween
                        } else {
                            Arrangement.spacedBy(AuraBottomBarDefaults.RowSpacing)
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Navigation Pill
                        Surface(
                            modifier = Modifier
                                .height(currentHeight)
                                .then(
                                    if (isLeftExpanded) {
                                        Modifier.weight(leftWeight)
                                    } else {
                                        Modifier.width(currentHeight)
                                    }
                                )
                                .onGloballyPositioned { coords ->
                                    leftPillBoundsInWindow = coords.boundsInWindow()
                                    rootBoundsInWindow = coords.findRootCoordinates().boundsInWindow()
                                }
                                .graphicsLayer {
                                    if (effectiveAnchorSide == AuraBottomBarAnchorSide.Left) {
                                        alpha = if (isLeftPillClaimed) 0f else 1f
                                        scaleX = 1f
                                        scaleY = 1f
                                    } else {
                                        alpha = auxUiAlpha
                                        scaleX = auxUiScale
                                        scaleY = auxUiScale
                                    }
                                }
                                .then(pillModifier),
                            shape = pillShape,
                            color = containerColor,
                            border = BorderStroke(strokeWidth, borderColor)
                        ) {
                            AnimatedContent(
                                modifier = Modifier.graphicsLayer {
                                    alpha = if (effectiveAnchorSide == AuraBottomBarAnchorSide.Left) {
                                        anchorContentAlpha
                                    } else {
                                        1f
                                    }
                                },
                                targetState = when {
                                    isExtra -> 0
                                    !isExpanded -> 1
                                    else -> 2
                                },
                                transitionSpec = {
                                    (fadeIn(tween(220)) + scaleIn(
                                        initialScale = AuraBottomBarDefaults.ScaleInitial,
                                        animationSpec = tween(220)
                                    )).togetherWith(
                                        fadeOut(tween(160)) + scaleOut(
                                            targetScale = AuraBottomBarDefaults.ScaleInitial,
                                            animationSpec = tween(160)
                                        )
                                    )
                                },
                                label = "AuraBottomBarLeftBlock"
                            ) { state ->
                                when (state) {
                                    0 -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) { onToggleExpand() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = currentItem.selectedIcon,
                                                contentDescription = currentItem.title,
                                                tint = unselectedContentColor,
                                                modifier = Modifier.size(AuraBottomBarDefaults.IconSize)
                                            )
                                        }
                                    }
                                    1 -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) { onToggleExpand() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = currentItem.selectedIcon,
                                                contentDescription = currentItem.title,
                                                tint = selectedContentColor,
                                                modifier = Modifier.size(AuraBottomBarDefaults.IconSize)
                                            )
                                        }
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(AuraBottomBarDefaults.ItemPadding),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (animatedIndicatorWidth > 0.dp) {
                                                Box(
                                                    modifier = Modifier
                                                        .offset(x = animatedIndicatorOffset)
                                                        .width(animatedIndicatorWidth)
                                                        .fillMaxHeight()
                                                        .background(
                                                            color = indicatorColor,
                                                            shape = pillShape
                                                        )
                                                )
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                items.forEachIndexed { index, item ->
                                                    val isSelected = safeSelected == index
                                                    val itemTint = if (isSelected) selectedContentColor else unselectedContentColor

                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight()
                                                            .onGloballyPositioned { coordinates ->
                                                                val pos = coordinates.positionInParent()
                                                                with(density) {
                                                                    itemOffsets[index] = pos.x.toDp()
                                                                    itemWidths[index] = coordinates.size.width.toDp()
                                                                }
                                                            }
                                                            .clickable(
                                                                interactionSource = remember { MutableInteractionSource() },
                                                                indication = null
                                                            ) {
                                                                onItemSelected(index, item)
                                                            },
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isSelected) item.selectedIcon else item.icon,
                                                            contentDescription = item.title,
                                                            tint = itemTint,
                                                            modifier = Modifier.size(AuraBottomBarDefaults.IconSize)
                                                        )
                                                        Spacer(modifier = Modifier.height(AuraBottomBarDefaults.TextSpacing))
                                                        Text(
                                                            text = item.title,
                                                            fontSize = 11.sp,
                                                            lineHeight = 11.sp,
                                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                            color = itemTint,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Right Action / Expandable Search Pill
                        if (showActionPill) {
                            Surface(
                                modifier = Modifier
                                    .height(currentHeight)
                                    .then(
                                        if (isExtra) Modifier.weight(rightWeight) else Modifier.width(currentHeight)
                                    )
                                    .onGloballyPositioned { coords ->
                                        rightPillBoundsInWindow = coords.boundsInWindow()
                                        rootBoundsInWindow = coords.findRootCoordinates().boundsInWindow()
                                    }
                                    .graphicsLayer {
                                        if (effectiveAnchorSide == AuraBottomBarAnchorSide.Right) {
                                            alpha = if (isRightPillClaimed) 0f else 1f
                                            scaleX = 1f
                                            scaleY = 1f
                                        } else {
                                            alpha = auxUiAlpha
                                            scaleX = auxUiScale
                                            scaleY = auxUiScale
                                        }
                                    }
                                    .then(pillModifier),
                                shape = pillShape,
                                color = containerColor,
                                border = BorderStroke(strokeWidth, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            alpha = if (effectiveAnchorSide == AuraBottomBarAnchorSide.Right) {
                                                anchorContentAlpha
                                            } else {
                                                1f
                                            }
                                        }
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            if (!isExtra) onActionClick()
                                        }
                                        .padding(horizontal = if (isExtra) AuraBottomBarDefaults.SearchPaddingHorizontal else 0.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = if (isExtra) Arrangement.Start else Arrangement.Center
                                ) {
                                    AnimatedContent(
                                        targetState = isExtra,
                                        transitionSpec = {
                                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                                        },
                                        label = "AuraBottomBarActionIcon"
                                    ) { extraActive ->
                                        if (extraActive) {
                                            Icon(
                                                imageVector = searchIcon,
                                                contentDescription = searchPlaceholder,
                                                tint = colors.textSecondary,
                                                modifier = Modifier.size(AuraBottomBarDefaults.SearchIconSize)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(AuraBottomBarDefaults.ActionCircleSize)
                                                    .background(actionCircleColor, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = actionIcon,
                                                    contentDescription = actionContentDescription,
                                                    tint = actionCircleIconColor,
                                                    modifier = Modifier.size(AuraBottomBarDefaults.ActionIconSize)
                                                )
                                            }
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = isExtra,
                                        enter = fadeIn(tween(200, delayMillis = 60)) +
                                            expandHorizontally(
                                                expandFrom = Alignment.Start,
                                                animationSpec = spring(
                                                    AuraBottomBarDefaults.SpringDampingRatio,
                                                    Spring.StiffnessMediumLow
                                                )
                                            ),
                                        exit = fadeOut(tween(120)) +
                                            shrinkHorizontally(
                                                shrinkTowards = Alignment.Start,
                                                animationSpec = spring(
                                                    AuraBottomBarDefaults.SpringDampingRatio,
                                                    Spring.StiffnessMediumLow
                                                )
                                            )
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Spacer(modifier = Modifier.width(AuraBottomBarDefaults.SearchInputSpacer))
                                            BasicTextField(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .onFocusChanged { onTyping(it.isFocused) },
                                                value = searchQuery,
                                                onValueChange = onSearchQueryChange,
                                                textStyle = TextStyle(
                                                    fontSize = 16.sp,
                                                    color = unselectedContentColor,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Text,
                                                    imeAction = ImeAction.Done
                                                ),
                                                keyboardActions = KeyboardActions(
                                                    onDone = {
                                                        focusManager.clearFocus()
                                                        keyboard?.hide()
                                                    }
                                                ),
                                                cursorBrush = SolidColor(selectedContentColor),
                                                decorationBox = { innerTextField ->
                                                    TextFieldDefaults.DecorationBox(
                                                        value = searchQuery,
                                                        innerTextField = innerTextField,
                                                        enabled = true,
                                                        singleLine = true,
                                                        visualTransformation = VisualTransformation.None,
                                                        interactionSource = interactionSource,
                                                        colors = TextFieldDefaults.colors(
                                                            focusedContainerColor = Color.Transparent,
                                                            unfocusedContainerColor = Color.Transparent,
                                                            focusedIndicatorColor = Color.Transparent,
                                                            unfocusedIndicatorColor = Color.Transparent,
                                                            cursorColor = selectedContentColor,
                                                            errorCursorColor = colors.error
                                                        ),
                                                        contentPadding = PaddingValues(0.dp),
                                                        placeholder = {
                                                            Text(
                                                                text = searchPlaceholder,
                                                                color = colors.textSecondary,
                                                                fontSize = 14.sp
                                                            )
                                                        },
                                                        trailingIcon = if (searchQuery.isNotEmpty()) {
                                                            {
                                                                Icon(
                                                                    imageVector = clearIcon,
                                                                    contentDescription = "Clear",
                                                                    tint = colors.textSecondary,
                                                                    modifier = Modifier
                                                                        .size(16.dp)
                                                                        .clickable(
                                                                            interactionSource = remember { MutableInteractionSource() },
                                                                            indication = null
                                                                        ) {
                                                                            onSearchQueryChange("")
                                                                        }
                                                                )
                                                            }
                                                        } else null
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
