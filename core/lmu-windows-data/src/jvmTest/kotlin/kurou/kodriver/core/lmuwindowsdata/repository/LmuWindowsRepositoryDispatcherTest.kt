package kurou.kodriver.core.lmuwindowsdata.repository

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
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import java.nio.ByteBuffer
import kotlin.coroutines.ContinuationInterceptor
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsRepositoryDispatcherTest {
    private val upstreamDispatchers = mutableListOf<Any?>()

    @Test
    fun `BrakeTemperature の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.telemetryBufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsBrakeTemperatureRepositoryImpl(source).brakeTemperatureStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.telemetryBufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `CarGap の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsCarGapRepositoryImpl(source).carGapStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `ClassCarGap の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsClassCarGapRepositoryImpl(source).classCarGapStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `Flag の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.scoringBufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsFlagRepositoryImpl(source).flagStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.scoringBufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `PitStatus の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.scoringBufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsPitStatusRepositoryImpl(source).pitStatusStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.scoringBufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `TyreCarcassTemperature の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.telemetryBufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsTyreCarcassTemperatureRepositoryImpl(source).tyreCarcassTemperatureStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.telemetryBufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `TyreDetached の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.telemetryBufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsTyreDetachedRepositoryImpl(source).tyreDetachedStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.telemetryBufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `TyreWear の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.telemetryBufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsTyreWearRepositoryImpl(source).tyreWearStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.telemetryBufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `VehicleApproach の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.telemetryBufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsVehicleApproachRepositoryImpl(source).nearbyVehiclesStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.telemetryBufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `VehicleDamage の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.telemetryBufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsVehicleDamageRepositoryImpl(source).vehicleDamageStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.telemetryBufferFlow }
            confirmVerified(source)
        }

    @Test
    fun `VirtualEnergy の変換は Default ディスパッチャで実行する`() =
        runTest {
            val source = mockk<LmuWindowsSharedMemorySource>()
            every { source.bufferFlow } returns dispatcherRecordingFlow()

            LmuWindowsVirtualEnergyRepositoryImpl(source).virtualEnergyStream().toList()

            assertEquals(listOf<Any?>(Dispatchers.Default), upstreamDispatchers)
            verify(exactly = 1) { source.bufferFlow }
            confirmVerified(source)
        }

    // 上流が実行されたディスパッチャだけを記録する。値は流さないため、変換自体は実行しない。
    private fun dispatcherRecordingFlow(): Flow<ByteBuffer> =
        flow { upstreamDispatchers.add(currentCoroutineContext()[ContinuationInterceptor]) }
}
