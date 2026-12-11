package kurou.kodriver.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class KoDriverServerFeatureTest {
    @Test
    fun `webSocketPathはSimulator idとfeatureからパスを生成する`() {
        assertEquals("/ws/lmu_windows/telemetry", KoDriverServerFeature.TELEMETRY.webSocketPath(Simulator.LmuWindows))
        assertEquals("/ws/lmu_windows/flags", KoDriverServerFeature.FLAGS.webSocketPath(Simulator.LmuWindows))
        assertEquals(
            "/ws/lmu_windows/vehicle_approach",
            KoDriverServerFeature.VEHICLE_APPROACH.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals(
            "/ws/lmu_windows/brake_wear",
            KoDriverServerFeature.BRAKE_WEAR.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals("/ws/lmu_windows/damage", KoDriverServerFeature.DAMAGE.webSocketPath(Simulator.LmuWindows))
        assertEquals(
            "/ws/lmu_windows/tyre_carcass_temperature",
            KoDriverServerFeature.TYRE_CARCASS_TEMPERATURE.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals(
            "/ws/lmu_windows/brake_temperature",
            KoDriverServerFeature.BRAKE_TEMPERATURE.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals(
            "/ws/lmu_windows/tyre_wear",
            KoDriverServerFeature.TYRE_WEAR.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals(
            "/ws/lmu_windows/vehicle_class",
            KoDriverServerFeature.VEHICLE_CLASS.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals(
            "/ws/ace_windows/overall_position",
            KoDriverServerFeature.OVERALL_POSITION.webSocketPath(Simulator.AceWindows),
        )
        assertEquals(
            "/ws/ace_windows/ffb_clipping",
            KoDriverServerFeature.FFB_CLIPPING.webSocketPath(Simulator.AceWindows),
        )
        assertEquals("/ws/acr_windows/vehicle", KoDriverServerFeature.VEHICLE.webSocketPath(Simulator.AcrWindows))
        assertEquals(
            "/ws/acr_windows/stage_progress",
            KoDriverServerFeature.STAGE_PROGRESS.webSocketPath(Simulator.AcrWindows),
        )
        assertEquals("/ws/ace_windows/fuel", KoDriverServerFeature.FUEL.webSocketPath(Simulator.AceWindows))
        assertEquals("/ws/ace_windows/status", KoDriverServerFeature.STATUS.webSocketPath(Simulator.AceWindows))
        assertEquals(
            "/ws/lmu_windows/pit_status",
            KoDriverServerFeature.PIT_STATUS.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals(
            "/ws/lmu_windows/tyre_detached",
            KoDriverServerFeature.TYRE_DETACHED.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals(
            "/ws/lmu_windows/car_gap",
            KoDriverServerFeature.CAR_GAP.webSocketPath(Simulator.LmuWindows),
        )
        assertEquals(
            "/ws/lmu_windows/class_car_gap",
            KoDriverServerFeature.CLASS_CAR_GAP.webSocketPath(Simulator.LmuWindows),
        )
    }
}
