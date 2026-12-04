package com.doxart.aurakit.components.appbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.theme.AuraTheme

object AuraTopAppBarDefaults {
    val ActionCapsulePadding = 6.dp
    val ActionCapsuleSpacing = 8.dp
    val ActionButtonSize = 38.dp
    val ActionIconPadding = 6.dp
    val ProgressIndicatorSize = 26.dp
    val ProgressIndicatorStroke = 2.dp
    val ProgressIconSize = 13.dp

    @Composable
    fun scrimBrush(color: Color = AuraTheme.colors.background): Brush = Brush.verticalGradient(
        listOf(
            color,
            color.copy(alpha = 0.75f),
            color.copy(alpha = 0.50f),
            color.copy(alpha = 0.25f),
            Color.Transparent
        )
    )

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun transparentColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
        navigationIconContentColor = AuraTheme.colors.onBackground,
        titleContentColor = AuraTheme.colors.onBackground,
        actionIconContentColor = AuraTheme.colors.onBackground
    )
}

/**
 * Top app bar ported from EasyWalletKMP's TopAppBar, adapted to AuraTheme.
 * Renders an optional vertical fade scrim behind the bar and supports both start-aligned and
 * center-aligned layouts, plus a [backgroundModifier] hook for custom blur/haze layers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraTopAppBar(
    modifier: Modifier = Modifier,
    header: String = "",
    title: (@Composable () -> Unit)? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    centerAligned: Boolean = false,
    showScrim: Boolean = true,
    scrimColor: Color = AuraTheme.colors.background,
    colors: TopAppBarColors = AuraTopAppBarDefaults.transparentColors(),
    scrollBehavior: TopAppBarScrollBehavior? = null,
    backgroundModifier: Modifier = Modifier
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        if (backgroundModifier != Modifier) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .matchParentSize()
                    .then(backgroundModifier)
            )
        }
        if (showScrim) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .matchParentSize()
                    .background(AuraTopAppBarDefaults.scrimBrush(scrimColor))
            )
        }

        val resolvedTitle: @Composable () -> Unit = {
            if (title != null) title()
            else AuraAppBarTitle(title = header)
        }

        if (centerAligned) {
            CenterAlignedTopAppBar(
                scrollBehavior = scrollBehavior,
                modifier = modifier,
                colors = colors,
                title = resolvedTitle,
                navigationIcon = { navigationIcon?.invoke() },
                actions = { actions?.invoke(this) },
                contentPadding = PaddingValues(horizontal = 16.dp)
            )
        } else {
            TopAppBar(
                scrollBehavior = scrollBehavior,
                modifier = modifier,
                colors = colors,
                title = resolvedTitle,
                navigationIcon = { navigationIcon?.invoke() },
                actions = { actions?.invoke(this) },
                contentPadding = PaddingValues(
                    start = if (navigationIcon != null) 8.dp else 16.dp,
                    end = 16.dp
                )
            )
        }
    }
}

@Composable
fun AuraAppBarTitle(
    title: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = AuraTheme.typography.headlineMedium,
    color: Color = AuraTheme.colors.onBackground
) {
    Text(
        modifier = modifier,
        text = title,
        style = textStyle,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Floating pill-shaped action capsule used in the top app bar (ported from EasyWalletKMP's ViewController).
 * Smoothly animates its width as child actions appear or disappear.
 */
@Composable
fun AuraTopBarActionCapsule(
    modifier: Modifier = Modifier,
    containerColor: Color = AuraTheme.colors.surfaceElevated.copy(alpha = 0.85f),
    borderColor: Color = AuraTheme.colors.outline.copy(alpha = 0.5f),
    capsuleModifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val pillShape = RoundedCornerShape(percent = 50)
    Surface(
        modifier = modifier.then(capsuleModifier),
        shape = pillShape,
        color = containerColor,
        border = BorderStroke(AuraTheme.sizing.strokeThin, borderColor)
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .animateContentSize()
                .padding(AuraTopAppBarDefaults.ActionCapsulePadding),
            horizontalArrangement = Arrangement.spacedBy(AuraTopAppBarDefaults.ActionCapsuleSpacing),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Animated action icon button designed to live inside [AuraTopBarActionCapsule].
 */
@Composable
fun AuraTopBarActionButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    isActive: Boolean = false,
    enabled: Boolean = true,
    activeContainerColor: Color = AuraTheme.colors.primary,
    activeContentColor: Color = AuraTheme.colors.onPrimary,
    idleContentColor: Color = AuraTheme.colors.onSurface,
    size: Dp = AuraTopAppBarDefaults.ActionButtonSize
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(200)) +
            expandHorizontally(
                expandFrom = Alignment.End,
                animationSpec = tween(250)
            ),
        exit = fadeOut(animationSpec = tween(150)) +
            shrinkHorizontally(
                shrinkTowards = Alignment.End,
                animationSpec = tween(200)
            )
    ) {
        IconButton(
            modifier = modifier.size(size),
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = if (isActive) activeContainerColor else Color.Transparent,
                contentColor = if (isActive) activeContentColor else idleContentColor
            ),
            onClick = onClick
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AuraTopAppBarDefaults.ActionIconPadding),
                tint = if (isActive) activeContentColor else idleContentColor
            )
        }
    }
}

/**
 * Circular progress ring action button for [AuraTopBarActionCapsule] (ported from EasyWalletKMP's Getting Started button).
 */
@Composable
fun AuraTopBarProgressActionButton(
    progress: Float,
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    isActive: Boolean = false,
    isCompleted: Boolean = progress >= 1f,
    progressColor: Color = if (isCompleted) AuraTheme.colors.success else AuraTheme.colors.primary,
    trackColor: Color = AuraTheme.colors.onSurface.copy(alpha = 0.15f),
    size: Dp = AuraTopAppBarDefaults.ActionButtonSize
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(200)) +
            expandHorizontally(
                expandFrom = Alignment.End,
                animationSpec = tween(250)
            ),
        exit = fadeOut(animationSpec = tween(150)) +
            shrinkHorizontally(
                shrinkTowards = Alignment.End,
                animationSpec = tween(200)
            )
    ) {
        IconButton(
            modifier = modifier.size(size),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = if (isActive) progressColor.copy(alpha = 0.25f) else Color.Transparent,
                contentColor = progressColor
            ),
            onClick = onClick
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(AuraTopAppBarDefaults.ProgressIndicatorSize),
                    color = progressColor,
                    strokeWidth = AuraTopAppBarDefaults.ProgressIndicatorStroke,
                    trackColor = trackColor,
                    progress = { progress.coerceIn(0f, 1f) }
                )
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = progressColor,
                    modifier = Modifier.size(AuraTopAppBarDefaults.ProgressIconSize)
                )
            }
        }
    }
}
