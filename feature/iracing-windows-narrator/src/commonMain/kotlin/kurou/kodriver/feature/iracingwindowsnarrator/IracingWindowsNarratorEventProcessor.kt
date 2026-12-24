package kurou.kodriver.feature.iracingwindowsnarrator

import kurou.kodriver.core.narrator.SpeakOutcomes
import kurou.kodriver.core.narrator.runCatchingNarratorError
import kurou.kodriver.core.narrator.runCatchingTelemetryLogSave
import kurou.kodriver.core.narrator.speakWithOutcome
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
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
                    speakWithPriority(event.withResolvedText(text), autoReadoutOrder, queueEnabledStates)
                }
            runCatchingTelemetryLogSave {
                saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = observedAtMs,
                        narrationOutcome = outcome,
                        narrationSource = NarrationSource.AUTO,
                        simulator = Simulator.IracingWindows,
                        readoutItemKey = event.readoutItemKey,
                        narratedText = text.orEmpty(),
                        telemetryJson = telemetryJson(),
                    ),
                )
            }
        }
    }

    /**
     * 読み上げの処理結果を返す。キュー追加・通常再生・割り込み再生・優先度負けによる読み上げなしの4種を
     * 区別し、テレメトリログの narrationOutcome として保存される。
     */
    private fun speakWithPriority(
        event: SpeechEvent,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
    ): NarrationOutcome =
        speakWithOutcome(
            eventKey = event.readoutItemKey,
            currentKey = { ttsEngine.currentReadoutItemKey },
            autoReadoutOrder = autoReadoutOrder,
            queueEnabled = queueEnabledStates[event.readoutItemKey] == true,
            speak = { queue -> ttsEngine.speak(event, queue, isManual = false, playStartSound = true) },
            outcomes =
                SpeakOutcomes(
                    skipped = NarrationOutcome.SKIPPED,
                    queued = NarrationOutcome.QUEUED,
                    interrupted = NarrationOutcome.INTERRUPTED,
                    spoken = NarrationOutcome.SPOKEN,
                ),
            isManual = false,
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

    private fun vehicleApproachTelemetryLogJson(
        current: IracingWindowsVehicleApproachData,
        observedAtMs: Long,
    ): String =
        "{\"carLeftRight\":\"${current.carLeftRight.name}\",\"isOnTrack\":${current.isOnTrack}," +
            "\"observedAtMs\":$observedAtMs}"
}
