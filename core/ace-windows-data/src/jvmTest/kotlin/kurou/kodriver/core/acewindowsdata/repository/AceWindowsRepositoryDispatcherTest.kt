package kurou.kodriver.core.acewindowsdata.repository

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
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
    fun `BestLapTime の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsBestLapTimeRepositoryImpl(source).bestLapTimeStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `BrakeTemperature の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsBrakeTemperatureRepositoryImpl(source).brakeTemperatureStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `Flag の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsFlagRepositoryImpl(source).flagStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `Fuel の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsFuelRepositoryImpl(source).fuelStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `Gap の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsGapRepositoryImpl(source).gapStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `OverallPosition の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsOverallPositionRepositoryImpl(source).overallPositionStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `RemainingFuelLaps の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsRemainingFuelLapsRepositoryImpl(source).remainingFuelLapsStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `Status の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsStatusRepositoryImpl(source).statusStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `TyreCarcassTemperature の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsTyreCarcassTemperatureRepositoryImpl(source).tyreCarcassTemperatureStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `VehicleApproach の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<AceWindowsGraphicsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            AceWindowsVehicleApproachRepositoryImpl(source).vehicleApproachStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    // 上流が実行されたディスパッチャだけを記録する。値は流さないため、変換自体は実行しない。
    private fun dispatcherRecordingFlow(): Flow<ByteBuffer> =
        flow { upstreamDispatchers.add(currentCoroutineContext()[ContinuationInterceptor]) }
}
