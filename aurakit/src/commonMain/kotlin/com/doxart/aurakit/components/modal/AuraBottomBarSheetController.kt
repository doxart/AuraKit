package com.doxart.aurakit.components.modal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.doxart.aurakit.theme.AuraTheme
import kotlin.math.roundToInt

/**
 * Indicates which pill of [com.doxart.aurakit.components.navigation.AuraExpandableBottomBar]
 * currently occupies the expanded wide region and serves as the morph origin for [AuraSheetDialog].
 */
enum class AuraBottomBarAnchorSide {
    Left,
    Right,
}

/**
 * Snapshot of the floating bottom bar's active wide pill geometry and visual styling in window pixels.
 * Used by [AuraSheetDialog] to originate its two-phase morphing transition (locked-edge horizontal
 * expansion to bottom bar span, followed by vertical expansion with smooth width breathing to the
 * sheet's target bounds).
 */
@Immutable
data class AuraBottomBarAnchorBounds(
    val leftInWindow: Float,
    val topInWindow: Float,
    val widthPx: Float,
    val heightPx: Float,
    val leftFromRootPx: Float,
    val bottomFromRootPx: Float,
    val rootWidthPx: Float,
    val rootHeightPx: Float,
    val rootLeftInWindow: Float = 0f,
    val rootTopInWindow: Float = 0f,
    val side: AuraBottomBarAnchorSide = AuraBottomBarAnchorSide.Left,
    val containerColor: Color = Color.Unspecified,
    val borderColor: Color = Color.Unspecified,
    val borderWidthDp: Dp = Dp.Unspecified,
)

/**
 * Coordinates the morphing handoff between [com.doxart.aurakit.components.navigation.AuraExpandableBottomBar],
 * optional [AuraBottomBarSheetOverlay] (for live blur / liquid glass integrations such as Haze),
 * and active [AuraSheetDialog] overlays.
 *
 * Automatically provided by [AuraTheme] via [LocalAuraBottomBarSheetController].
 */
@Stable
class AuraBottomBarSheetController {
    var anchorBounds by mutableStateOf<AuraBottomBarAnchorBounds?>(null)
        private set

    var isBottomBarAttached by mutableStateOf(false)
        private set

    var isOverlayHostAttached by mutableStateOf(false)
        private set

    private var nextSheetId = 1L
    private val activeSheetIds = mutableStateListOf<Long>()
    private val claimedPillIds = mutableStateListOf<Long>()

    /** Live morph rectangle in window coordinates for [AuraBottomBarSheetOverlay]. */
    var morphLeftInWindowPx by mutableFloatStateOf(0f)
        private set
    var morphTopInWindowPx by mutableFloatStateOf(0f)
        private set
    var morphWidthPx by mutableFloatStateOf(0f)
        private set
    var morphHeightPx by mutableFloatStateOf(0f)
        private set
    var morphGlassAlpha by mutableFloatStateOf(0f)
        private set
    var isGlassMorphActive by mutableStateOf(false)
        private set
    var scrimAlpha by mutableFloatStateOf(0f)
        private set
    var scrimColor by mutableStateOf(Color.Black.copy(alpha = 0.6f))
        private set

    /**
     * Returns the live bottom bar anchor only while an [com.doxart.aurakit.components.navigation.AuraExpandableBottomBar]
     * is actively mounted on screen. Screens without a bottom bar receive `null` and morph
     * symmetrically from bottom-center instead.
     */
    val activeAnchorForNewSheet: AuraBottomBarAnchorBounds?
        get() = if (isBottomBarAttached) anchorBounds else null

    /** True while at least one [AuraSheetDialog] is open or animating. */
    val hasActiveSheet: Boolean
        get() = activeSheetIds.isNotEmpty()

    /** Which bottom bar pill (left tabs or right search bar) owns the current anchor. */
    val activeAnchorSide: AuraBottomBarAnchorSide
        get() = anchorBounds?.side ?: AuraBottomBarAnchorSide.Left

    /** True once an active [AuraSheetDialog] has claimed the left pill surface. */
    val isLeftPillClaimed: Boolean
        get() = claimedPillIds.isNotEmpty() && activeAnchorSide == AuraBottomBarAnchorSide.Left

    /** True once an active [AuraSheetDialog] has claimed the right pill surface. */
    val isRightPillClaimed: Boolean
        get() = claimedPillIds.isNotEmpty() && activeAnchorSide == AuraBottomBarAnchorSide.Right

    /**
     * True when [id] is the bottom-most active sheet and an in-tree [AuraBottomBarSheetOverlay]
     * is mounted to render the live blur/glass morph layer and backdrop scrim beneath it.
     */
    fun isPrimaryOverlayMorph(id: Long): Boolean {
        return isOverlayHostAttached && isBottomBarAttached && activeSheetIds.firstOrNull() == id
    }

    fun updateBottomBarAttached(attached: Boolean) {
        isBottomBarAttached = attached
        if (!attached) {
            resetMorphVisuals()
        }
    }

    fun updateOverlayHostAttached(attached: Boolean) {
        isOverlayHostAttached = attached
        if (!attached) {
            resetMorphVisuals()
        }
    }

    /**
     * Updates the measured anchor bounds of the bottom bar's active wide pill.
     * Frozen while a sheet is active so the return target remains stable during dismissal.
     */
    fun updateAnchor(bounds: AuraBottomBarAnchorBounds) {
        if (activeSheetIds.isNotEmpty()) return
        if (bounds.widthPx <= 0f || bounds.heightPx <= 0f) return
        if (anchorBounds != bounds) {
            anchorBounds = bounds
        }
    }

