package kurou.kodriver.core.acewindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.windowssharedmemory.datasource.FakeWindowsSharedMemoryReader
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsOverallPositionData
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.WheelIndex
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsGraphicsRepositoryImplsTest {
    private fun makeSource(configureBuffer: (ByteBuffer) -> Unit = {}) =
        AceWindowsGraphicsSharedMemorySource(
            pollingIntervalMs = { 1L },
            reconnectIntervalMs = 1L,
            reader =
                FakeWindowsSharedMemoryReader(
                    initialOpen = true,
                    bufferSize = 8_192,
                    configureBuffer = configureBuffer,
                ),
            scope = CoroutineScope(SupervisorJob()),
        )

    @Test
    fun `Flag・Status・BestLapTime・RemainingFuelLapsはreaderがopen済みのときデータをemitする`() =
        runTest {
            AceWindowsFlagRepositoryImpl(source = makeSource()).flagStream().first()
            AceWindowsStatusRepositoryImpl(source = makeSource()).statusStream().first()
            AceWindowsMyBestLapRepositoryImpl(source = makeSource()).myBestLapStream().first()
            AceWindowsRemainingFuelLapsRepositoryImpl(source = makeSource()).remainingFuelLapsStream().first()
        }

    @Test
    fun `Gapはreaderがopen済みのときデータをemitする`() =
        runTest {
            val repo = AceWindowsCarGapRepositoryImpl(source = makeSource())

            assertEquals(AceWindowsCarGapData(0f, 0f, 0, List(13) { 0 }), repo.carGapStream().first())
        }

    @Test
    fun `BrakeTemperatureはreaderがopen済みのとき4輪分のブレーキ温度をemitする`() =
        runTest {
            val repo =
                AceWindowsBrakeTemperatureRepositoryImpl(
                    source = makeSource { it.putFloat(236, 300.0f) },
                )

            val result = repo.brakeTemperatureStream().first()

            assertEquals(WheelIndex.entries.toSet(), result.wheels.keys)
            assertEquals(CelsiusReading(300.0f), result.wheels[WheelIndex.FRONT_LEFT])
        }

    @Test
    fun `TyreCarcassTemperatureはreaderがopen済みのとき4輪分のカーカス平均温度をemitする`() =
        runTest {
            val repo = AceWindowsTyreCarcassTemperatureRepositoryImpl(source = makeSource())

            val result = repo.tyreCarcassTemperatureStream().first()

            assertEquals(WheelIndex.entries.toSet(), result.wheels.keys)
        }

    @Test
    fun `OverallPositionはreaderがopen済みのときデータをemitする`() =
        runTest {
            val repo =
                AceWindowsOverallPositionRepositoryImpl(
                    source =
                        makeSource {
                            it.putInt(2388, 2)
                            it.putInt(2392, 20)
                        },
                )

            assertEquals(AceWindowsOverallPositionData(3, 20), repo.overallPositionStream().first())
        }

    @Test
    fun `FfbClippingはreaderがopen済みのときデータをemitする`() =
        runTest {
            val repo = AceWindowsFfbClippingRepositoryImpl(source = makeSource { it.putFloat(96, 1.0f) })

            assertEquals(AceWindowsFfbClippingData(1.0f), repo.ffbClippingStream().first())
        }
}
