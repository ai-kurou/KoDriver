package kurou.kodriver.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ManualReadoutSetTest {
    @Test
    fun `仮想キーと修飾キーの両方が一致する場合だけホットキーが割り当て済みと判定する`() {
        val set =
            ManualReadoutSet(
                id = "a",
                hotkeyVirtualKeyCode = 112,
                hotkeyModifiers = ManualReadoutHotkeyModifiers.CTRL_SHIFT,
            )

        assertTrue(set.hasHotkey(112, ManualReadoutHotkeyModifiers.CTRL_SHIFT))
        assertFalse(set.hasHotkey(113, ManualReadoutHotkeyModifiers.CTRL_SHIFT))
        assertFalse(set.hasHotkey(112, ManualReadoutHotkeyModifiers.CTRL_ALT))
        assertFalse(ManualReadoutSet("b").hasHotkey(112, ManualReadoutHotkeyModifiers.CTRL_SHIFT))
    }

    @Test
    fun `採番済みなら固定の番号を返し未採番なら一覧上の位置を返す`() {
        val sets = listOf(ManualReadoutSet("a", number = 5), ManualReadoutSet("b"))

        assertEquals(5, sets.displayNumberAt(0))
        assertEquals(2, sets.displayNumberAt(1))
    }
}