    fun registerSheet(): Long {
        val id = nextSheetId++
        activeSheetIds.add(id)
        return id
    }

    fun claimAnchorPill(id: Long) {
        if (id in activeSheetIds && id !in claimedPillIds) {
            claimedPillIds.add(id)
        }
    }

    fun updateScrim(id: Long, alpha: Float, color: Color) {
        if (isPrimaryOverlayMorph(id)) {
            scrimColor = color
            scrimAlpha = alpha.coerceIn(0f, 1f)
        }
    }

    fun updateGlassMorph(
        id: Long,
        leftInWindowPx: Float,
        topInWindowPx: Float,
        widthPx: Float,
        heightPx: Float,
        glassAlpha: Float,
        active: Boolean,
    ) {
        if (!isPrimaryOverlayMorph(id)) return
        morphLeftInWindowPx = leftInWindowPx
        morphTopInWindowPx = topInWindowPx
        morphWidthPx = widthPx
        morphHeightPx = heightPx
        morphGlassAlpha = glassAlpha.coerceIn(0f, 1f)
        isGlassMorphActive = active
    }

    fun releaseSheet(id: Long) {
        val wasPrimary = activeSheetIds.firstOrNull() == id
        claimedPillIds.remove(id)
        activeSheetIds.remove(id)
        if (wasPrimary && activeSheetIds.isEmpty()) {
            resetMorphVisuals()
        }
    }

    private fun resetMorphVisuals() {
        isGlassMorphActive = false
        morphGlassAlpha = 0f
        scrimAlpha = 0f
    }
}

val LocalAuraBottomBarSheetController = staticCompositionLocalOf<AuraBottomBarSheetController?> { null }

@Composable
fun rememberAuraBottomBarSheetController(): AuraBottomBarSheetController = remember {
    AuraBottomBarSheetController()
}

/**
 * Optional screen-level overlay that renders the live expanding bottom-bar surface (including
 * custom blur/liquid glass [pillModifier] such as Haze `hazeGlass`) above the dimmed scrim so
 * [AuraSheetDialog] can morph seamlessly from live liquid glass into an opaque sheet surface.
 *
 * Place this inside your screen root `Box` right after [com.doxart.aurakit.components.navigation.AuraExpandableBottomBar].
 * If omitted, [AuraSheetDialog] still performs the exact same two-phase morphing animation using
 * the bottom bar's measured bounds and surface color.
 */
@Composable
fun AuraBottomBarSheetOverlay(
    modifier: Modifier = Modifier,
    controller: AuraBottomBarSheetController? = LocalAuraBottomBarSheetController.current,
    pillModifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = AuraTheme.sizing.strokeThin,
    shape: Shape = AuraTheme.shapes.xxl,
) {
    if (controller == null) return

    DisposableEffect(controller) {
        controller.updateOverlayHostAttached(true)
        onDispose {
            controller.updateOverlayHostAttached(false)
        }
    }

    val scrimAlpha = controller.scrimAlpha
    val isGlassActive = controller.isGlassMorphActive
    var overlayOriginInWindow by remember { mutableStateOf(Offset.Zero) }

    val anchor = controller.anchorBounds
    val resolvedContainerColor = containerColor
        ?: anchor?.containerColor?.takeIf { it != Color.Unspecified }
        ?: AuraTheme.colors.surfaceElevated.copy(alpha = 0.90f)
    val resolvedBorderColor = borderColor
        ?: anchor?.borderColor?.takeIf { it != Color.Unspecified }
        ?: AuraTheme.colors.outline.copy(alpha = 0.55f)
    val resolvedBorderWidth = anchor?.borderWidthDp?.takeIf { it != Dp.Unspecified } ?: borderWidth
    val borderStroke = if (resolvedBorderColor.alpha > 0f && resolvedBorderWidth > Dp(0f)) {
        BorderStroke(resolvedBorderWidth, resolvedBorderColor)
    } else {
        null
    }

    if (scrimAlpha > 0.001f || isGlassActive) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    overlayOriginInWindow = coords.positionInWindow()
                }
        ) {
            if (scrimAlpha > 0.001f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val baseColor = controller.scrimColor
                            val alpha = baseColor.alpha * controller.scrimAlpha.coerceIn(0f, 1f)
                            if (alpha > 0.001f) {
                                drawRect(color = baseColor.copy(alpha = alpha))
                            }
                        }
                )
            }

            if (isGlassActive) {
                Layout(
                    modifier = Modifier.fillMaxSize(),
                    content = {
                        Surface(
                            modifier = Modifier
                                .graphicsLayer {
                                    alpha = controller.morphGlassAlpha.coerceIn(0f, 1f)
                                }
                                .then(pillModifier),
                            shape = shape,
                            color = resolvedContainerColor,
                            border = borderStroke,
                        ) {}
                    }
                ) { measurables, constraints ->
                    val w = controller.morphWidthPx.roundToInt().coerceIn(0, constraints.maxWidth)
                    val h = controller.morphHeightPx.roundToInt().coerceIn(0, constraints.maxHeight)
                    val placeable = measurables.first().measure(Constraints.fixed(w, h))
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        if (w > 0 && h > 0) {
                            placeable.placeRelative(
                                x = (controller.morphLeftInWindowPx - overlayOriginInWindow.x).roundToInt(),
                                y = (controller.morphTopInWindowPx - overlayOriginInWindow.y).roundToInt()
                            )
                        }
                    }
                }
            }
        }
    }
}
