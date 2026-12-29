package kurou.kodriver.core.lmuwindowsdata.repository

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
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import java.nio.ByteBuffer
import kotlin.coroutines.ContinuationInterceptor
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsRepositoryDispatcherTest {
    private val upstreamDispatchers = mutableListOf<Any?>()

    @Test
    fun `各 Repository の変換は Default ディスパッチャで実行する`() =
        runTest {
            listOf(
                case("BrakeTemperature", "telemetryBufferFlow") {
                    LmuWindowsBrakeTemperatureRepositoryImpl(it).brakeTemperatureStream()
                },
                case("CarGap", "bufferFlow") { LmuWindowsCarGapRepositoryImpl(it).carGapStream() },
                case("ClassCarGap", "bufferFlow") { LmuWindowsClassCarGapRepositoryImpl(it).classCarGapStream() },
                case(
                    "FfbClipping",
                    "bufferFlow",
                ) { LmuWindowsFfbClippingRepositoryImpl(it).ffbClippingStream() },
                case("Flag", "scoringBufferFlow") { LmuWindowsFlagRepositoryImpl(it).flagStream() },
                case("PitStatus", "scoringBufferFlow") { LmuWindowsPitStatusRepositoryImpl(it).pitStatusStream() },
                case("TyreCarcassTemperature", "telemetryBufferFlow") {
                    LmuWindowsTyreCarcassTemperatureRepositoryImpl(it).tyreCarcassTemperatureStream()
                },
                case(
                    "TyreDetached",
                    "telemetryBufferFlow",
                ) { LmuWindowsTyreDetachedRepositoryImpl(it).tyreDetachedStream() },
                case("TyreWear", "telemetryBufferFlow") { LmuWindowsTyreWearRepositoryImpl(it).tyreWearStream() },
                case(
                    "VehicleApproach",
                    "telemetryBufferFlow",
                ) { LmuWindowsVehicleApproachRepositoryImpl(it).nearbyVehiclesStream() },
                case(
                    "VehicleDamage",
                    "telemetryBufferFlow",
                ) { LmuWindowsVehicleDamageRepositoryImpl(it).vehicleDamageStream() },
                case("VirtualEnergy", "bufferFlow") { LmuWindowsVirtualEnergyRepositoryImpl(it).virtualEnergyStream() },
            ).forEach { (name, flowName, stream) ->
                upstreamDispatchers.clear()
                val source = mockk<LmuWindowsSharedMemorySource>()
                when (flowName) {
                    "telemetryBufferFlow" -> every { source.telemetryBufferFlow } returns dispatcherRecordingFlow()
                    "scoringBufferFlow" -> every { source.scoringBufferFlow } returns dispatcherRecordingFlow()
                    else -> every { source.bufferFlow } returns dispatcherRecordingFlow()
                }
                // FFB クリッピングは短い間隔の読み取りも購読する。
                val isFfbClipping = name == "FfbClipping"
                if (isFfbClipping) {
                    every { source.ffbTorqueSampleFlow } returns emptyFlow()
                    every { source.pollingIntervalMs } returns { 100L }
                }

                stream(source).toList()

                assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers, name)
                when (flowName) {
                    "telemetryBufferFlow" -> verify(exactly = 1) { source.telemetryBufferFlow }
                    "scoringBufferFlow" -> verify(exactly = 1) { source.scoringBufferFlow }
                    else -> verify(exactly = 1) { source.bufferFlow }
                }
                if (isFfbClipping) {
                    verify(exactly = 1) { source.ffbTorqueSampleFlow }
                    verify(exactly = 1) { source.pollingIntervalMs }
                }
                confirmVerified(source)
            }
        }

    private data class Case(
        val name: String,
        val flowName: String,
        val stream: (LmuWindowsSharedMemorySource) -> Flow<*>,
    )

    private fun case(
        name: String,
        flowName: String,
        stream: (LmuWindowsSharedMemorySource) -> Flow<*>,
    ) = Case(name, flowName, stream)

    // 上流が実行されたディスパッチャだけを記録する。値は流さないため、変換自体は実行しない。
    private fun dispatcherRecordingFlow(): Flow<ByteBuffer> =
        flow { upstreamDispatchers.add(currentCoroutineContext()[ContinuationInterceptor]) }
}
