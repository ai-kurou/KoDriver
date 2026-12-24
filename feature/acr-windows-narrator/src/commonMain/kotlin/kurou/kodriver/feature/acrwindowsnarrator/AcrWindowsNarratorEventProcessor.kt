package kurou.kodriver.feature.acrwindowsnarrator

import kotlinx.serialization.encodeToString
import kurou.kodriver.core.narrator.SpeakOutcomes
import kurou.kodriver.core.narrator.TelemetryLogJsonAllowingSpecialFloatingPoint
import kurou.kodriver.core.narrator.TelemetryLogJsonCurrentField
import kurou.kodriver.core.narrator.TelemetryLogJsonPreviousField
import kurou.kodriver.core.narrator.buildTelemetryLogJson
import kurou.kodriver.core.narrator.runCatchingNarratorError
import kurou.kodriver.core.narrator.runCatchingTelemetryLogSave
import kurou.kodriver.core.narrator.speakWithOutcome
import kurou.kodriver.core.narrator.toRawTelemetryLogJson
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutDecision
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutSettings
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorState
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.engine.AcrWindowsSpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase

/** 1回分の判定の入力と結果。 */
internal data class AcrWindowsReadoutRun(
    val state: AcrWindowsNarratorState,
    val settings: AcrWindowsNarratorReadoutSettings,
    val decision: AcrWindowsNarratorReadoutDecision,
    val observedAtMs: Long,
)

/** 本文の確定・優先度つき再生・ログ保存を行う。 */
internal class AcrWindowsNarratorEventProcessor(
    private val ttsEngine: TextToSpeechEngine,
    private val saveTelemetryLog: SaveTelemetryLogUseCase,
    private val readoutText: suspend (AcrWindowsSpeechEvent) -> String?,
) {
    private var previousVehicle: AcrWindowsVehicleData? = null
    private var previousStageProgress: AcrWindowsStageProgressData? = null

    suspend fun processVehicle(
        vehicle: AcrWindowsVehicleData,
        run: AcrWindowsReadoutRun,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
    ) {
        val previous = previousVehicle
        run.decision.events.forEach { event ->
            // 文言解決に失敗したイベントだけをスキップし、ログ保存は継続する。
            val text = runCatchingNarratorError { readoutText(event) }?.takeIf { it.isNotBlank() }
            val outcome =
                if (text == null) {
                    NarrationOutcome.SKIPPED
                } else {
                    speak(event.withResolvedText(text) as AcrWindowsSpeechEvent, autoReadoutOrder, queueEnabledStates)
                }
            runCatchingTelemetryLogSave {
                saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = run.observedAtMs,
                        narrationOutcome = outcome,
                        narrationSource = NarrationSource.AUTO,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = event.readoutItemKey,
                        narratedText = text.orEmpty(),
                        telemetryJson = telemetryJson(previous, vehicle, run),
                    ),
                )
            }
        }
        previousVehicle = vehicle
    }

    /** ACR から離れたとき、前回のステージ進捗を破棄する。 */
    fun resetStageProgress() {
        previousStageProgress = null
    }

    /** ステージ進捗から決まったイベントを再生してログに保存する。 */
    suspend fun processStageProgress(
        progress: AcrWindowsStageProgressData,
        run: AcrWindowsReadoutRun,
        autoReadoutOrder: List<ReadoutItemKey>,
        queueEnabledStates: Map<ReadoutItemKey, Boolean>,
    ) {
        val previous = previousStageProgress
        run.decision.events.forEach { event ->
            val text = runCatchingNarratorError { readoutText(event) }?.takeIf { it.isNotBlank() }
            val outcome =
                if (text == null) {
                    NarrationOutcome.SKIPPED
                } else {
                    speak(event.withResolvedText(text) as AcrWindowsSpeechEvent, autoReadoutOrder, queueEnabledStates)
                }
            runCatchingTelemetryLogSave {
                saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = run.observedAtMs,
                        narrationOutcome = outcome,
                        narrationSource = NarrationSource.AUTO,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = event.readoutItemKey,
                        narratedText = text.orEmpty(),
                        telemetryJson = stageProgressTelemetryJson(previous, progress, run),
                    ),
                )
            }
        }
        previousStageProgress = progress
    }

    /** 手動読み上げを手動優先で再生してログに保存する。読み上げに至れば true。 */
    suspend fun processManualReadout(
        event: AcrWindowsManualReadoutText,
        vehicle: AcrWindowsVehicleData?,
        stageProgress: AcrWindowsStageProgressData?,
        observedAtMs: Long,
        playStartSound: Boolean,
        narrationSource: NarrationSource = NarrationSource.MANUAL,
    ): Boolean {
        val text = runCatchingNarratorError { readoutText(event) }?.takeIf { it.isNotBlank() }
        val outcome =
            if (text == null) {
                NarrationOutcome.SKIPPED
            } else {
                speak(
                    event.withResolvedText(text),
                    autoReadoutOrder = emptyList(),
                    queueEnabledStates = emptyMap(),
                    isManual = true,
                    playStartSound = playStartSound,
                )
            }
        runCatchingTelemetryLogSave {
            saveTelemetryLog(
                NewTelemetryLog(
                    createdAt = observedAtMs,
                    narrationOutcome = outcome,
                    narrationSource = narrationSource,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = event.readoutItemKey,
                    narratedText = text.orEmpty(),
                    telemetryJson = manualTelemetryJson(vehicle, stageProgress, observedAtMs),
                ),
            )
        }
        return outcome != NarrationOutcome.SKIPPED
    }

    private fun manualTelemetryJson(
        vehicle: AcrWindowsVehicleData?,
        stageProgress: AcrWindowsStageProgressData?,
        observedAtMs: Long,
    ): String {
        val vehicleJson = vehicle?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) }
        val stageProgressJson = stageProgress?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) }
        return """{"vehicle":$vehicleJson,"stageProgress":$stageProgressJson,"observedAtMs":$observedAtMs}"""
    }

    private fun speak(
        event: AcrWindowsSpeechEvent,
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

    /** 判定入力は判定ロジックと同じ型をそのままシリアライズし、記録漏れを防ぐ。 */
    private fun telemetryJson(
        previous: AcrWindowsVehicleData?,
        current: AcrWindowsVehicleData,
        run: AcrWindowsReadoutRun,
    ): String =
        buildTelemetryLogJson(
            stateJson = run.state.toRawTelemetryLogJson(),
            previous =
                TelemetryLogJsonPreviousField(
                    name = "previousVehicle",
                    json = previous?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) },
                ),
            current =
                TelemetryLogJsonCurrentField(
                    name = "vehicle",
                    json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
                ),
            settingsJson = run.settings.toRawTelemetryLogJson(),
            observedAtMs = run.observedAtMs,
            finalStateJson = run.decision.state.toRawTelemetryLogJson(),
        )

    private fun stageProgressTelemetryJson(
        previous: AcrWindowsStageProgressData?,
        current: AcrWindowsStageProgressData,
        run: AcrWindowsReadoutRun,
    ): String =
        buildTelemetryLogJson(
            stateJson = run.state.toRawTelemetryLogJson(),
            previous =
                TelemetryLogJsonPreviousField(
                    name = "previousStageProgress",
                    json = previous?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) },
                ),
            current =
                TelemetryLogJsonCurrentField(
                    name = "stageProgress",
                    json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
                ),
            settingsJson = run.settings.toRawTelemetryLogJson(),
            observedAtMs = run.observedAtMs,
            finalStateJson = run.decision.state.toRawTelemetryLogJson(),
        )
}
