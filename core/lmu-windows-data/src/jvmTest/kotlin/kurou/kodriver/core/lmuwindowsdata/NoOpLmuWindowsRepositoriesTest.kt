package kurou.kodriver.core.lmuwindowsdata

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class NoOpLmuWindowsRepositoriesTest {
    @Test
    fun `何も流さず未接続を返す`() =
        runTest {
            val repository = NoOpLmuWindowsRepository()

            assertEquals(emptyList(), repository.telemetryStream().toList())
            assertFalse(repository.isConnected())
            repository.disconnect()
            assertEquals(emptyList(), NoOpVehicleApproachRepository().nearbyVehiclesStream().toList())
            assertEquals(emptyList(), NoOpFlagRepository().flagStream().toList())
            assertEquals(emptyList(), NoOpPitStatusRepository().pitStatusStream().toList())
            assertEquals(emptyList(), NoOpVehicleDamageRepository().vehicleDamageStream().toList())
            assertEquals(emptyList(), NoOpTyreCarcassTemperatureRepository().tyreCarcassTemperatureStream().toList())
            assertEquals(emptyList(), NoOpBrakeTemperatureRepository().brakeTemperatureStream().toList())
            assertEquals(emptyList(), NoOpTyreWearRepository().tyreWearStream().toList())
            assertEquals(emptyList(), NoOpFfbClippingRepository().ffbClippingStream().toList())
            assertEquals(emptyList(), NoOpTyreDetachedRepository().tyreDetachedStream().toList())
            assertEquals(emptyList(), NoOpVirtualEnergyRepository().virtualEnergyStream().toList())
            assertEquals(emptyList(), NoOpVehicleClassRepository().vehicleClassStream().toList())
            assertEquals(emptyList(), NoOpCarGapRepository().carGapStream().toList())
            assertEquals(emptyList(), NoOpClassCarGapRepository().classCarGapStream().toList())
        }
}
