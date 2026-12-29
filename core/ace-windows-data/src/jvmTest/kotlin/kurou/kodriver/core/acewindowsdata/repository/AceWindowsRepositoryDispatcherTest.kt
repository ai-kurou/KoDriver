package kurou.kodriver.core.acewindowsdata.repository

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import java.nio.ByteBuffer
import kotlin.coroutines.ContinuationInterceptor
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsRepositoryDispatcherTest {
    private val upstreamDispatchers = mutableListOf<Any?>()

    @Test
    fun `各 Repository の変換は Default ディスパッチャで実行する`() =
        runTest {
            listOf(
                case("BestLapTime") { AceWindowsMyBestLapRepositoryImpl(it).myBestLapStream() },
                case("BrakeTemperature") { AceWindowsBrakeTemperatureRepositoryImpl(it).brakeTemperatureStream() },
                case("Flag") { AceWindowsFlagRepositoryImpl(it).flagStream() },
                case("FfbClipping") { AceWindowsFfbClippingRepositoryImpl(it).ffbClippingStream() },
                case("Fuel") { AceWindowsFuelRepositoryImpl(it).fuelStream() },
                case("Gap") { AceWindowsCarGapRepositoryImpl(it).carGapStream() },
                case("OverallPosition") { AceWindowsOverallPositionRepositoryImpl(it).overallPositionStream() },
                case("RemainingFuelLaps") { AceWindowsRemainingFuelLapsRepositoryImpl(it).remainingFuelLapsStream() },
                case("Status") { AceWindowsStatusRepositoryImpl(it).statusStream() },
                case(
                    "TyreCarcassTemperature",
                ) { AceWindowsTyreCarcassTemperatureRepositoryImpl(it).tyreCarcassTemperatureStream() },
                case("VehicleApproach") { AceWindowsVehicleApproachRepositoryImpl(it).vehicleApproachStream() },
            ).forEach { (name, stream) ->
                upstreamDispatchers.clear()
                val source = mockk<AceWindowsGraphicsSharedMemorySource>()
                every { source.bufferFlow } returns dispatcherRecordingFlow()
                // FFB クリッピングは短い間隔の読み取りも購読する。
                val isFfbClipping = name == "FfbClipping"
                if (isFfbClipping) {
                    every { source.ffbStrengthSampleFlow } returns emptyFlow()
                    every { source.pollingIntervalMs } returns { 100L }
                }

                stream(source).toList()

                assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers, name)
                verify(exactly = 1) { source.bufferFlow }
                if (isFfbClipping) {
                    verify(exactly = 1) { source.ffbStrengthSampleFlow }
                    verify(exactly = 1) { source.pollingIntervalMs }
                }
                confirmVerified(source)
            }
        }

    private fun case(
        name: String,
        stream: (AceWindowsGraphicsSharedMemorySource) -> Flow<*>,
    ) = name to stream

    // 上流が実行されたディスパッチャだけを記録する。値は流さないため、変換自体は実行しない。
    private fun dispatcherRecordingFlow(): Flow<ByteBuffer> =
        flow { upstreamDispatchers.add(currentCoroutineContext()[ContinuationInterceptor]) }
}
