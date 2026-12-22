package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.LapEstimateNote
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.domain.model.ManualReadoutItemDefinition
import kurou.kodriver.domain.model.ManualReadoutValueKind
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.manualReadoutItemDefinitionMapOf
import kurou.kodriver.domain.model.manualReadoutItemDefinitionOf

private const val PREVIEW_PIT_TIMING_LAPS = 3
private const val PREVIEW_CLASS_CAR_GAP_SECONDS = 1.5
private const val PREVIEW_BEST_LAP_TIME_MS = 83_456L
private const val PREVIEW_TYRE_TEMPERATURE_CELSIUS = 90
private val PREVIEW_WHEEL = WheelIndex.FRONT_LEFT
private const val PREVIEW_BRAKE_TEMPERATURE_CELSIUS = 500
private const val PREVIEW_BRAKE_WEAR_PERCENT = 50
private const val PREVIEW_TYRE_WEAR_PERCENT = 50
private const val PREVIEW_ENERGY_PERCENT = 50
private const val PREVIEW_FFB_OUTPUT_PERCENT = 100

public val lmuWindowsManualReadoutItemDefinitions: Map<String, ManualReadoutItemDefinition> =
    manualReadoutItemDefinitionMapOf(
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
            ManualReadoutItemCategory.VIRTUAL_ENERGY,
            ManualReadoutValueKind.PERCENT,
            "バーチャルエネルギー残量",
            LMU_WINDOWS_MANUAL_READOUT_REMAINING_VIRTUAL_ENERGY_TEXT_DEFAULT,
            LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_PERCENT_PLACEHOLDER,
            ::findUnknownLmuWindowsRemainingVirtualEnergyReadoutPlaceholders,
            { formatLmuWindowsRemainingVirtualEnergyReadoutText(it, PREVIEW_ENERGY_PERCENT) },
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.RemainingFuel.Root,
            ManualReadoutItemCategory.FUEL,
            ManualReadoutValueKind.PERCENT,
            "燃料残量",
            LMU_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_TEXT_DEFAULT,
            LMU_WINDOWS_REMAINING_FUEL_PERCENT_PLACEHOLDER,
            ::findUnknownLmuWindowsRemainingFuelReadoutPlaceholders,
            { formatLmuWindowsRemainingFuelReadoutText(it, PREVIEW_ENERGY_PERCENT) },
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.TyreWear.Root,
            ManualReadoutItemCategory.TYRE,
            ManualReadoutValueKind.WHEEL_PERCENT,
            "タイヤ摩耗",
            LMU_WINDOWS_MANUAL_READOUT_TYRE_WEAR_TEXT_DEFAULT,
            LMU_WINDOWS_TYRE_WEAR_PERCENT_PLACEHOLDER,
            ::findUnknownLmuWindowsTyreWearWarningReadoutPlaceholders,
            { formatLmuWindowsTyreWearWarningReadoutText(it, PREVIEW_WHEEL, PREVIEW_TYRE_WEAR_PERCENT) },
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.BrakeWear.Root,
            ManualReadoutItemCategory.BRAKE,
            ManualReadoutValueKind.WHEEL_PERCENT,
            "ブレーキ残量",
            LMU_WINDOWS_MANUAL_READOUT_BRAKE_WEAR_TEXT_DEFAULT,
            LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_PERCENT_PLACEHOLDER,
            ::findUnknownLmuWindowsBrakeWearWarningReadoutPlaceholders,
            { formatLmuWindowsBrakeWearWarningReadoutText(it, PREVIEW_WHEEL, PREVIEW_BRAKE_WEAR_PERCENT) },
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.BrakeTemperature.Root,
            ManualReadoutItemCategory.BRAKE,
            ManualReadoutValueKind.WHEEL_CELSIUS,
            "ブレーキ温度",
            LMU_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT,
            LMU_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER,
            ::findUnknownLmuWindowsBrakeOverheatReadoutPlaceholders,
            { formatLmuWindowsBrakeOverheatReadoutText(it, PREVIEW_WHEEL, PREVIEW_BRAKE_TEMPERATURE_CELSIUS) },
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.TyreTemperature.Root,
            ManualReadoutItemCategory.TYRE,
            ManualReadoutValueKind.WHEEL_CELSIUS,
            "タイヤ温度",
            LMU_WINDOWS_MANUAL_READOUT_TYRE_TEMPERATURE_TEXT_DEFAULT,
            LMU_WINDOWS_TYRE_TEMPERATURE_CELSIUS_PLACEHOLDER,
            ::findUnknownLmuWindowsTyreOverheatReadoutPlaceholders,
            { formatLmuWindowsTyreOverheatReadoutText(it, PREVIEW_WHEEL, PREVIEW_TYRE_TEMPERATURE_CELSIUS) },
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.MyBestLap.Root,
            ManualReadoutItemCategory.TIME,
            ManualReadoutValueKind.LAP_TIME,
            "自己ベストラップ",
            LMU_WINDOWS_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT,
            LMU_WINDOWS_MY_BEST_LAP_LAPTIME_PLACEHOLDER,
            ::findUnknownLmuWindowsMyBestLapReadoutPlaceholders,
            { formatLmuWindowsMyBestLapReadoutText(it, PREVIEW_BEST_LAP_TIME_MS) },
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy,
            ManualReadoutItemCategory.VIRTUAL_ENERGY,
            ManualReadoutValueKind.LAPS_VIRTUAL_ENERGY,
            "バーチャルエネルギーの残り周回数",
            LMU_WINDOWS_MANUAL_READOUT_VIRTUAL_ENERGY_LAPS_TEXT_DEFAULT,
            LMU_WINDOWS_PIT_TIMING_LAPS_PLACEHOLDER,
            ::findUnknownLmuWindowsPitTimingReadoutPlaceholders,
            { formatLmuWindowsPitTimingReadoutText(it, PREVIEW_PIT_TIMING_LAPS) },
            LmuWindowsReadoutItemKey.PitTiming.Root,
            LapEstimateNote.AFTER_LAUNCH_EXCLUDING_PIT,
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.PitTiming.TyreWear,
            ManualReadoutItemCategory.TYRE,
            ManualReadoutValueKind.LAPS_TYRE_WEAR,
            "タイヤ摩耗の残り周回数",
            LMU_WINDOWS_MANUAL_READOUT_TYRE_WEAR_LAPS_TEXT_DEFAULT,
            LMU_WINDOWS_PIT_TIMING_LAPS_PLACEHOLDER,
            ::findUnknownLmuWindowsPitTimingReadoutPlaceholders,
            { formatLmuWindowsPitTimingReadoutText(it, PREVIEW_PIT_TIMING_LAPS) },
            LmuWindowsReadoutItemKey.PitTiming.Root,
            LapEstimateNote.AFTER_LAUNCH_EXCLUDING_PIT,
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.RemainingFuel.Laps,
            ManualReadoutItemCategory.FUEL,
            ManualReadoutValueKind.LAPS_FUEL,
            "燃料残り周回数",
            LMU_WINDOWS_MANUAL_READOUT_FUEL_LAPS_TEXT_DEFAULT,
            LMU_WINDOWS_PIT_TIMING_LAPS_PLACEHOLDER,
            ::findUnknownLmuWindowsPitTimingReadoutPlaceholders,
            { formatLmuWindowsPitTimingReadoutText(it, PREVIEW_PIT_TIMING_LAPS) },
            LmuWindowsReadoutItemKey.RemainingFuel.Root,
            LapEstimateNote.AFTER_LAUNCH_EXCLUDING_PIT,
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.ClassCarGap.Root,
            ManualReadoutItemCategory.TIME,
            ManualReadoutValueKind.CLASS_CAR_GAP,
            "クラス内前後車とのギャップ",
            LMU_WINDOWS_MANUAL_READOUT_CLASS_CAR_GAP_TEXT_DEFAULT,
            LMU_WINDOWS_CLASS_CAR_GAP_PLACEHOLDERS,
            ::findUnknownLmuWindowsClassCarGapReadoutPlaceholders,
            { formatLmuWindowsClassCarGapPreviewText(it, PREVIEW_CLASS_CAR_GAP_SECONDS) },
            LmuWindowsReadoutItemKey.VehicleApproach.Root,
        ),
        manualReadoutItemDefinitionOf(
            LmuWindowsReadoutItemKey.FfbClipping.Root,
            ManualReadoutItemCategory.FORCE_FEEDBACK,
            ManualReadoutValueKind.FFB_OUTPUT,
            "FFB出力",
            LMU_WINDOWS_MANUAL_READOUT_FFB_CLIPPING_TEXT_DEFAULT,
            LMU_WINDOWS_FFB_OUTPUT_PERCENT_PLACEHOLDER,
            ::findUnknownLmuWindowsFfbOutputReadoutPlaceholders,
            { formatLmuWindowsFfbOutputReadoutText(it, PREVIEW_FFB_OUTPUT_PERCENT) },
        ),
    )

public fun lmuWindowsManualReadoutItemKeys(): List<String> = lmuWindowsManualReadoutItemDefinitions.keys.toList()

internal fun lmuWindowsManualReadoutItemName(itemKey: String): String =
    lmuWindowsManualReadoutItemDefinitions[itemKey]?.name.orEmpty()

public fun lmuWindowsManualReadoutItemTextDefault(itemKey: String): String =
    lmuWindowsManualReadoutItemDefinitions[itemKey]?.textDefault.orEmpty()
