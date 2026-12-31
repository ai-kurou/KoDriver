package kurou.kodriver.feature.iracingwindowsnarrator

import kurou.kodriver.core.narrator.SpeakOutcomes
import kurou.kodriver.core.narrator.runCatchingNarratorError
import kurou.kodriver.core.narrator.runCatchingTelemetryLogSave
import kurou.kodriver.core.narrator.speakWithOutcome
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.IracingWindowsManualReadoutText
import kurou.kodriver.domain.engine.IracingWindowsVehicleApproachSpeechEvent
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentCountData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachData
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase

/** 判定済みの iRacing 読み上げイベントを、優先度つきで再生しテレメトリログへ保存する。 */
internal class IracingWindowsNarratorEventProcessor(
    private val ttsEngine: TextToSpeechEngine,
    private val saveTelemetryLog: SaveTelemetryLogUseCase,
    private val readoutText: suspend (SpeechEvent) -> String?,
) {
    suspend fun processFlag(
        previous: IracingWindowsFlagData?,
        current: IracingWindowsFlagData,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            flagTelemetryLogJson(previous, current, observedAtMs)
        }
    }

    suspend fun processEngineWarning(
        previous: IracingWindowsEngineWarningData?,
        current: IracingWindowsEngineWarningData,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            engineWarningTelemetryLogJson(previous, current, observedAtMs)
        }
    }

    suspend fun processIncidentPoint(
        current: IracingWindowsIncidentCountData,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            "{\"myIncidentCount\":${current.myIncidentCount}," +
                "\"driverIncidentCount\":${current.driverIncidentCount}," +
                "\"teamIncidentCount\":${current.teamIncidentCount},\"observedAtMs\":$observedAtMs}"
        }
    }

    suspend fun processVehicleApproach(
        current: IracingWindowsVehicleApproachData,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            vehicleApproachTelemetryLogJson(current, observedAtMs)
        }
    }

    suspend fun processMyBestLap(
        current: IracingWindowsTelemetryData,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            "{\"bestLapTimeSeconds\":${current.bestLapTimeSeconds},\"lap\":${current.lap}," +
                "\"observedAtMs\":$observedAtMs}"
        }
    }

    suspend fun processRemainingFuel(
        current: IracingWindowsTelemetryData,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            "{\"fuelLevelPercent\":${current.fuelLevelPercent},\"observedAtMs\":$observedAtMs}"
        }
    }

    suspend fun processRemainingFuelLaps(
        current: IracingWindowsTelemetryData,
        consumptionLiters: Float?,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            "{\"fuelLevelLiters\":${current.fuelLevelLiters},\"consumptionLiters\":$consumptionLiters," +
                "\"lap\":${current.lap},\"observedAtMs\":$observedAtMs}"
        }
    }

    suspend fun processFfbClipping(
        current: IracingWindowsTelemetryData,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            "{\"steeringWheelPctTorque\":${current.steeringWheelPctTorque},\"observedAtMs\":$observedAtMs}"
        }
    }

    suspend fun processPitLimiter(
        current: IracingWindowsPitLimiterData,
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ) {
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            "{\"onPitRoad\":${current.onPitRoad},\"isLimiterActive\":${current.isLimiterActive}," +
                "\"speedMetersPerSecond\":${current.speedMetersPerSecond},\"observedAtMs\":$observedAtMs}"
        }
    }

    suspend fun processDebugReadout(
        request: DebugReadoutRequest,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        current: IracingWindowsTelemetryData?,
        observedAtMs: Long,
    ) {
        val events = listOf(DebugReadoutText(request.readoutItemKey, request.text))
        process(events, autoReadoutOrder, queueEnabledStates, observedAtMs) {
            "{\"bestLapTimeSeconds\":${current?.bestLapTimeSeconds}," +
                "\"fuelLevelPercent\":${current?.fuelLevelPercent}," +
                "\"observedAtMs\":$observedAtMs,\"debugReadout\":true}"
        }
    }

    suspend fun processManualReadout(
        event: IracingWindowsManualReadoutText,
        current: IracingWindowsTelemetryData?,
        observedAtMs: Long,
        playStartSound: Boolean,
        narrationSource: NarrationSource = NarrationSource.MANUAL,
    ): Boolean {
        val text = runCatchingNarratorError { readoutText(event) }?.takeIf { it.isNotBlank() }
        val outcome =
            if (text == null) {
                NarrationOutcome.SKIPPED
            } else {
                speakWithPriority(
                    event.withResolvedText(text),
                    emptyList(),
                    emptyMap(),
                    isManual = true,
                    playStartSound = playStartSound,
                )
            }
        saveLog(event, outcome, narrationSource, text, observedAtMs) {
            "{\"bestLapTimeSeconds\":${current?.bestLapTimeSeconds}," +
                "\"fuelLevelPercent\":${current?.fuelLevelPercent},\"observedAtMs\":$observedAtMs}"
        }
        return outcome != NarrationOutcome.SKIPPED
    }

    private suspend fun process(
        events: List<ReadoutTextEvent>,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
        telemetryJson: () -> String,
    ) {
        events.forEach { event ->
            val text = runCatchingNarratorError { readoutText(event) }?.takeIf { it.isNotBlank() }
            val outcome =
                if (text == null) {
                    NarrationOutcome.SKIPPED
                } else {
                    val resolved = event.withResolvedText(text)
                    if (interruptsCurrentApproach(event, queueEnabledStates)) {
                        ttsEngine.speak(resolved, queue = false, isManual = false, playStartSound = true)
                        NarrationOutcome.INTERRUPTED
                    } else {
                        speakWithPriority(resolved, autoReadoutOrder, queueEnabledStates)
                    }
                }
            saveLog(event, outcome, NarrationSource.AUTO, text, observedAtMs, telemetryJson)
        }
    }

    private suspend fun saveLog(
        event: ReadoutTextEvent,
        outcome: NarrationOutcome,
        narrationSource: NarrationSource,
        text: String?,
        observedAtMs: Long,
        telemetryJson: () -> String,
    ) {
        runCatchingTelemetryLogSave {
            saveTelemetryLog(
                NewTelemetryLog(
                    createdAt = observedAtMs,
                    narrationOutcome = outcome,
                    narrationSource = narrationSource,
                    simulator = Simulator.IracingWindows,
                    readoutItemKey = event.readoutItemKey,
                    narratedText = text.orEmpty(),
                    telemetryJson = telemetryJson(),
                ),
            )
        }
    }

    /**
     * 車両接近の読み上げ（接近・継続）は、再生中の車両接近の読み上げより新しい状況を伝えるため、同じ優先度でも割り込む。
     * 読み上げずに捨てると、判定側は読み上げ済みとして扱うので二度と読まれない。
     * 手動の再生中とキュー再生が有効な場合は通常の優先度判定に従う。
     */
    private fun interruptsCurrentApproach(
        event: ReadoutTextEvent,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
    ): Boolean =
        event is IracingWindowsVehicleApproachSpeechEvent &&
            queueEnabledStates[event.readoutItemKey] != true &&
            ttsEngine.currentReadoutItemKey == event.readoutItemKey &&
            !ttsEngine.currentIsManual

    /**
     * 読み上げの処理結果を返す。キュー追加・通常再生・割り込み再生・優先度負けによる読み上げなしの4種を
     * 区別し、テレメトリログの narrationOutcome として保存される。
     */
    private fun speakWithPriority(
        event: SpeechEvent,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
        isManual: Boolean = false,
        playStartSound: Boolean = true,
    ): NarrationOutcome =
        speakWithOutcome(
            eventKey = event.readoutItemKey,
            currentKey = { ttsEngine.currentReadoutItemKey },
            autoReadoutOrder = autoReadoutOrder,
            queueEnabled = queueEnabledStates[event.readoutItemKey] == true,
            speak = { queue -> ttsEngine.speak(event, queue, isManual, playStartSound) },
            outcomes =
                SpeakOutcomes(
                    skipped = NarrationOutcome.SKIPPED,
                    queued = NarrationOutcome.QUEUED,
                    interrupted = NarrationOutcome.INTERRUPTED,
                    spoken = NarrationOutcome.SPOKEN,
                ),
            isManual = isManual,
            currentIsManual = { ttsEngine.currentIsManual },
        )

    private fun flagTelemetryLogJson(
        previous: IracingWindowsFlagData?,
        current: IracingWindowsFlagData,
        observedAtMs: Long,
    ): String {
        fun IracingWindowsFlagData?.json() =
            this?.activeFlags?.joinToString(",", "[", "]") { "\"${it.name}\"" } ?: "null"
        return """{"previousFlags":${previous.json()},"currentFlags":${current.json()},"observedAtMs":$observedAtMs}"""
    }

    private fun engineWarningTelemetryLogJson(
        previous: IracingWindowsEngineWarningData?,
        current: IracingWindowsEngineWarningData,
        observedAtMs: Long,
    ): String {
        fun IracingWindowsEngineWarningData?.json() =
            this?.activeWarnings?.joinToString(",", "[", "]") { "\"${it.name}\"" } ?: "null"
        return "{\"previousWarnings\":${previous.json()},\"currentWarnings\":${current.json()}," +
            "\"observedAtMs\":$observedAtMs}"
    }

    private fun vehicleApproachTelemetryLogJson(
        current: IracingWindowsVehicleApproachData,
        observedAtMs: Long,
    ): String =
        "{\"carLeftRight\":\"${current.carLeftRight.name}\",\"isOnTrack\":${current.isOnTrack}," +
            "\"sessionState\":\"${current.sessionState.name}\",\"observedAtMs\":$observedAtMs}"
}
