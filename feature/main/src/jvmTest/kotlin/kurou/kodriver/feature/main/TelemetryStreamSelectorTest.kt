package kurou.kodriver.feature.main

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusData
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStatusUseCase
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5TelemetryData
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UseCase
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsUseCase
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class TelemetryStreamSelectorTest {
    private val observeLmuWindows: ObserveLmuWindowsUseCase = mockk()
    private val observeGt7Ps5: ObserveGt7Ps5UseCase = mockk()
    private val observeAceWindowsStatus: ObserveAceWindowsStatusUseCase = mockk()
    private val observeAcrWindowsStatus: ObserveAcrWindowsStatusUseCase = mockk()

    @Test
    fun `選択中シミュレーターのUseCaseだけを購読する`() {
        val lmu = flow<LmuWindowsTelemetryData> {}
        // 分岐の取り違えを assertSame で検出できるよう、別インスタンスになる flow ビルダーを使う（emptyFlow は共有）。
        val gt7 = flow<Gt7Ps5TelemetryData> {}
        val ace = flow<AceWindowsStatusData> {}
        every { observeLmuWindows() } returns lmu
        every { observeGt7Ps5() } returns gt7
        every { observeAceWindowsStatus() } returns ace
        val acr = flow<AcrWindowsStatusData> {}
        every { observeAcrWindowsStatus() } returns acr

        listOf(
            Simulator.LmuWindows to lmu,
            Simulator.Gt7Ps5 to gt7,
            Simulator.AceWindows to ace,
            Simulator.AcrWindows to acr,
        ).forEach { (simulator, expected) ->
            val actual =
                selectTelemetryStream(
                    simulator,
                    observeLmuWindows,
                    observeGt7Ps5,
                    observeAceWindowsStatus,
                    observeAcrWindowsStatus,
                )
            assertSame(expected, actual, "simulator=$simulator")
        }
        verify(exactly = 1) { observeLmuWindows() }
        verify(exactly = 1) { observeGt7Ps5() }
        verify(exactly = 1) { observeAceWindowsStatus() }
        verify(exactly = 1) { observeAcrWindowsStatus() }
        confirmVerified(observeLmuWindows, observeGt7Ps5, observeAceWindowsStatus, observeAcrWindowsStatus)
    }

    @Test
    fun `iRacingは何も流さず他のUseCaseを購読しない`() =
        runTest {
            val actual =
                selectTelemetryStream(
                    Simulator.IracingWindows,
                    observeLmuWindows,
                    observeGt7Ps5,
                    observeAceWindowsStatus,
                    observeAcrWindowsStatus,
                )

            assertEquals(emptyList<Any?>(), actual.toList())
            confirmVerified(observeLmuWindows, observeGt7Ps5, observeAceWindowsStatus, observeAcrWindowsStatus)
        }
}
