package com.doxart.aurakit.components.popup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.doxart.aurakit.theme.AuraTheme

enum class AuraPopupPlacement {
    Auto,
    Top,
    Bottom
}

enum class AuraPopupHorizontalAlignment {
    Start,
    Center,
    End
}

class AuraAnchoredPopupPositionProvider(
    private val placement: AuraPopupPlacement = AuraPopupPlacement.Auto,
    private val horizontalAlignment: AuraPopupHorizontalAlignment = AuraPopupHorizontalAlignment.Start,
    private val marginPx: Int = 16
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val rawX = when (horizontalAlignment) {
            AuraPopupHorizontalAlignment.Start -> anchorBounds.left
            AuraPopupHorizontalAlignment.Center -> anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
            AuraPopupHorizontalAlignment.End -> anchorBounds.right - popupContentSize.width
        }

        val x = rawX.coerceIn(
            minimumValue = 12,
            maximumValue = (windowSize.width - popupContentSize.width - 12).coerceAtLeast(12)
        )

        val placeAbove = when (placement) {
            AuraPopupPlacement.Top -> true
            AuraPopupPlacement.Bottom -> false
            AuraPopupPlacement.Auto -> {
                val spaceBelow = windowSize.height - anchorBounds.bottom
                val spaceAbove = anchorBounds.top
                spaceBelow < popupContentSize.height + marginPx && spaceAbove >= popupContentSize.height + marginPx
            }
        }

        val y = if (placeAbove) {
            (anchorBounds.top - popupContentSize.height - marginPx).coerceAtLeast(12)
        } else {
            (anchorBounds.bottom + marginPx).coerceAtMost(windowSize.height - popupContentSize.height - 12)
        }

        return IntOffset(x, y)
    }
}

val LocalAuraPopupContainerColor = compositionLocalOf { Color.Unspecified }

fun isAuraColorLight(color: Color): Boolean {
    val luma = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
    return luma > 0.5f
}

/**
 * Anchored popup menu container ported 1-to-1 from EasyWalletKMP's AppPopupMenu.
 */
@Composable
fun AuraPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placement: AuraPopupPlacement = AuraPopupPlacement.Auto,
    horizontalAlignment: AuraPopupHorizontalAlignment = AuraPopupHorizontalAlignment.Start,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = AuraTheme.colors.surfaceVariant,
    borderColor: Color = AuraTheme.colors.outline.copy(alpha = 0.6f),
    elevation: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    if (expanded) {
        val positionProvider = remember(placement, horizontalAlignment) {
            AuraAnchoredPopupPositionProvider(
                placement = placement,
                horizontalAlignment = horizontalAlignment
            )
        }

        Popup(
            popupPositionProvider = positionProvider,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(
                focusable = false,
                dismissOnClickOutside = true,
                dismissOnBackPress = true
            )
        ) {
            CompositionLocalProvider(LocalAuraPopupContainerColor provides containerColor) {
                Surface(
                    modifier = modifier
                        .shadow(elevation, shape = shape)
                        .then(
                            if (borderColor != Color.Transparent) {
                                Modifier.border(BorderStroke(AuraTheme.sizing.strokeThin, borderColor), shape)
                            } else Modifier
                        ),
                    shape = shape,
                    color = containerColor
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        content = content
                    )
                }
            }
        }
    }
}

/**
 * Anchor wrapper that couples an anchor composable with an anchored [AuraPopupMenu],
 * matching EasyWalletKMP's AppPopupBox (tapping the anchor while open dismisses the popup).
 */
