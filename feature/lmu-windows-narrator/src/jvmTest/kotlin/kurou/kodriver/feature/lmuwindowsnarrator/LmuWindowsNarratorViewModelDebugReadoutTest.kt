@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import androidx.lifecycle.viewModelScope
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelDebugReadoutTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `デバッグ要求は未受信かつ項目無効でも読み上げ他シミュレーターと空白は読み上げない`() =
        runTest(testDispatcher) {
            val key = ReadoutItemKey.topLevelEntriesOf(Simulator.LmuWindows).first()
            val request = DebugReadoutRequest(Simulator.LmuWindows, key, "入力 {laps}")
            val spokenJson = slot<String>()
            val skippedJson = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(DebugReadoutText(key, request.text), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123L,
                                Simulator.LmuWindows,
                                key,
                                request.text,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                spokenJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123L,
                                Simulator.LmuWindows,
                                key,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                skippedJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val viewModel =
                createViewModel(
                    ttsEngine = ttsEngine,
                    enabledOverrides = mapOf(key to false),
                    currentTimeMs = { 123L },
                )
            try {
                Simulator.entries.filter { it != Simulator.LmuWindows }.forEach { simulator ->
                    debugRequests.emit(request.copy(simulator = simulator))
                }
                debugRequests.emit(request)
                debugRequests.emit(request.copy(text = " \n\t "))
                val json = Json.parseToJsonElement(spokenJson.captured).jsonObject
                assertEquals("true", json.getValue("debugReadout").jsonPrimitive.content)
                assertEquals("123", json.getValue("observedAtMs").jsonPrimitive.content)
                assertEquals(true, json.containsKey("state"))
                assertEquals(true, json.containsKey("settings"))
                assertEquals(setOf("state", "settings", "observedAtMs", "debugReadout"), json.keys)
                assertEquals(spokenJson.captured, skippedJson.captured)
                verify(exactly = 1) { debugRequestRepository.observeRequests() }
                verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 1) { ttsEngine.speak(DebugReadoutText(key, request.text), false) }
                verify(exactly = 0) { ttsEngine.speak(DebugReadoutText(key, " \n\t "), false) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            123L,
                            Simulator.LmuWindows,
                            key,
                            request.text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.AUTO,
                            spokenJson.captured,
                        ),
                    )
                }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            123L,
                            Simulator.LmuWindows,
                            key,
                            "",
                            NarrationOutcome.SKIPPED,
                            NarrationSource.AUTO,
                            skippedJson.captured,
                        ),
                    )
                }
                confirmVerified(debugRequestRepository, ttsEngine, telemetryLogRepository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }
}
