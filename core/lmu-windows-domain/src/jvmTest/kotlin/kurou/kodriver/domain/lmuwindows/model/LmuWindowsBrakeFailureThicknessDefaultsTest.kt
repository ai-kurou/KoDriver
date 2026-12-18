package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.BrakeThicknessMeters
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsBrakeFailureThicknessDefaultsTest {
    @Test
    fun `Hypercar・LMP2・LMP2_ELMS・LMP3は25mm`() {
        assertEquals(
            BrakeThicknessMeters(0.025f),
            lmuWindowsVehicleClassBrakeFailureThicknessDefault(LmuWindowsVehicleClassData.Hypercar),
        )
        assertEquals(
            BrakeThicknessMeters(0.025f),
            lmuWindowsVehicleClassBrakeFailureThicknessDefault(LmuWindowsVehicleClassData.P2),
        )
        assertEquals(
            BrakeThicknessMeters(0.025f),
            lmuWindowsVehicleClassBrakeFailureThicknessDefault(LmuWindowsVehicleClassData.P2Elms),
        )
        assertEquals(
            BrakeThicknessMeters(0.025f),
            lmuWindowsVehicleClassBrakeFailureThicknessDefault(LmuWindowsVehicleClassData.P3),
        )
    }

    @Test
    fun `GTE・GT3・Innovativeは30mm`() {
        assertEquals(
            BrakeThicknessMeters(0.030f),
            lmuWindowsVehicleClassBrakeFailureThicknessDefault(LmuWindowsVehicleClassData.Gte),
        )
        assertEquals(
            BrakeThicknessMeters(0.030f),
            lmuWindowsVehicleClassBrakeFailureThicknessDefault(LmuWindowsVehicleClassData.Gt3),
        )
        assertEquals(
            BrakeThicknessMeters(0.030f),
            lmuWindowsVehicleClassBrakeFailureThicknessDefault(LmuWindowsVehicleClassData.Innovative),
        )
    }

    @Test
    fun `未知のクラスは25mm`() {
        assertEquals(
            BrakeThicknessMeters(0.025f),
            lmuWindowsVehicleClassBrakeFailureThicknessDefault(LmuWindowsVehicleClassData.Unknown("X")),
        )
    }
}