@Composable
fun AuraPopupBox(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placement: AuraPopupPlacement = AuraPopupPlacement.Auto,
    horizontalAlignment: AuraPopupHorizontalAlignment = AuraPopupHorizontalAlignment.Start,
    popupWidth: Dp? = null,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = AuraTheme.colors.surfaceVariant,
    borderColor: Color = AuraTheme.colors.outline.copy(alpha = 0.6f),
    elevation: Dp = 16.dp,
    popupContent: @Composable ColumnScope.() -> Unit,
    anchorContent: @Composable () -> Unit
) {
    var anchorWidthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    Box(
        modifier = modifier.onSizeChanged { anchorWidthPx = it.width }
    ) {
        anchorContent()

        if (expanded) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onDismissRequest()
                    }
            )

            val anchorWidthDp = with(density) { anchorWidthPx.toDp() }
            val resolvedWidth = popupWidth ?: if (anchorWidthDp > 0.dp) anchorWidthDp else null
            val positionProvider = remember(placement, horizontalAlignment) {
                AuraAnchoredPopupPositionProvider(
                    placement = placement,
                    horizontalAlignment = horizontalAlignment
                )
            }

            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = onDismissRequest,
                properties = PopupProperties(
                    focusable = false,
                    dismissOnClickOutside = true,
                    dismissOnBackPress = true
                )
            ) {
                CompositionLocalProvider(LocalAuraPopupContainerColor provides containerColor) {
                    Surface(
                        modifier = Modifier
                            .then(if (resolvedWidth != null) Modifier.width(resolvedWidth) else Modifier.fillMaxWidth())
                            .shadow(elevation, shape = shape)
                            .then(
                                if (borderColor != Color.Transparent) {
                                    Modifier.border(BorderStroke(AuraTheme.sizing.strokeThin, borderColor), shape)
                                } else Modifier
                            ),
                        shape = shape,
                        color = containerColor
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            content = popupContent
                        )
                    }
                }
            }
        }
    }
}

/**
 * Single row item inside [AuraPopupMenu] / [AuraPopupBox].
 */
@Composable
fun AuraPopupMenuItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    isSelected: Boolean = false,
    textColor: Color = Color.Unspecified
) {
    val colors = AuraTheme.colors
    val containerColor = LocalAuraPopupContainerColor.current
    val resolvedBg = if (containerColor != Color.Unspecified) containerColor else colors.surfaceVariant
    val isLight = isAuraColorLight(resolvedBg)

    val itemTextColor = when {
        textColor != Color.Unspecified -> textColor
        isSelected -> colors.primary
        isLight -> AuraTheme.brand.TextDark
        else -> colors.onSurface
    }
    val itemSelectedBg = if (isSelected) {
        colors.primary.copy(alpha = if (isLight) 0.12f else 0.16f)
    } else {
        Color.Transparent
    }
    val itemIconTint = iconTint ?: itemTextColor

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AuraTheme.shapes.md)
            .background(itemSelectedBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = itemIconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(14.dp))
        }
        Text(
            text = title,
            color = itemTextColor,
            fontSize = 15.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

/**
 * Scrollable select menu popup for choosing from a dynamic list of items,
 * ported 1-to-1 from EasyWalletKMP's AppSelectMenuPopup.
 */
@Composable
fun <T> AuraSelectMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<T>,
    selectedItem: T?,
    onSelectItem: (T) -> Unit,
    title: (T) -> String,
    modifier: Modifier = Modifier,
    icon: ((T) -> ImageVector)? = null,
    iconTint: ((T) -> Color)? = null,
    placement: AuraPopupPlacement = AuraPopupPlacement.Auto,
    horizontalAlignment: AuraPopupHorizontalAlignment = AuraPopupHorizontalAlignment.Start,
    maxHeight: Dp = 230.dp,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = AuraTheme.colors.surfaceVariant,
    borderColor: Color = AuraTheme.colors.outline.copy(alpha = 0.6f)
) {
    AuraPopupMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.heightIn(max = maxHeight),
        placement = placement,
        horizontalAlignment = horizontalAlignment,
        shape = shape,
        containerColor = containerColor,
        borderColor = borderColor
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(items) { item ->
                val isSelected = selectedItem != null && item == selectedItem
                AuraPopupMenuItem(
                    title = title(item),
                    icon = icon?.invoke(item),
                    iconTint = iconTint?.invoke(item),
                    isSelected = isSelected,
                    onClick = {
                        onSelectItem(item)
                        onDismissRequest()
                    }
                )
            }
        }
    }
}
