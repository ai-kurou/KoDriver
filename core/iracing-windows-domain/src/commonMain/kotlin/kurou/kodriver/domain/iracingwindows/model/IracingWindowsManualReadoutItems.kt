package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LapEstimateNote
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.domain.model.ManualReadoutItemDefinition
import kurou.kodriver.domain.model.ManualReadoutValueKind
import kurou.kodriver.domain.model.manualReadoutItemDefinitionMapOf
import kurou.kodriver.domain.model.manualReadoutItemDefinitionOf

private const val PREVIEW_BEST_LAP_TIME_MS = 83456
private const val PREVIEW_REMAINING_FUEL_PERCENT = 50
private const val PREVIEW_INCIDENT_POINTS = 4
private const val PREVIEW_REMAINING_FUEL_LAPS = 3
private const val PREVIEW_FFB_OUTPUT_PERCENT = 100
private val PREVIEW_ENGINE_WARNINGS =
    setOf(IracingWindowsEngineWarningType.WATER_TEMPERATURE, IracingWindowsEngineWarningType.OIL_PRESSURE)

internal val iracingWindowsManualReadoutItemDefinitions: Map<String, ManualReadoutItemDefinition> =
    manualReadoutItemDefinitionMapOf(
        manualReadoutItemDefinitionOf(
            IracingWindowsReadoutItemKey.RemainingFuel.Root,
            ManualReadoutItemCategory.FUEL,
            ManualReadoutValueKind.PERCENT,
            "燃料残量",
            IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_TEXT_DEFAULT,
            IRACING_WINDOWS_REMAINING_FUEL_PERCENT_PLACEHOLDER,
            ::findUnknownIracingWindowsRemainingFuelReadoutPlaceholders,
            { formatIracingWindowsRemainingFuelReadoutText(it, PREVIEW_REMAINING_FUEL_PERCENT) },
        ),
        manualReadoutItemDefinitionOf(
            IracingWindowsReadoutItemKey.RemainingFuelLaps.Root,
            ManualReadoutItemCategory.FUEL,
            ManualReadoutValueKind.LAPS_FUEL,
            "燃料残り周回数",
            IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_TEXT_DEFAULT,
            IRACING_WINDOWS_REMAINING_FUEL_LAPS_PLACEHOLDER,
            ::findUnknownIracingWindowsRemainingFuelLapsReadoutPlaceholders,
            { formatIracingWindowsRemainingFuelLapsReadoutText(it, PREVIEW_REMAINING_FUEL_LAPS) },
            lapEstimateNote = LapEstimateNote.AFTER_LAUNCH_EXCLUDING_PIT,
        ),
        manualReadoutItemDefinitionOf(
            IracingWindowsReadoutItemKey.MyBestLap.Root,
            ManualReadoutItemCategory.TIME,
            ManualReadoutValueKind.LAP_TIME,
            "自己ベストラップ",
            IRACING_WINDOWS_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT,
            IRACING_WINDOWS_MY_BEST_LAP_LAPTIME_PLACEHOLDER,
            ::findUnknownIracingWindowsMyBestLapReadoutPlaceholders,
            { formatIracingWindowsMyBestLapReadoutText(it, PREVIEW_BEST_LAP_TIME_MS) },
        ),
        manualReadoutItemDefinitionOf(
            IracingWindowsReadoutItemKey.EngineWarning.Root,
            ManualReadoutItemCategory.ENGINE,
            ManualReadoutValueKind.ENGINE_WARNINGS,
            "エンジン警告",
            IRACING_WINDOWS_MANUAL_READOUT_ENGINE_WARNING_TEXT_DEFAULT,
            IRACING_WINDOWS_ENGINE_WARNINGS_PLACEHOLDER,
            ::findUnknownIracingWindowsEngineWarningReadoutPlaceholders,
            { formatIracingWindowsEngineWarningReadoutText(it, PREVIEW_ENGINE_WARNINGS) },
        ),
        manualReadoutItemDefinitionOf(
            IracingWindowsReadoutItemKey.IncidentPoint.Root,
            ManualReadoutItemCategory.INCIDENT,
            ManualReadoutValueKind.INCIDENT_POINTS,
            "インシデントポイント",
            IRACING_WINDOWS_MANUAL_READOUT_INCIDENT_POINT_TEXT_DEFAULT,
            IRACING_WINDOWS_INCIDENT_POINT_POINTS_PLACEHOLDER,
            ::findUnknownIracingWindowsIncidentPointReadoutPlaceholders,
            { formatIracingWindowsIncidentPointReadoutText(it, PREVIEW_INCIDENT_POINTS) },
        ),
        manualReadoutItemDefinitionOf(
            IracingWindowsReadoutItemKey.FfbClipping.Root,
            ManualReadoutItemCategory.FORCE_FEEDBACK,
            ManualReadoutValueKind.FFB_OUTPUT,
            "FFB出力",
            IRACING_WINDOWS_MANUAL_READOUT_FFB_CLIPPING_TEXT_DEFAULT,
            IRACING_WINDOWS_FFB_OUTPUT_PERCENT_PLACEHOLDER,
            ::findUnknownIracingWindowsFfbOutputReadoutPlaceholders,
            { formatIracingWindowsFfbOutputReadoutText(it, PREVIEW_FFB_OUTPUT_PERCENT) },
        ),
    )
