package kurou.kodriver.core.acrwindowsdata

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class NoOpAcrWindowsRepositoriesTest {
    @Test
    fun `何も流さず未接続を返す`() =
        runTest {
            val vehicleRepository = NoOpAcrWindowsVehicleRepository()

            assertEquals(emptyList(), vehicleRepository.vehicleStream().toList())
            assertFalse(vehicleRepository.isConnected())
            assertEquals(emptyList(), NoOpAcrWindowsStatusRepository().statusStream().toList())
            assertEquals(emptyList(), NoOpAcrWindowsStageProgressRepository().stageProgressStream().toList())
        }
}
