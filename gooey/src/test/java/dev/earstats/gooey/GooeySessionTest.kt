package dev.earstats.gooey

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.*
import org.junit.Test

class GooeySessionTest {
    private val request = GooeyPopupRequest(
        triggerId = "top", anchorBoundsInRoot = Rect(30f, 40f, 78f, 88f),
        items = listOf(GooeyMenuItem("test", "测试"))
    )

    @Test fun emptyMenusAndUnmeasuredButtonsDoNotHideTrigger() {
        val host = GooeyPopupHostState()
        host.show(request.copy(items = emptyList()))
        host.show(request.copy(anchorBoundsInRoot = Rect.Zero))
        assertNull(host.activeTriggerId)
    }

    @Test fun onlyTheOwningButtonCanDisposeTheMenu() {
        val host = GooeyPopupHostState()
        host.show(request)
        host.show(request.copy(triggerId = "other"))
        host.dismissIfTrigger("other")
        assertEquals("top", host.activeTriggerId)
        host.dismissIfTrigger("top")
        assertNull(host.activeTriggerId)
    }

    @Test fun lateAnimationCannotCloseNewMenuOrInvokeCancelledAction() {
        val host = GooeyPopupHostState()
        host.show(request)
        val old = requireNotNull(host.session)
        host.dismiss { fail("stale action") }
        host.dismissIfTrigger("top")
        host.show(request.copy(triggerId = "bottom"))
        host.finish(old)
        assertEquals("bottom", host.activeTriggerId)
    }
}
