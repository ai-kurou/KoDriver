@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelPitTimingTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `最速ラップの30秒前を過ぎて閾値以下になるとPitTimingWarningを読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear())
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "バーチャルエネルギー切れのため必ずピットイン",
                    ),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `ピットタイミング項目が無効ならPitTimingWarningを読み上げない`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to false),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear())
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `バーチャルエネルギーのピットタイミングが無効ならRoot有効でもPitTimingWarningを読み上げない`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                pitTimingEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy to false),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear())
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `燃料クラスはVEとタイヤが未受信でも燃料のピットタイミングを読み上げる`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            var now = 0L
            createViewModel(
                telemetryChannel = telemetry,
                ttsEngine = mockTts(spoken),
                vehicleClass = LmuWindowsVehicleClassData.P2,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { now },
            )
            stubTelemetryLogSave(logs, createdAt = 150_000L, LmuWindowsReadoutItemKey.PitTiming.Root)

            suspend fun send(
                lap: Int,
                liters: Double,
            ) {
                telemetry.send(
                    fakeTelemetryData(
                        currentLap = lap,
                        bestLapTimeMs = 90_000L,
                        fuelCurrentLiters = liters,
                        fuelCapacityLiters = 100.0,
                    ),
                )
            }
            send(0, 100.0)
            send(1, 100.0)
            now = 45_000L
            send(1, 90.0)
            now = 90_000L
            send(1, 80.0)
            send(2, 80.0)
            now = 150_000L
            send(2, 5.0)
            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        PitTimingSource.Fuel,
                        resolvedText = "燃料は残り1周未満",
                    ),
                ),
                spoken,
            )
            assertEquals("燃料は残り1周未満", logs.single().narratedText)
        }

    @Test
    fun `タイヤ摩耗のピットタイミングが無効ならRoot有効でもPitTimingWarningを読み上げない`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingTyreWearLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                pitTimingEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.TyreWear to false),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear(fl = 1.0))
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 90_000L
            tyreWearChannel.send(tyreWear(fl = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            tyreWearChannel.send(tyreWear(fl = 0.05))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `最も摩耗した車輪を基準に閾値以下になるとPitTimingWarningを読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingTyreWearLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )

            stubTelemetryLogSave(logs, createdAt = 150_000L, LmuWindowsReadoutItemKey.PitTiming.Root)

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear(fl = 1.0))
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 90_000L
            tyreWearChannel.send(tyreWear(fl = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            tyreWearChannel.send(tyreWear(fl = 0.05))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.TyreWear,
                        resolvedText = "タイヤ交換へ",
                    ),
                ),
                spokenTexts,
            )
            assertEquals("タイヤ交換へ", logs.single().narratedText)
        }

    @Test
    fun `給油後はピットタイミングのバーチャルエネルギー予想残り周回数を再度読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )
            stubTelemetryLogSave(logs, createdAt = 150_000L, LmuWindowsReadoutItemKey.PitTiming.Root)
            stubTelemetryLogSave(logs, createdAt = 330_000L, LmuWindowsReadoutItemKey.PitTiming.Root)

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear())
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))
            currentTime = 155_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            currentTime = 180_000L
            telemetryChannel.send(fakeTelemetryData(currentLap = 3, bestLapTimeMs = 90_000L))
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            currentTime = 225_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            currentTime = 270_000L
            telemetryChannel.send(fakeTelemetryData(currentLap = 4, bestLapTimeMs = 90_000L))
            currentTime = 330_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "バーチャルエネルギー切れのため必ずピットイン",
                    ),
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "バーチャルエネルギー切れのため必ずピットイン",
                    ),
                ),
                spokenTexts,
            )
            assertEquals(2, logs.size)
        }

    @Test
    fun `タイヤ交換後はピットタイミングのタイヤ摩耗予想残り周回数を再度読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingTyreWearLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )
            stubTelemetryLogSave(logs, createdAt = 150_000L, LmuWindowsReadoutItemKey.PitTiming.Root)
            stubTelemetryLogSave(logs, createdAt = 330_000L, LmuWindowsReadoutItemKey.PitTiming.Root)

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear(fl = 1.0))
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 90_000L
            tyreWearChannel.send(tyreWear(fl = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            tyreWearChannel.send(tyreWear(fl = 0.05))
            currentTime = 155_000L
            tyreWearChannel.send(tyreWear(fl = 1.0))
            currentTime = 180_000L
            telemetryChannel.send(fakeTelemetryData(currentLap = 3, bestLapTimeMs = 90_000L))
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 225_000L
            tyreWearChannel.send(tyreWear(fl = 0.8))
            currentTime = 270_000L
            telemetryChannel.send(fakeTelemetryData(currentLap = 4, bestLapTimeMs = 90_000L))
            currentTime = 330_000L
            tyreWearChannel.send(tyreWear(fl = 0.05))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.TyreWear,
                        resolvedText = "タイヤ交換へ",
                    ),
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.TyreWear,
                        resolvedText = "タイヤ交換へ",
                    ),
                ),
                spokenTexts,
            )
            assertEquals(2, logs.size)
        }

    @Test
    fun `バーチャルエネルギーとタイヤ摩耗が同時に閾値以下になった場合は予想残り周回数が低い方のみ読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                pitTimingTyreWearLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear(fl = 1.0))
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            tyreWearChannel.send(tyreWear(fl = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            // 消費率(0.2/ラップ)基準で バーチャルエネルギー予想残り0周、タイヤ摩耗予想残り1周となるようにする
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))
            tyreWearChannel.send(tyreWear(fl = 0.25))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "バーチャルエネルギー切れのため必ずピットイン",
                    ),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `タイヤ摩耗の予想残り周回数が低い場合は算出元を維持して読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                pitTimingTyreWearLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear(fl = 1.0))
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            tyreWearChannel.send(tyreWear(fl = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            // タイヤ摩耗予想残り0周を先に通知し、VE予想残り1周は同一ラップのゲートで抑止する。
            tyreWearChannel.send(tyreWear(fl = 0.05))
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.25))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.TyreWear,
                        resolvedText = "タイヤ交換へ",
                    ),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `両方のピットタイミング警告が同時に発火しタイヤ摩耗の残り周回数が低い場合はタイヤ摩耗のみ読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                pitTimingTyreWearLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear(fl = 1.0))
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            tyreWearChannel.send(tyreWear(fl = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            // 読み上げ可能時刻の直前にVE残り1周、タイヤ摩耗残り0周の入力を揃える。
            currentTime = 149_999L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.25))
            tyreWearChannel.send(tyreWear(fl = 0.05))
            assertEquals(emptyList(), spokenTexts)

            currentTime = 150_000L
            telemetryChannel.send(
                fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L).copy(timestampMs = currentTime),
            )

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.TyreWear,
                        resolvedText = "タイヤ交換へ",
                    ),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `バーチャルエネルギーとタイヤ摩耗が同時に閾値以下になり残り周回数が同じ場合はバーチャルエネルギーを読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                pitTimingTyreWearLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear(fl = 1.0))
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            tyreWearChannel.send(tyreWear(fl = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            // 読み上げ可能時刻の直前に両方の予想残り周回数を0周に揃える。
            currentTime = 149_999L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))
            tyreWearChannel.send(tyreWear(fl = 0.05))
            assertEquals(emptyList(), spokenTexts)

            // 同じtickで両方の警告を発火させ、同点時のVE優先を検証する。
            currentTime = 150_000L
            telemetryChannel.send(
                fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L).copy(timestampMs = currentTime),
            )

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "バーチャルエネルギー切れのため必ずピットイン",
                    ),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `同一周でゲートに抑止された警告は翌周に読み上げ通過済みの同じ残り周回数は再度読み上げない`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                pitTimingTyreWearLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear(fl = 1.0))
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            tyreWearChannel.send(tyreWear(fl = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            tyreWearChannel.send(tyreWear(fl = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))
            tyreWearChannel.send(tyreWear(fl = 0.05))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "バーチャルエネルギー切れのため必ずピットイン",
                    ),
                ),
                spokenTexts,
            )

            // 同じ残り0周のタイヤ摩耗警告はラップ2のゲートで抑止されたが、履歴には記録されない。
            currentTime = 180_000L
            telemetryChannel.send(fakeTelemetryData(currentLap = 3, bestLapTimeMs = 90_000L))
            currentTime = 240_000L
            telemetryChannel.send(fakeTelemetryData(currentLap = 3, bestLapTimeMs = 90_000L))

            val expectedEvents =
                listOf<SpeechEvent>(
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "バーチャルエネルギー切れのため必ずピットイン",
                    ),
                    LmuWindowsPitTimingWarning(
                        0,
                        source = PitTimingSource.TyreWear,
                        resolvedText = "タイヤ交換へ",
                    ),
                )
            assertEquals(expectedEvents, spokenTexts)

            // 両ソースとも通過済みなので、次の周でも残り0周なら再度読み上げない。
            currentTime = 270_000L
            telemetryChannel.send(fakeTelemetryData(currentLap = 4, bestLapTimeMs = 90_000L))
            currentTime = 330_000L
            telemetryChannel.send(fakeTelemetryData(currentLap = 4, bestLapTimeMs = 90_000L))

            assertEquals(expectedEvents, spokenTexts)
        }

    @Test
    fun `ピットタイミングの読み上げでテレメトリログを保存する`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val virtualEnergyChannel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyreWearChannel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetryChannel,
                remainingVirtualEnergyChannel = virtualEnergyChannel,
                tyreWearChannel = tyreWearChannel,
                ttsEngine = tts,
                pitTimingVirtualEnergyLapsThreshold = 3,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )
            stubTelemetryLogSave(logs, createdAt = 150_000L, LmuWindowsReadoutItemKey.PitTiming.Root)

            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyreWearChannel.send(tyreWear())
            // 初回取得周を除外し、次の周回境界から計測する。
            telemetryChannel.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetryChannel.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            currentTime = 45_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.9))
            currentTime = 90_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.8))
            telemetryChannel.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            currentTime = 150_000L
            virtualEnergyChannel.send(remainingVirtualEnergy(remainingRatio = 0.05))

            assertEquals(1, logs.size)
            val log = logs.first()
            assertEquals(150_000L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.PitTiming.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(log.telemetryJson, """"telemetry":{"currentLapTimeMs":0""")
            assertContains(log.telemetryJson, """"virtualEnergy":{"remainingRatio":0.05""")
            assertContains(log.telemetryJson, """"tyreWear":{"wheels":{"FRONT_LEFT":1.0""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":150000""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }
}
