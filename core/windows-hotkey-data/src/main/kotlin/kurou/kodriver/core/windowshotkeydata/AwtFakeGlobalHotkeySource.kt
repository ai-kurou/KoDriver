package kurou.kodriver.core.windowshotkeydata

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kurou.kodriver.domain.model.HotkeyRegistrationState
import java.awt.KeyEventDispatcher
import java.awt.KeyboardFocusManager
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.beans.PropertyChangeListener
import java.util.concurrent.ConcurrentHashMap

/**
 * Windows 以外で動作確認するための、開発用の疑似ホットキー。
 *
 * OS には登録せず、アプリのウィンドウが受け取ったキー入力を押下として通知する（ほかのアプリが手前のときは届かない）。
 * `RegisterHotKey` に合わせ、同じホットキーの二重登録は `Conflict` を通知し、一致した押下は他の部品へ渡さず、
 * 長押しでは1回だけ通知する。仮想キーコードは数字と英字で Windows と AWT の値が同じため、そのまま比較する。
 *
 * [addDispatcher] はキー入力の受け口と、アプリがフォーカスを失ったときに呼ぶ関数を登録し、両方を解除する関数を返す。
 */
internal class AwtFakeGlobalHotkeySource(
    private val addDispatcher: (KeyEventDispatcher, () -> Unit) -> () -> Unit = ::addToKeyboardFocusManager,
) : GlobalHotkeySource {
    private val registeredHotkeys: MutableSet<GlobalHotkey> = ConcurrentHashMap.newKeySet()

    override fun observe(hotkey: GlobalHotkey): Flow<GlobalHotkeyEvent> =
        callbackFlow {
            if (!registeredHotkeys.add(hotkey)) {
                trySend(GlobalHotkeyEvent.Registration(HotkeyRegistrationState.Conflict))
                close()
                return@callbackFlow
            }
            val dispatcher = HotkeyDispatcher(hotkey) { trySend(GlobalHotkeyEvent.Pressed) }
            val removeDispatcher = addDispatcher(dispatcher, dispatcher::release)
            trySend(GlobalHotkeyEvent.Registration(HotkeyRegistrationState.Registered))
            awaitClose {
                removeDispatcher()
                registeredHotkeys.remove(hotkey)
            }
        }.buffer(Channel.UNLIMITED)
}

/** [hotkey] に一致する押下で [onPressed] を呼んで消費する。キーを離すまで [onPressed] は呼び直さない。 */
private class HotkeyDispatcher(
    private val hotkey: GlobalHotkey,
    private val onPressed: () -> Unit,
) : KeyEventDispatcher {
    private var held = false

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != hotkey.virtualKeyCode) return false
        if (event.id == KeyEvent.KEY_RELEASED) release()
        val matched = event.id == KeyEvent.KEY_PRESSED && event.windowsModifiers() == hotkey.modifiers
        if (matched && !held) {
            held = true
            onPressed()
        }
        return matched
    }

    /** キーを離した扱いにする。フォーカスを失うと、キーを離したイベントが届かないことがある。 */
    fun release() {
        held = false
    }
}

/** 押されている修飾キーを、Windows の修飾キーのビットマスクにする。 */
private fun KeyEvent.windowsModifiers(): Int =
    WINDOWS_MODIFIERS_BY_AWT_MASK.entries.fold(0) { modifiers, (awtMask, windowsMask) ->
        if (modifiersEx and awtMask != 0) modifiers or windowsMask else modifiers
    }

/** AWT の修飾キーと、Windows の MOD_ALT / MOD_CONTROL / MOD_SHIFT / MOD_WIN の対応。 */
private val WINDOWS_MODIFIERS_BY_AWT_MASK =
    mapOf(
        InputEvent.ALT_DOWN_MASK to 0x1,
        InputEvent.CTRL_DOWN_MASK to 0x2,
        InputEvent.SHIFT_DOWN_MASK to 0x4,
        InputEvent.META_DOWN_MASK to 0x8,
    )

private fun addToKeyboardFocusManager(
    dispatcher: KeyEventDispatcher,
    onFocusLost: () -> Unit,
): () -> Unit {
    val manager = KeyboardFocusManager.getCurrentKeyboardFocusManager()
    val focusListener = focusLostListener(onFocusLost)
    manager.addKeyEventDispatcher(dispatcher)
    manager.addPropertyChangeListener(FOCUSED_WINDOW_PROPERTY, focusListener)
    return {
        manager.removeKeyEventDispatcher(dispatcher)
        manager.removePropertyChangeListener(FOCUSED_WINDOW_PROPERTY, focusListener)
    }
}

/** フォーカスを持つウィンドウがなくなったときに [onFocusLost] を呼ぶ。 */
internal fun focusLostListener(onFocusLost: () -> Unit): PropertyChangeListener =
    PropertyChangeListener { event -> if (event.newValue == null) onFocusLost() }

private const val FOCUSED_WINDOW_PROPERTY = "focusedWindow"
