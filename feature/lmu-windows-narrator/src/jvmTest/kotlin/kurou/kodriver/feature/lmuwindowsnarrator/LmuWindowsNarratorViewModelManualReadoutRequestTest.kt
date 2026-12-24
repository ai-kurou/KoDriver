@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import androidx.lifecycle.viewModelScope
import io.mockk.Runs
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsManualReadoutText
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelManualReadoutRequestTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `手動依頼は最新残量を繰り返し読み上げ警告状態を変えない`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val events = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
                readoutTextOverride = {
                    events.add(it)
                    "現在値"
                },
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, 123L, LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root)

            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.2))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.2))

            assertEquals(
                listOf("バーチャルエネルギーは残り80%", "バーチャルエネルギーは残り20%", "バーチャルエネルギーは残り20%"),
                events.filterIsInstance<LmuWindowsManualReadoutText>().map { it.narratedText },
            )
            assertEquals(4, events.size)
            assertEquals(4, spoken.size)
            assertEquals(4, logs.size)
            assertEquals(123L, logs.last().createdAt)
            assertContains(logs[1].telemetryJson, "\"remainingRatio\":0.2")
            assertContains(logs[1].telemetryJson, "\"finalState\":")
            assertFalse(logs.last().telemetryJson.contains("remainingRatio"))
            assertContains(logs.last().telemetryJson, "\"observedAtMs\":123")
        }

    @Test
    fun `存在しないセットの手動依頼とホットキーは読み上げずログも保存しない`() =
        runTest(testDispatcher) {
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val presses = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                manualRequestChannel = requests,
                manualHotkeyChannel = presses,
                manualSets = listOf(ManualReadoutSet("empty")),
                currentTimeMs = { 123L },
                ttsEngine = mockTts(spoken),
            )
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "missing"))
            presses.send(ManualReadoutRequest(Simulator.LmuWindows, "missing"))

            assertEquals(emptyList(), spoken)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            coVerify(exactly = 0) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 123L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        narratedText = "読み上げる項目がありません",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.MANUAL,
                        telemetryJson = "",
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `項目なしセットのタブ依頼とホットキーはデータの有無に関係なく固定文言をキューへ追加してログを保存する`() =
        runTest(testDispatcher) {
            val key = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
            val expected = LmuWindowsManualReadoutText(key, "読み上げる項目がありません", "読み上げる項目がありません")
            val logs = mutableListOf<TelemetryLog>()
            stubTelemetryLogSave(logs, 5_001L, key)
            for (hasData in listOf(false, true)) {
                for (hotkey in listOf(false, true)) {
                    val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
                    val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
                    val presses = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
                    val spoken = mutableListOf<SpeechEvent>()
                    var fakeTime = 0L
                    createViewModel(
                        remainingVirtualEnergyChannel = energy,
                        manualRequestChannel = requests,
                        manualHotkeyChannel = presses,
                        manualSets =
                            listOf(
                                ManualReadoutSet(
                                    "set-1",
                                    emptyList(),
                                    mapOf(key.value to "編集された残量{percent}%"),
                                ),
                            ),
                        ttsEngine = mockTts(spoken),
                        queueEnabledOverrides = mapOf(key to false),
                        currentTimeMs = { fakeTime },
                    )
                    fakeTime = 5_001L
                    if (hasData) energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
                    val channel = if (hotkey) presses else requests
                    channel.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))

                    assertEquals(listOf<SpeechEvent>(expected), spoken)
                    val log = logs.last()
                    assertEquals("読み上げる項目がありません", log.narratedText)
                    assertEquals(NarrationOutcome.SPOKEN, log.narrationOutcome)
                    assertContains(log.telemetryJson, "\"state\":")
                    assertContains(log.telemetryJson, "\"settings\":")
                    assertContains(log.telemetryJson, "\"observedAtMs\":5001")
                    assertFalse(log.telemetryJson.contains("remainingRatio"))
                    assertFalse(log.telemetryJson.contains("debugReadout"))
                }
            }
            assertEquals(4, logs.size)
            verify(exactly = 4) { ttsEngine.speak(expected, queue = false, isManual = true) }
            verifyManualLogSaved(key, "読み上げる項目がありません", logs)
            verify(exactly = 4) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `未受信と鮮度切れのタブ依頼とセットホットキーはデータ無しをキューへ追加してログを保存する`() =
        runTest(testDispatcher) {
            val key = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
            val expected = LmuWindowsManualReadoutText(key, "バーチャルエネルギー残量はデータがありません", "バーチャルエネルギー残量はデータがありません")
            val logs = mutableListOf<TelemetryLog>()
            stubTelemetryLogSave(logs, 5_001L, key)
            for (stale in listOf(false, true)) {
                for (hotkey in listOf(false, true)) {
                    val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
                    val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
                    val presses = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
                    val spoken = mutableListOf<SpeechEvent>()
                    var fakeTime = 0L
                    createViewModel(
                        remainingVirtualEnergyChannel = energy,
                        manualRequestChannel = requests,
                        manualHotkeyChannel = presses,
                        ttsEngine = mockTts(spoken),
                        queueEnabledOverrides = mapOf(key to false),
                        currentTimeMs = { fakeTime },
                    )
                    if (stale) energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
                    fakeTime = 5_001L
                    val channel = if (hotkey) presses else requests
                    channel.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))

                    assertEquals(listOf<SpeechEvent>(expected), spoken)
                    val log = logs.last()
                    assertEquals("バーチャルエネルギー残量はデータがありません", log.narratedText)
                    assertEquals(NarrationOutcome.SPOKEN, log.narrationOutcome)
                    assertContains(log.telemetryJson, "\"state\":")
                    assertContains(log.telemetryJson, "\"settings\":")
                    assertContains(log.telemetryJson, "\"observedAtMs\":5001")
                    assertFalse(log.telemetryJson.contains("remainingRatio"))
                    assertFalse(log.telemetryJson.contains("debugReadout"))
                }
            }
            assertEquals(4, logs.size)
            verify(exactly = 4) { ttsEngine.speak(expected, queue = false, isManual = true) }
            verifyManualLogSaved(key, "バーチャルエネルギー残量はデータがありません", logs)
            verify(exactly = 4) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `残量スイッチが無効でも手動依頼は読み上げる`() =
        runTest(testDispatcher) {
            val disabledKeys =
                listOf(
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.WarningReadout,
                )
            for (disabledKey in disabledKeys) {
                val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
                val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
                val spoken = mutableListOf<SpeechEvent>()
                createViewModel(
                    remainingVirtualEnergyChannel = energy,
                    manualRequestChannel = requests,
                    ttsEngine = mockTts(spoken),
                    enabledOverrides = mapOf(disabledKey to false),
                )

                energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
                requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))

                assertEquals(1, spoken.size)
            }

            verify(exactly = 2) {
                ttsEngine.speak(
                    LmuWindowsManualReadoutText(
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        "バーチャルエネルギーは残り80%",
                        "バーチャルエネルギーは残り80%",
                    ),
                    queue = false,
                    isManual = true,
                )
            }
            verify(exactly = 2) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine)
        }

    @Test
    fun `他のシミュレーターでは手動依頼を無視する`() =
        runTest(testDispatcher) {
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                manualRequestChannel = requests,
                ttsEngine = mockTts(spoken),
                simulator = Simulator.Gt7Ps5,
            )

            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))

            assertEquals(emptyList(), spoken)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 0) {
                ttsEngine.speak(
                    LmuWindowsManualReadoutText(
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        "バーチャルエネルギーは残り80%",
                        "バーチャルエネルギーは残り80%",
                    ),
                    queue = false,
                )
            }
            confirmVerified(ttsEngine)
        }

    @Test
    fun `手動依頼はシミュレーター切り替え後の古い残量を読み上げない`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                selectedSimulatorFlow = selected,
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
            )

            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            selected.update { Simulator.Gt7Ps5 }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            selected.update { Simulator.LmuWindows }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            assertEquals(listOf("バーチャルエネルギー残量はデータがありません"), spoken.map { it.narratedText })

            energy.send(remainingVirtualEnergy(remainingRatio = 0.7))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            assertEquals(2, spoken.size)
        }

    @Test
    fun `キュー設定が無効でも手動依頼はキューへ追加してログを保存する`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val queued = mutableListOf<SpeechEvent>()
            val tts = mockTts(spoken)
            every { ttsEngine.speak(capture(queued), queue = false, isManual = true) } just Runs
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                manualSets =
                    listOf(
                        ManualReadoutSet(
                            "set-1",
                            listOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value),
                            mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value to "残量{percent}%"),
                        ),
                    ),
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
                queueEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to false),
                currentTimeMs = { 123L },
            )

            stubTelemetryLogSave(logs, 123L, LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root)

            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))

            assertEquals(emptyList(), spoken)
            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsManualReadoutText(
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        "残量80%",
                        resolvedText = "残量80%",
                    ),
                ),
                queued,
            )
            verify(exactly = 1) { ttsEngine.speak(queued.single(), queue = false, isManual = true) }
            val log = logs.single()
            assertEquals("残量80%", queued.single().narratedText)
            assertEquals("残量80%", log.narratedText)
            assertEquals(NarrationOutcome.SPOKEN, log.narrationOutcome)
            assertContains(log.telemetryJson, "\"observedAtMs\":123")
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 123L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        narratedText = queued.single().narratedText,
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.MANUAL,
                        telemetryJson = log.telemetryJson,
                    ),
                )
            }
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `自動読み上げとキュー設定が無効でも手動依頼は残りVE現在値をキューへ追加する`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val queued = mutableListOf<SpeechEvent>()
            val tts = mockTts(spoken)
            every { ttsEngine.speak(capture(queued), queue = false, isManual = true) } just Runs
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                manualSets =
                    listOf(
                        ManualReadoutSet(
                            "set-1",
                            listOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value),
                            mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value to "残量{percent}%"),
                        ),
                    ),
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to false),
                queueEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to false),
                currentTimeMs = { 123L },
            )

            stubTelemetryLogSave(logs, 123L, LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root)

            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))

            assertEquals(emptyList(), spoken)
            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsManualReadoutText(
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        "残量80%",
                        resolvedText = "残量80%",
                    ),
                ),
                queued,
            )
            verify(exactly = 1) { ttsEngine.speak(queued.single(), queue = false, isManual = true) }
            val log = logs.single()
            assertEquals("残量80%", queued.single().narratedText)
            assertEquals("残量80%", log.narratedText)
            assertEquals(NarrationOutcome.SPOKEN, log.narrationOutcome)
            assertContains(log.telemetryJson, "\"observedAtMs\":123")
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 123L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        narratedText = queued.single().narratedText,
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.MANUAL,
                        telemetryJson = log.telemetryJson,
                    ),
                )
            }
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `キュー設定が無効でもセットホットキーはキューへ追加してログを保存する`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val presses = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val queued = mutableListOf<SpeechEvent>()
            val tts = mockTts(spoken)
            every { ttsEngine.speak(capture(queued), queue = false, isManual = true) } just Runs
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualHotkeyChannel = presses,
                manualSets =
                    listOf(
                        ManualReadoutSet(
                            "set-1",
                            listOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value),
                            mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value to "残量{percent}%"),
                        ),
                    ),
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
                queueEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to false),
                currentTimeMs = { 123L },
            )

            stubTelemetryLogSave(logs, 123L, LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root)

            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            presses.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))

            assertEquals(emptyList(), spoken)
            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsManualReadoutText(
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        "残量80%",
                        resolvedText = "残量80%",
                    ),
                ),
                queued,
            )
            verify(exactly = 1) { ttsEngine.speak(queued.single(), queue = false, isManual = true) }
            val log = logs.single()
            assertEquals("残量80%", queued.single().narratedText)
            assertEquals("残量80%", log.narratedText)
            assertEquals(NarrationOutcome.SPOKEN, log.narrationOutcome)
            assertContains(log.telemetryJson, "\"observedAtMs\":123")
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 123L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        narratedText = queued.single().narratedText,
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.MANUAL,
                        telemetryJson = log.telemetryJson,
                    ),
                )
            }
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `別シミュレーター宛ての手動依頼はLMU選択中でも読み上げない`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                ttsEngine = mockTts(spoken),
            )
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            requests.send(ManualReadoutRequest(Simulator.Gt7Ps5, "set-1"))
            requests.send(ManualReadoutRequest(Simulator.AceWindows, "set-2"))

            assertEquals(emptyList(), spoken)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 0) {
                ttsEngine.speak(
                    LmuWindowsManualReadoutText(
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        "バーチャルエネルギーは残り80%",
                        "バーチャルエネルギーは残り80%",
                    ),
                    queue = false,
                )
            }
            confirmVerified(ttsEngine)
        }

    @Test
    fun `手動依頼は鮮度の上限までは残量を読み上げ上限を超えたらデータ無しを読み上げる`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            var fakeTime = 0L
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
                currentTimeMs = { fakeTime },
            )
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            fakeTime = 5_000L
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            assertEquals(1, spoken.size)
            fakeTime = 5_001L
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            assertEquals(2, spoken.size)
            assertEquals("バーチャルエネルギー残量はデータがありません", spoken.last().narratedText)
        }

    @Test
    fun `手動燃料は未受信と5秒超をデータ無しにし鮮度内は自動スイッチに関係なく読む`() =
        runTest(testDispatcher) {
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            var time = 0L
            createViewModel(
                telemetryChannel = fuel,
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("fuel", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "fuel")
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            requests.send(request)
            fuel.send(telemetryWithFuel(currentLiters = 43.0, capacityLiters = 100.0))
            requests.send(request)
            time = 5_000L
            requests.send(request)
            time = 5_001L
            requests.send(request)
            assertEquals(
                listOf("燃料残量はデータがありません", "燃料は残り43%", "燃料は残り43%", "燃料残量はデータがありません"),
                spoken.map { it.narratedText },
            )
            assertEquals(listOf(key, key, key, key), spoken.map { it.readoutItemKey })
        }

    @Test
    fun `timingの継続受信は古い燃料の手動鮮度を更新せず新しい燃料で回復する`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            var time = 0L
            createViewModel(
                telemetryChannel = telemetry,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("fuel", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                currentTimeMs = { time },
            )
            val original = telemetryWithFuel(currentLiters = 43.0, capacityLiters = 100.0)
            val received = original.copy(fuel = original.fuel.copy(receivedAtMs = 0L))
            val request = ManualReadoutRequest(Simulator.LmuWindows, "fuel")
            telemetry.send(received)
            time = 5_000L
            telemetry.send(received)
            requests.send(request)
            time = 5_001L
            telemetry.send(received)
            requests.send(request)
            telemetry.send(original.copy(fuel = original.fuel.copy(receivedAtMs = time)))
            requests.send(request)
            assertEquals(
                listOf("燃料は残り43%", "燃料残量はデータがありません", "燃料は残り43%"),
                spoken.map { it.narratedText },
            )
        }

    @Test
    fun `手動燃料は切り捨て前の割合を四捨五入して読む`() =
        runTest(testDispatcher) {
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            createViewModel(
                telemetryChannel = fuel,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("fuel", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                currentTimeMs = { 0L },
            )
            fuel.send(telemetryWithFuel(currentLiters = 42.6, capacityLiters = 100.0))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "fuel"))
            assertEquals(listOf("燃料は残り43%"), spoken.map { it.narratedText })
        }

    @Test
    fun `手動燃料はシミュレーター切り替えで古い値を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            createViewModel(
                telemetryChannel = fuel,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("fuel", listOf(key.value))),
                selectedSimulatorFlow = selected,
                enabledOverrides = mapOf(key to false),
                ttsEngine = mockTts(spoken),
            )
            fuel.send(telemetryWithFuel(currentLiters = 43.0, capacityLiters = 100.0))
            selected.update { Simulator.Gt7Ps5 }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "fuel"))
            selected.update { Simulator.LmuWindows }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "fuel"))
            assertEquals(listOf("燃料残量はデータがありません"), spoken.map { it.narratedText })
        }

    @Test
    fun `手動燃料を読んでも自動警告済み状態を変えず補給後は再び警告する`() =
        runTest(testDispatcher) {
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            createViewModel(
                telemetryChannel = fuel,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("fuel", listOf(key.value))),
                vehicleClass = LmuWindowsVehicleClassData.P3,
                enabledOverrides = mapOf(key to true, LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true),
                ttsEngine = mockTts(spoken),
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "fuel")
            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            requests.send(request)
            fuel.send(telemetryWithFuel(currentLiters = 9.0, capacityLiters = 100.0))
            assertEquals(
                listOf(resolvedFuelWarning.narratedText, "燃料は残り10%"),
                spoken.map { it.narratedText },
            )
            fuel.send(telemetryWithFuel(currentLiters = 80.0, capacityLiters = 100.0))
            requests.send(request)
            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            assertEquals(
                listOf(
                    resolvedFuelWarning.narratedText,
                    "燃料は残り10%",
                    "燃料は残り80%",
                    resolvedFuelWarning.narratedText,
                ),
                spoken.map { it.narratedText },
            )
        }

    @Test
    fun `手動温度を読んでも過熱警告済み状態と自動警告の前回温度を維持する`() =
        runTest(testDispatcher) {
            val temperature = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val key = LmuWindowsReadoutItemKey.BrakeTemperature.Root
            createViewModel(
                brakeTemperatureChannel = temperature,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("temperature", listOf(key.value))),
                enabledOverrides = mapOf(key to true),
                ttsEngine = mockTts(spoken),
            )
            stubTelemetryLogSave(logs, createdAt = 0L, key)
            temperature.send(brakeTemperature(fl = 850.0))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "temperature"))
            temperature.send(brakeTemperature(fl = 900.0))
            assertEquals(listOf("ブレーキ過熱 フロントレフト 850度", "フロントレフトのブレーキ温度は850℃"), spoken.map { it.narratedText })
            temperature.send(brakeTemperature(fl = 20.0))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "temperature"))
            temperature.send(brakeTemperature(fl = 850.0))
            assertEquals(
                listOf(
                    "ブレーキ過熱 フロントレフト 850度",
                    "フロントレフトのブレーキ温度は850℃",
                    "フロントレフトのブレーキ温度は20℃",
                    "ブレーキ過熱 フロントレフト 850度",
                ),
                spoken.map { it.narratedText },
            )
            assertContains(logs.last().telemetryJson, "\"previousBrakeTemperature\":{\"wheels\":{\"FRONT_LEFT\":20.0")
        }

    @Test
    fun `手動自己ベストを読んでも自動の更新判定と記録は変わらない`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.MyBestLap.Root
            createViewModel(
                telemetryChannel = telemetry,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("best", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to true),
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "best")
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 83_456L))
            requests.send(request)
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 82_345L))
            requests.send(request)
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 82_345L))
            assertEquals(
                listOf(
                    "自己ベストラップ 1分23秒456",
                    "自己ベストラップ更新 1分22秒345",
                    "自己ベストラップ 1分22秒345",
                ),
                spoken.map { it.narratedText },
            )
        }

    @Test
    fun `手動自己ベストは未受信とゼロ以下と5秒超をデータ無しにし自動スイッチを無視する`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.MyBestLap.Root
            var time = 0L
            createViewModel(
                telemetryChannel = telemetry,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("best", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false, LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled to false),
                queueEnabledOverrides = mapOf(key to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "best")
            requests.send(request)
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 83_456L))
            time = 5_000L
            requests.send(request)
            time = 5_001L
            requests.send(request)
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 0L))
            requests.send(request)
            telemetry.send(fakeTelemetryData(bestLapTimeMs = -1L))
            requests.send(request)
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 82_345L))
            requests.send(request)
            assertEquals(
                listOf(
                    "自己ベストラップはデータがありません",
                    "自己ベストラップ 1分23秒456",
                    "自己ベストラップはデータがありません",
                    "自己ベストラップはデータがありません",
                    "自己ベストラップはデータがありません",
                    "自己ベストラップ 1分22秒345",
                ),
                spoken.map { it.narratedText },
            )
            assertEquals(List(6) { key }, spoken.map { it.readoutItemKey })
            verify(exactly = 4) {
                ttsEngine.speak(
                    LmuWindowsManualReadoutText(key, "自己ベストラップはデータがありません", "自己ベストラップはデータがありません"),
                    queue = false,
                    isManual = true,
                )
            }
            listOf("自己ベストラップ 1分23秒456", "自己ベストラップ 1分22秒345").forEach { text ->
                verify(
                    exactly = 1,
                ) { ttsEngine.speak(LmuWindowsManualReadoutText(key, text, text), queue = false, isManual = true) }
            }
            verify(exactly = 6) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine)
        }

    @Test
    fun `タイヤ温度のみの手動セットはVEを読まず未受信と空輪と鮮度切れをデータ無しにする`() =
        runTest(testDispatcher) {
            val temperature = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.TyreTemperature.Root
            var time = 0L
            createViewModel(
                tyreTemperatureChannel = temperature,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("temperature", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "temperature")
            requests.send(request)
            temperature.send(tyreTemperature(fl = 70.0, fr = 90.5, rl = 85.0, rr = 80.0))
            time = 5_000L
            requests.send(request)
            time = 5_001L
            requests.send(request)
            temperature.send(LmuWindowsTyreCarcassTemperatureData(emptyMap()))
            requests.send(request)
            assertEquals(
                listOf("タイヤ温度はデータがありません", "フロントライトのタイヤ温度は91℃", "タイヤ温度はデータがありません", "タイヤ温度はデータがありません"),
                spoken.map { it.narratedText },
            )
            assertEquals(listOf(key, key, key, key), spoken.map { it.readoutItemKey })
            verify(exactly = 3) {
                ttsEngine.speak(
                    LmuWindowsManualReadoutText(key, "タイヤ温度はデータがありません", "タイヤ温度はデータがありません"),
                    queue = false,
                    isManual = true,
                )
            }
            verify(exactly = 1) {
                ttsEngine.speak(
                    LmuWindowsManualReadoutText(key, "フロントライトのタイヤ温度は91℃", "フロントライトのタイヤ温度は91℃"),
                    queue = false,
                    isManual = true,
                )
            }
            verify(exactly = 4) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine)
        }

    @Test
    fun `ブレーキ温度のみの手動セットはVEを読まず未受信と空輪と鮮度切れをデータ無しにする`() =
        runTest(testDispatcher) {
            val wear = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.BrakeTemperature.Root
            var time = 0L
            createViewModel(
                brakeTemperatureChannel = wear,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("brake", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "brake")
            requests.send(request)
            wear.send(brakeTemperature(fl = 300.0, fr = 500.5, rl = 450.0, rr = 400.0))
            time = 5_000L
            requests.send(request)
            time = 5_001L
            requests.send(request)
            wear.send(LmuWindowsBrakeTemperatureData(emptyMap()))
            requests.send(request)
            assertEquals(
                listOf(
                    "ブレーキ温度はデータがありません",
                    "フロントライトのブレーキ温度は501℃",
                    "ブレーキ温度はデータがありません",
                    "ブレーキ温度はデータがありません",
                ),
                spoken.map { it.narratedText },
            )
            assertEquals(listOf(key, key, key, key), spoken.map { it.readoutItemKey })
            verify(exactly = 3) {
                ttsEngine.speak(
                    LmuWindowsManualReadoutText(key, "ブレーキ温度はデータがありません", "ブレーキ温度はデータがありません"),
                    queue = false,
                    isManual = true,
                )
            }
            verify(exactly = 1) {
                ttsEngine.speak(
                    LmuWindowsManualReadoutText(key, "フロントライトのブレーキ温度は501℃", "フロントライトのブレーキ温度は501℃"),
                    queue = false,
                    isManual = true,
                )
            }
            verify(exactly = 4) { ttsEngine.currentReadoutItemKey }
            confirmVerified(ttsEngine)
        }

    @Test
    fun `手動自己ベストはシミュレーター切り替えで古い値を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.MyBestLap.Root
            createViewModel(
                telemetryChannel = telemetry,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("best", listOf(key.value))),
                selectedSimulatorFlow = selected,
                enabledOverrides = mapOf(key to false),
                ttsEngine = mockTts(spoken),
            )
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 83_456L))
            selected.update { Simulator.Gt7Ps5 }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "best"))
            selected.update { Simulator.LmuWindows }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "best"))
            assertEquals(listOf("自己ベストラップはデータがありません"), spoken.map { it.narratedText })
        }

    @Test
    fun `手動タイヤ温度はシミュレーター切り替えで古い値を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val temperature = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.TyreTemperature.Root
            createViewModel(
                tyreTemperatureChannel = temperature,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("temperature", listOf(key.value))),
                selectedSimulatorFlow = selected,
                enabledOverrides = mapOf(key to false),
                ttsEngine = mockTts(spoken),
            )
            temperature.send(tyreTemperature(fl = 90.0))
            selected.update { Simulator.Gt7Ps5 }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "temperature"))
            selected.update { Simulator.LmuWindows }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "temperature"))
            assertEquals(listOf("タイヤ温度はデータがありません"), spoken.map { it.narratedText })
        }

    @Test
    fun `手動タイヤ温度は非有限値を除外して最高値を読み有効値が無ければデータ無しにする`() =
        runTest(testDispatcher) {
            val temperature = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.TyreTemperature.Root
            createViewModel(
                tyreTemperatureChannel = temperature,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("temperature", listOf(key.value))),
                enabledOverrides = mapOf(key to false),
                ttsEngine = mockTts(spoken),
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "temperature")
            temperature.send(tyreTemperature(fl = Double.NaN, fr = 80.0, rl = Double.POSITIVE_INFINITY, rr = 70.0))
            requests.send(request)
            temperature.send(tyreTemperature(fl = Double.NaN, fr = Double.NaN, rl = Double.NaN, rr = Double.NaN))
            requests.send(request)
            assertEquals(listOf("フロントライトのタイヤ温度は80℃", "タイヤ温度はデータがありません"), spoken.map { it.narratedText })
        }

    @Test
    fun `手動ブレーキ温度は非有限値を除外して最高値を読み有効値が無ければデータ無しにする`() =
        runTest(testDispatcher) {
            val temperature = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.BrakeTemperature.Root
            createViewModel(
                brakeTemperatureChannel = temperature,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("brake", listOf(key.value))),
                enabledOverrides = mapOf(key to false),
                ttsEngine = mockTts(spoken),
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "brake")
            temperature.send(brakeTemperature(fl = Double.NaN, fr = 400.0, rl = Double.POSITIVE_INFINITY, rr = 300.0))
            requests.send(request)
            temperature.send(brakeTemperature(fl = Double.NaN, fr = Double.NaN, rl = Double.NaN, rr = Double.NaN))
            requests.send(request)
            assertEquals(listOf("フロントライトのブレーキ温度は400℃", "ブレーキ温度はデータがありません"), spoken.map { it.narratedText })
        }

    @Test
    fun `手動ブレーキ温度はシミュレーター切り替えで古い値を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val wear = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.BrakeTemperature.Root
            createViewModel(
                brakeTemperatureChannel = wear,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("brake", listOf(key.value))),
                selectedSimulatorFlow = selected,
                enabledOverrides = mapOf(key to false),
                ttsEngine = mockTts(spoken),
            )
            wear.send(brakeTemperature(fl = 500.0))
            selected.update { Simulator.Gt7Ps5 }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "brake"))
            selected.update { Simulator.LmuWindows }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "brake"))
            assertEquals(listOf("ブレーキ温度はデータがありません"), spoken.map { it.narratedText })
        }

    @Test
    fun `ブレーキのみの手動セットはVEを読まず未受信と空輪と鮮度切れをデータ無しにする`() =
        runTest(testDispatcher) {
            val wear = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.BrakeWear.Root
            var time = 0L
            createViewModel(
                brakeWearChannel = wear,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("brake", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "brake")
            requests.send(request)
            wear.send(brakeWearData(thickness = 0.035f))
            wear.send(brakeWearData(thickness = 0.03f))
            time = 5_000L
            requests.send(request)
            time = 5_001L
            requests.send(request)
            wear.send(LmuWindowsBrakeWearData(emptyMap()))
            requests.send(request)
            wear.send(null)
            requests.send(request)
            assertEquals(
                listOf(
                    "ブレーキ残量はデータがありません",
                    "フロントレフトのブレーキは残り50%",
                    "ブレーキ残量はデータがありません",
                    "ブレーキ残量はデータがありません",
                    "ブレーキ残量はデータがありません",
                ),
                spoken.map { it.narratedText },
            )
            assertEquals(listOf(key, key, key, key, key), spoken.map { it.readoutItemKey })
        }

    @Test
    fun `ブレーキ残量のnull受信は鮮度内の手動読み上げ用の最新値も消去する`() =
        runTest(testDispatcher) {
            val wear = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.BrakeWear.Root
            val viewModel =
                createViewModel(
                    brakeWearChannel = wear,
                    manualRequestChannel = requests,
                    manualSets = listOf(ManualReadoutSet("brake", listOf(key.value))),
                    ttsEngine = mockTts(spoken),
                    enabledOverrides = mapOf(key to false),
                    currentTimeMs = { 123L },
                )
            try {
                val request = ManualReadoutRequest(Simulator.LmuWindows, "brake")
                wear.send(brakeWearData(thickness = 0.035f))
                wear.send(brakeWearData(thickness = 0.03f))
                requests.send(request)
                wear.send(null)
                requests.send(request)

                assertEquals(listOf("フロントレフトのブレーキは残り50%", "ブレーキ残量はデータがありません"), spoken.map { it.narratedText })
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `手動ブレーキ残量はシミュレーター切り替えで古い値を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val wear = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.BrakeWear.Root
            createViewModel(
                brakeWearChannel = wear,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("brake", listOf(key.value))),
                selectedSimulatorFlow = selected,
                enabledOverrides = mapOf(key to false),
                ttsEngine = mockTts(spoken),
            )
            wear.send(brakeWearData(thickness = 0.036f))
            selected.update { Simulator.Gt7Ps5 }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "brake"))
            selected.update { Simulator.LmuWindows }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "brake"))
            assertEquals(listOf("ブレーキ残量はデータがありません"), spoken.map { it.narratedText })
        }

    @Test
    fun `タイヤのみの手動セットはVEを読まず未受信と空輪と鮮度切れをデータ無しにする`() =
        runTest(testDispatcher) {
            val wear = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.TyreWear.Root
            var time = 0L
            createViewModel(
                tyreWearChannel = wear,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("tyre", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "tyre")
            requests.send(request)
            wear.send(tyreWear(fl = 0.424))
            time = 5_000L
            requests.send(request)
            time = 5_001L
            requests.send(request)
            wear.send(LmuWindowsTyreWearData(emptyMap()))
            requests.send(request)
            assertEquals(
                listOf("タイヤ摩耗はデータがありません", "フロントレフトのタイヤは残り42%", "タイヤ摩耗はデータがありません", "タイヤ摩耗はデータがありません"),
                spoken.map { it.narratedText },
            )
            assertEquals(listOf(key, key, key, key), spoken.map { it.readoutItemKey })
        }

    @Test
    fun `手動タイヤ摩耗はシミュレーター切り替えで古い値を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val wear = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.TyreWear.Root
            createViewModel(
                tyreWearChannel = wear,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("tyre", listOf(key.value))),
                selectedSimulatorFlow = selected,
                enabledOverrides = mapOf(key to false),
                ttsEngine = mockTts(spoken),
            )
            wear.send(tyreWear(fl = 0.7))
            selected.update { Simulator.Gt7Ps5 }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "tyre"))
            selected.update { Simulator.LmuWindows }
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "tyre"))
            assertEquals(listOf("タイヤ摩耗はデータがありません"), spoken.map { it.narratedText })
        }

    @Test
    fun `手動セットは保存した項目順と文言で一イベントをキューへ追加する`() =
        runTest(testDispatcher) {
            val wear = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val tyreKey = LmuWindowsReadoutItemKey.TyreWear.Root
            val energyKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
            createViewModel(
                tyreWearChannel = wear,
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                manualSets =
                    listOf(
                        ManualReadoutSet(
                            "ordered",
                            listOf(tyreKey.value, energyKey.value),
                            itemTexts = mapOf(tyreKey.value to "タイヤ{percent}%", energyKey.value to "VE{percent}%"),
                        ),
                    ),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(tyreKey to false, energyKey to false),
            )
            wear.send(tyreWear(fl = 0.7))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "ordered"))
            assertEquals(listOf(tyreKey), spoken.map { it.readoutItemKey })
            assertEquals(listOf("タイヤ70%、VE80%"), spoken.map { it.narratedText })
        }

    @Test
    fun `手動依頼はセットごとの文言を使い空白文言は読み上げない`() =
        runTest(testDispatcher) {
            val key = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualRequestChannel = requests,
                manualSets =
                    listOf(
                        ManualReadoutSet("custom", listOf(key), mapOf(key to "残り{percent}%、{unknown}")),
                        ManualReadoutSet("default", listOf(key)),
                        ManualReadoutSet("empty", listOf(key), mapOf(key to "")),
                        ManualReadoutSet("blank", listOf(key), mapOf(key to "  ")),
                    ),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, 123L, LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root)
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "custom"))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "default"))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "empty"))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "blank"))
            assertEquals(
                listOf("残り80%、{unknown}", "バーチャルエネルギーは残り80%"),
                spoken.map { it.narratedText },
            )
            assertEquals(4, logs.size)
            assertEquals(
                listOf("残り80%、{unknown}", "バーチャルエネルギーは残り80%", "", ""),
                logs.map { it.narratedText },
            )
            assertEquals(
                listOf(NarrationOutcome.SKIPPED, NarrationOutcome.SKIPPED),
                logs.slice(2..3).map { it.narrationOutcome },
            )
        }

    @Test
    fun `セットホットキーはLMUのセットだけ読み上げる`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val presses = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val events = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualHotkeyChannel = presses,
                ttsEngine = mockTts(spoken),
                readoutTextOverride = {
                    events.add(it)
                    "現在値"
                },
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, 123L, LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root)
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            presses.send(ManualReadoutRequest(Simulator.Gt7Ps5, "set-1"))
            presses.send(ManualReadoutRequest(Simulator.AceWindows, "set-1"))
            testScheduler.runCurrent()
            assertEquals(emptyList(), spoken)
            presses.send(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
            testScheduler.runCurrent()
            assertEquals(
                "バーチャルエネルギーは残り80%",
                events.filterIsInstance<LmuWindowsManualReadoutText>().single().narratedText,
            )
            assertEquals(1, spoken.size)
            assertEquals(1, logs.size)
        }

    private fun verifyManualLogSaved(
        key: ReadoutItemKey,
        narratedText: String,
        logs: List<TelemetryLog>,
    ) {
        coVerify(exactly = 4) {
            telemetryLogRepository.saveTelemetryLog(
                match { log ->
                    val expected =
                        NewTelemetryLog(
                            createdAt = 5_001L,
                            simulator = Simulator.LmuWindows,
                            readoutItemKey = key,
                            narratedText = narratedText,
                            narrationOutcome = NarrationOutcome.SPOKEN,
                            narrationSource = NarrationSource.MANUAL,
                            telemetryJson = log.telemetryJson,
                        )
                    log == expected && logs.any { it.telemetryJson == log.telemetryJson }
                },
            )
        }
    }
}
