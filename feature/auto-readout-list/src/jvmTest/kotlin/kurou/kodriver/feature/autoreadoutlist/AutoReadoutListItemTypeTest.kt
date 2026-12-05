package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AutoReadoutListItemTypeTest {
    init {
        registerAllReadoutItemKeys()
    }

    @Test
    fun `アイテムは自分のシミュレーターにだけbelongsToがtrueを返す`() {
        assertTrue(LmuWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.LmuWindows))
        assertFalse(LmuWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.Gt7Ps5))
        assertTrue(Gt7Ps5AutoReadoutListItemType.MyBestLap.belongsTo(Simulator.Gt7Ps5))
        assertTrue(AceWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.AceWindows))
        assertFalse(AceWindowsAutoReadoutListItemType.Flag.belongsTo(Simulator.LmuWindows))
    }
}
