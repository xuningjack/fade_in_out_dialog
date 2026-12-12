package com.example.android_dialog.ui.dialog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FadeDialogControllerTest {
    @Test
    fun enterThenExitReachesHiddenOnlyAfterExitFinishes() {
        val controller = FadeDialogController()

        assertTrue(controller.beginEnter())
        assertEquals(DialogPhase.Entering, controller.phase)
        assertTrue(controller.onEnterFinished())
        assertEquals(DialogPhase.Shown, controller.phase)

        assertTrue(controller.requestDismiss())
        assertEquals(DialogPhase.Exiting, controller.phase)
        assertFalse(controller.onEnterFinished())
        assertTrue(controller.onExitFinished())
        assertEquals(DialogPhase.Hidden, controller.phase)
    }

    @Test
    fun dismissDuringEnterSkipsShown() {
        val controller = FadeDialogController()
        controller.beginEnter()

        assertTrue(controller.requestDismiss())
        assertEquals(DialogPhase.Exiting, controller.phase)
        assertFalse(controller.onEnterFinished())
        assertTrue(controller.onExitFinished())
        assertEquals(DialogPhase.Hidden, controller.phase)
    }

    @Test
    fun duplicateShowAndDismissAreIgnored() {
        val controller = FadeDialogController()
        assertTrue(controller.beginEnter())
        assertFalse(controller.beginEnter())
        assertFalse(controller.restoreShown())

        controller.onEnterFinished()
        assertTrue(controller.requestDismiss())
        assertFalse(controller.requestDismiss())
        assertTrue(controller.onExitFinished())
        assertEquals(DialogPhase.Hidden, controller.phase)
        assertFalse(controller.onExitFinished())
    }

    @Test
    fun restoreShownSkipsEnter() {
        val controller = FadeDialogController()
        assertTrue(controller.restoreShown())
        assertEquals(DialogPhase.Shown, controller.phase)
        assertFalse(controller.onEnterFinished())
    }
}
