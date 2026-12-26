package com.doxart.aurakit.components.modal

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuraBottomBarSheetControllerTest {

    private fun sampleAnchor(
        widthPx: Float = 260f,
        heightPx: Float = 64f,
        side: AuraBottomBarAnchorSide = AuraBottomBarAnchorSide.Left,
    ) = AuraBottomBarAnchorBounds(
        leftInWindow = if (side == AuraBottomBarAnchorSide.Left) 20f else 120f,
        topInWindow = 760f,
        widthPx = widthPx,
        heightPx = heightPx,
        leftFromRootPx = if (side == AuraBottomBarAnchorSide.Left) 20f else 120f,
        bottomFromRootPx = 34f,
        rootWidthPx = 400f,
        rootHeightPx = 858f,
        side = side,
    )

    @Test
    fun anchorUpdatesFreezeWhileSheetIsActive() {
        val controller = AuraBottomBarSheetController()
        controller.updateBottomBarAttached(true)

        val leftAnchor = sampleAnchor(side = AuraBottomBarAnchorSide.Left)
        controller.updateAnchor(leftAnchor)
        assertEquals(leftAnchor, controller.activeAnchorForNewSheet)

        val id = controller.registerSheet()
        controller.updateAnchor(sampleAnchor(side = AuraBottomBarAnchorSide.Right))
        assertEquals(leftAnchor, controller.anchorBounds)
        assertEquals(AuraBottomBarAnchorSide.Left, controller.activeAnchorSide)

        controller.releaseSheet(id)
        val rightAnchor = sampleAnchor(side = AuraBottomBarAnchorSide.Right)
        controller.updateAnchor(rightAnchor)
        assertEquals(rightAnchor, controller.anchorBounds)
        assertEquals(AuraBottomBarAnchorSide.Right, controller.activeAnchorSide)
    }

    @Test
    fun activeAnchorIsNullWhenBottomBarIsNotAttached() {
        val controller = AuraBottomBarSheetController()
        val anchor = sampleAnchor(side = AuraBottomBarAnchorSide.Left)
        controller.updateAnchor(anchor)
        assertNull(controller.activeAnchorForNewSheet)

        controller.updateBottomBarAttached(true)
        assertEquals(anchor, controller.activeAnchorForNewSheet)

        controller.updateBottomBarAttached(false)
        assertNull(controller.activeAnchorForNewSheet)
    }

    @Test
    fun nestedSheetsPreserveClaimAndPrimaryOverlayOwnership() {
        val controller = AuraBottomBarSheetController()
        controller.updateBottomBarAttached(true)
        controller.updateOverlayHostAttached(true)
        controller.updateAnchor(sampleAnchor(side = AuraBottomBarAnchorSide.Right))

        val first = controller.registerSheet()
        assertTrue(controller.isPrimaryOverlayMorph(first))
        controller.claimAnchorPill(first)
        controller.updateScrim(first, 0.7f, Color.Black)
        controller.updateGlassMorph(first, 94f, 760f, 286f, 64f, 1f, active = true)

        assertTrue(controller.isRightPillClaimed)
        assertFalse(controller.isLeftPillClaimed)
        assertTrue(controller.isGlassMorphActive)
        assertEquals(0.7f, controller.scrimAlpha)

        val second = controller.registerSheet()
        assertFalse(controller.isPrimaryOverlayMorph(second))
        controller.claimAnchorPill(second)
        controller.updateScrim(second, 0.1f, Color.Black)
        assertEquals(0.7f, controller.scrimAlpha)

        controller.releaseSheet(second)
        assertTrue(controller.hasActiveSheet)
        assertTrue(controller.isRightPillClaimed)
        assertTrue(controller.isGlassMorphActive)

        controller.releaseSheet(first)
        assertFalse(controller.hasActiveSheet)
        assertFalse(controller.isRightPillClaimed)
        assertFalse(controller.isGlassMorphActive)
        assertEquals(0f, controller.scrimAlpha)
        assertEquals(0f, controller.morphGlassAlpha)
    }
}
