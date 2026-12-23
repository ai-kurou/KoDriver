package kurou.kodriver.feature.main

import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals

class ConnectionBannerUiStateTest {
    @Test
    fun `全シミュレーターで対応するシミュレーター種別を返す`() {
        val expected =
            mapOf(
                Simulator.LmuWindows to ConnectionBannerSimulatorKind.LMU,
                Simulator.Gt7Ps5 to ConnectionBannerSimulatorKind.GT7,
                Simulator.AceWindows to ConnectionBannerSimulatorKind.ACE,
                Simulator.AcrWindows to ConnectionBannerSimulatorKind.ACR,
                Simulator.IracingWindows to ConnectionBannerSimulatorKind.IRACING,
            )

        assertEquals(Simulator.entries.toSet(), expected.keys)
        for ((simulator, kind) in expected) {
            val state = ConnectionBannerVmUiState(selectedSimulator = simulator)
            assertEquals(kind, state.simulatorKind, "simulator=$simulator")
        }
    }
}
