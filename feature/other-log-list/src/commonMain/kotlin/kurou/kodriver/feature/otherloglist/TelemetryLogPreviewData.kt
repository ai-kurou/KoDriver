package kurou.kodriver.feature.otherloglist

import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary

private val previewAceWindowsTelemetryLogs: List<TelemetryLogSummary> =
    listOf(
        TelemetryLogSummary(
            id = 3,
            createdAt = 1_840_000,
            simulator = Simulator.AceWindows,
            readoutItemKey = AceWindowsReadoutItemKey.RemainingFuel.Root,
            narratedText = "燃料残量警告",
            narrationOutcome = NarrationOutcome.QUEUED,
            narrationSource = NarrationSource.MANUAL,
        ),
    )

private val previewLmuWindowsTelemetryLogs: List<TelemetryLogSummary> =
    listOf(
        TelemetryLogSummary(
            id = 2,
            createdAt = 1_820_000,
            simulator = Simulator.LmuWindows,
            readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
            narratedText = "イエローフラッグ",
            narrationOutcome = NarrationOutcome.INTERRUPTED,
            narrationSource = NarrationSource.AUTO,
        ),
        TelemetryLogSummary(
            id = 4,
            createdAt = 1_810_000,
            simulator = Simulator.LmuWindows,
            readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
            narratedText = "カーレフト",
            narrationOutcome = NarrationOutcome.SKIPPED,
            narrationSource = NarrationSource.AUTO,
        ),
    )

private val previewGt7Ps5TelemetryLogs: List<TelemetryLogSummary> =
    listOf(
        TelemetryLogSummary(
            id = 1,
            createdAt = 1_800_000,
            simulator = Simulator.Gt7Ps5,
            readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
            narratedText = "燃料は残り約3周",
            narrationOutcome = NarrationOutcome.SPOKEN,
            narrationSource = NarrationSource.AUTO,
        ),
    )

internal val previewOtherLogListUiState =
    OtherLogListUiState(
        logs =
            (previewAceWindowsTelemetryLogs + previewLmuWindowsTelemetryLogs + previewGt7Ps5TelemetryLogs)
                .sortedByDescending { it.createdAt },
    )
