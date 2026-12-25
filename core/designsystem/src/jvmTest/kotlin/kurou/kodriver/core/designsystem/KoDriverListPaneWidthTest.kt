package kurou.kodriver.core.designsystem

import androidx.compose.ui.unit.dp
import org.junit.Test
import kotlin.test.assertEquals

class KoDriverListPaneWidthTest {
    @Test
    fun `一覧ペインは詳細ペインに360dpを残す幅まで縮み確保できなければ半分になる`() {
        val widths = listOf(1000.dp, 760.dp, 740.dp, 720.dp, 600.dp).map { koDriverListPaneWidth(it) }

        assertEquals(listOf(400.dp, 400.dp, 380.dp, 360.dp, 300.dp), widths)
    }
}
