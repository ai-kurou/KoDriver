package kurou.kodriver.domain.lmuwindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehiclesData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsThreeWidePosition
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachThresholdsPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveLmuWindowsThreeWideUseCaseTest {
    private val repository: LmuWindowsVehicleApproachRepository = mockk()
    private val thresholdsRepository: LmuWindowsVehicleApproachThresholdsPreferencesRepository = mockk()

    private suspend fun assertPosition(
        expected: LmuWindowsThreeWidePosition,
        vararg positions: Pair<Double, Double>,
    ) {
        val vehicles =
            positions.mapIndexed { id, (lateral, longitudinal) ->
                LmuWindowsNearbyVehicleData(vehicleId = id, lateralMeters = lateral, longitudinalMeters = longitudinal)
            }
        every { repository.nearbyVehiclesStream() } returns flowOf(LmuWindowsNearbyVehiclesData(vehicles))
        every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns flowOf(4.5)
        every { thresholdsRepository.observeLateralThresholdMeters() } returns flowOf(5.0)

        val result = ObserveLmuWindowsThreeWideUseCase(repository, thresholdsRepository)().first()

        assertEquals(expected, result, positions.joinToString())
    }

    private fun verifyStreams(count: Int) {
        verify(exactly = count) { repository.nearbyVehiclesStream() }
        verify(exactly = count) { thresholdsRepository.observeLongitudinalThresholdMeters() }
        verify(exactly = count) { thresholdsRepository.observeLateralThresholdMeters() }
        confirmVerified(repository, thresholdsRepository)
    }

    @Test
    fun `左右の両側に並走車がいれば自車は中央になる`() =
        runTest {
            assertPosition(LmuWindowsThreeWidePosition.CENTER, -1.0 to 0.0, 5.0 to 4.4)
            verifyStreams(1)
        }

    @Test
    fun `片側の2台が横に並んでいれば自車は端になり外側の車は閾値より遠くてもよい`() =
        runTest {
            assertPosition(LmuWindowsThreeWidePosition.LEFTMOST, 2.0 to 0.0, 3.5 to 1.0)
            assertPosition(LmuWindowsThreeWidePosition.RIGHTMOST, -3.0 to 0.0, -8.0 to -1.0)
            verifyStreams(2)
        }

    @Test
    fun `条件を満たさない配置はスリーワイドにしない`() =
        runTest {
            val cases =
                listOf(
                    // 周辺車両なし
                    emptyList(),
                    // 同じ側の2台が縦列
                    listOf(2.0 to 3.0, 3.4 to -3.0),
                    // 2台とも自車とは重なるが、互いには前後にずれている
                    listOf(2.0 to 4.0, 4.0 to -4.0),
                    // 外側の車が内側の車から離れすぎ
                    listOf(2.0 to 0.0, 7.1 to 0.0),
                    // 内側の車がなく、2台とも閾値より遠い
                    listOf(5.5 to 0.0, 7.5 to 0.0),
                    // 片方の車が前後方向で重なっていない
                    listOf(-2.0 to 0.0, 2.0 to 4.5),
                    // 片方の車が横方向の最小値未満
                    listOf(-0.9 to 0.0, 2.0 to 0.0),
                )

            cases.forEach { assertPosition(LmuWindowsThreeWidePosition.NONE, *it.toTypedArray()) }
            verifyStreams(cases.size)
        }
}
