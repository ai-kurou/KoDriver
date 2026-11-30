package kurou.kodriver.core.windowshotkeydata

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.HotkeyRegistrationState
import java.awt.Component
import java.awt.KeyEventDispatcher
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.beans.PropertyChangeEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AwtFakeGlobalHotkeySourceTest {
    private val dispatchers = mutableListOf<KeyEventDispatcher>()
    private val focusLostCallbacks = mutableListOf<() -> Unit>()
    private val source =
        AwtFakeGlobalHotkeySource { dispatcher, onFocusLost ->
            dispatchers += dispatcher
            focusLostCallbacks += onFocusLost
            { dispatchers -= dispatcher }
        }
    private val ctrlAlt = InputEvent.CTRL_DOWN_MASK or InputEvent.ALT_DOWN_MASK
    private val hotkey = GlobalHotkey(modifiers = 0x1 or 0x2, virtualKeyCode = KeyEvent.VK_A)
    private val registered = GlobalHotkeyEvent.Registration(HotkeyRegistrationState.Registered)

    @Test
    fun `購読すると登録済みを通知し終了すると受け口を解除する`() =
        runTest {
            val events = mutableListOf<GlobalHotkeyEvent>()
            val job = launch(UnconfinedTestDispatcher(testScheduler)) { source.observe(hotkey).toList(events) }

            assertEquals(listOf<GlobalHotkeyEvent>(registered), events)
            assertEquals(1, dispatchers.size)
            job.cancelAndJoin()
            assertEquals(0, dispatchers.size)
        }

    @Test
    fun `一致する押下を通知して消費し長押しでは1回だけ通知する`() =
        runTest {
            val events = collectEvents(hotkey)

            assertTrue(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, ctrlAlt))
            assertTrue(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, ctrlAlt))
            assertFalse(dispatch(KeyEvent.KEY_RELEASED, KeyEvent.VK_A, ctrlAlt))
            assertTrue(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, ctrlAlt))

            assertEquals(listOf(registered, GlobalHotkeyEvent.Pressed, GlobalHotkeyEvent.Pressed), events)
        }

    @Test
    fun `キーを離すイベントが届かずにフォーカスを失っても次の押下を通知する`() =
        runTest {
            val events = collectEvents(hotkey)
            assertTrue(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, ctrlAlt))

            focusLostCallbacks.single()()
            assertTrue(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, ctrlAlt))

            assertEquals(listOf(registered, GlobalHotkeyEvent.Pressed, GlobalHotkeyEvent.Pressed), events)
        }

    @Test
    fun `フォーカスを持つウィンドウがなくなったときだけフォーカス喪失を通知する`() {
        var lostCount = 0
        val listener = focusLostListener { lostCount++ }

        listener.propertyChange(PropertyChangeEvent(this, "focusedWindow", null, Any()))
        assertEquals(0, lostCount)
        listener.propertyChange(PropertyChangeEvent(this, "focusedWindow", Any(), null))
        assertEquals(1, lostCount)
    }

    @Test
    fun `キーか修飾キーが違う入力は通知も消費もしない`() =
        runTest {
            val events = collectEvents(hotkey)

            assertFalse(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_B, ctrlAlt))
            assertFalse(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, 0))
            assertFalse(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK))
            assertFalse(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, ctrlAlt or InputEvent.SHIFT_DOWN_MASK))
            assertFalse(dispatch(KeyEvent.KEY_PRESSED, KeyEvent.VK_A, ctrlAlt or InputEvent.META_DOWN_MASK))

            assertEquals(listOf<GlobalHotkeyEvent>(registered), events)
        }

    @Test
    fun `同じホットキーの二重登録は競合を通知し解除後は登録できる`() =
        runTest {
            val first = mutableListOf<GlobalHotkeyEvent>()
            val job = launch(UnconfinedTestDispatcher(testScheduler)) { source.observe(hotkey).toList(first) }

            assertEquals(
                listOf<GlobalHotkeyEvent>(GlobalHotkeyEvent.Registration(HotkeyRegistrationState.Conflict)),
                source.observe(hotkey).toList(),
            )
            assertEquals(1, dispatchers.size)

            job.cancelAndJoin()
            assertEquals(listOf<GlobalHotkeyEvent>(registered), collectEvents(hotkey))
        }

    @Test
    fun `既定ではAWTのキーボードフォーカス管理に受け口を登録して解除できる`() =
        runTest {
            val events = mutableListOf<GlobalHotkeyEvent>()
            val job =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    AwtFakeGlobalHotkeySource().observe(hotkey).toList(events)
                }

            job.cancelAndJoin()

            assertEquals(listOf<GlobalHotkeyEvent>(registered), events)
        }

    private fun TestScope.collectEvents(target: GlobalHotkey): List<GlobalHotkeyEvent> {
        val events = mutableListOf<GlobalHotkeyEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { source.observe(target).toList(events) }
        return events
    }

    private fun dispatch(
        id: Int,
        keyCode: Int,
        modifiers: Int,
    ): Boolean {
        val event = KeyEvent(object : Component() {}, id, 0L, modifiers, keyCode, KeyEvent.CHAR_UNDEFINED)
        return dispatchers.single().dispatchKeyEvent(event)
    }
}
