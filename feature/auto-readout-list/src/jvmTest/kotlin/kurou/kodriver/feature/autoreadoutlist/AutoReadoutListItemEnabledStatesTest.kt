package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AutoReadoutListItemEnabledStatesTest {
    @Test
    fun `未ロードのキューと開始音は各キー定義の既定値を返す`() {
        assertTrue(queueEnabledOf(emptyMap(), Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root))
        assertFalse(queueEnabledOf(emptyMap(), Gt7Ps5ReadoutItemKey.MyBestLap.Root))
        assertFalse(queueEnabledOf(emptyMap(), Gt7Ps5ReadoutItemKey.MyBestLap.DetailEnabled))
        assertTrue(startSoundEnabledOf(emptyMap(), Gt7Ps5ReadoutItemKey.MyBestLap.Root))
        assertTrue(startSoundEnabledOf(emptyMap(), Gt7Ps5ReadoutItemKey.MyBestLap.DetailEnabled))
    }

    @Test
    fun `保存済みの値は既定値より優先される`() {
        val root = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root
        assertFalse(queueEnabledOf(mapOf(root to false), root))
        val myBestLap = Gt7Ps5ReadoutItemKey.MyBestLap.Root
        assertFalse(startSoundEnabledOf(mapOf(myBestLap to false), myBestLap))
    }
}
