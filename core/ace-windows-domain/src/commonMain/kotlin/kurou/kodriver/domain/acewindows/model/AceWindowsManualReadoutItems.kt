package kurou.kodriver.domain.acewindows.model

import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.domain.model.ManualReadoutItemDefinition
import kurou.kodriver.domain.model.ManualReadoutValueKind
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.manualReadoutItemDefinitionMapOf
import kurou.kodriver.domain.model.manualReadoutItemDefinitionOf

private const val PREVIEW_ENERGY_PERCENT = 50
private const val PREVIEW_REMAINING_FUEL_LAPS = 5
private const val PREVIEW_BEST_LAP_TIME_MS = 83_456
private const val PREVIEW_TYRE_TEMPERATURE_CELSIUS = 90
private const val PREVIEW_BRAKE_TEMPERATURE_CELSIUS = 500
private val PREVIEW_WHEEL = WheelIndex.FRONT_LEFT
private const val PREVIEW_CAR_GAP_AHEAD_SECONDS = 1.5f
private const val PREVIEW_CAR_GAP_BEHIND_SECONDS = 2.3f

public val aceWindowsManualReadoutItemDefinitions: Map<String, ManualReadoutItemDefinition> =
    manualReadoutItemDefinitionMapOf(
        manualReadoutItemDefinitionOf(
            AceWindowsReadoutItemKey.RemainingFuel.Root,
            ManualReadoutItemCategory.FUEL,
            ManualReadoutValueKind.PERCENT,
            "燃料残量",
            ACE_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_TEXT_DEFAULT,
            ACE_WINDOWS_REMAINING_FUEL_PERCENT_PLACEHOLDER,
            ::findUnknownAceWindowsRemainingFuelReadoutPlaceholders,
            { formatAceWindowsRemainingFuelReadoutText(it, PREVIEW_ENERGY_PERCENT) },
        ),
        manualReadoutItemDefinitionOf(
            AceWindowsReadoutItemKey.RemainingFuelLaps.Root,
            ManualReadoutItemCategory.FUEL,
            ManualReadoutValueKind.LAPS_FUEL,
            "燃料残り周回数",
            ACE_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_TEXT_DEFAULT,
            ACE_WINDOWS_REMAINING_FUEL_LAPS_PLACEHOLDER,
            ::findUnknownAceWindowsRemainingFuelLapsReadoutPlaceholders,
            { formatAceWindowsRemainingFuelLapsReadoutText(it, PREVIEW_REMAINING_FUEL_LAPS) },
        ),
        manualReadoutItemDefinitionOf(
            AceWindowsReadoutItemKey.MyBestLap.Root,
            ManualReadoutItemCategory.TIME,
            ManualReadoutValueKind.LAP_TIME,
            "自己ベストラップ",
            ACE_WINDOWS_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT,
            ACE_WINDOWS_MY_BEST_LAP_LAPTIME_PLACEHOLDER,
            ::findUnknownAceWindowsMyBestLapReadoutPlaceholders,
            { formatAceWindowsMyBestLapReadoutText(it, PREVIEW_BEST_LAP_TIME_MS) },
        ),
        manualReadoutItemDefinitionOf(
            AceWindowsReadoutItemKey.TyreTemperature.Root,
            ManualReadoutItemCategory.TYRE,
            ManualReadoutValueKind.WHEEL_CELSIUS,
            "タイヤ温度",
            ACE_WINDOWS_MANUAL_READOUT_TYRE_TEMPERATURE_TEXT_DEFAULT,
            ACE_WINDOWS_TYRE_TEMPERATURE_CELSIUS_PLACEHOLDER,
            ::findUnknownAceWindowsTyreOverheatReadoutPlaceholders,
            { formatAceWindowsTyreOverheatReadoutText(it, PREVIEW_WHEEL, PREVIEW_TYRE_TEMPERATURE_CELSIUS) },
        ),
        manualReadoutItemDefinitionOf(
            AceWindowsReadoutItemKey.BrakeTemperature.Root,
            ManualReadoutItemCategory.BRAKE,
            ManualReadoutValueKind.WHEEL_CELSIUS,
            "ブレーキ温度",
            ACE_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT,
            ACE_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER,
            ::findUnknownAceWindowsBrakeOverheatReadoutPlaceholders,
            { formatAceWindowsBrakeOverheatReadoutText(it, PREVIEW_WHEEL, PREVIEW_BRAKE_TEMPERATURE_CELSIUS) },
        ),
        manualReadoutItemDefinitionOf(
            AceWindowsReadoutItemKey.CarGap.Root,
            ManualReadoutItemCategory.TIME,
            ManualReadoutValueKind.CAR_GAP,
            "前後車とのギャップ",
            ACE_WINDOWS_MANUAL_READOUT_CAR_GAP_TEXT_DEFAULT,
            ACE_WINDOWS_CAR_GAP_PLACEHOLDERS,
            ::findUnknownAceWindowsCarGapReadoutPlaceholders,
            {
                formatAceWindowsCarGapReadoutText(
                    it,
                    AceWindowsCarGapData(PREVIEW_CAR_GAP_AHEAD_SECONDS, PREVIEW_CAR_GAP_BEHIND_SECONDS),
                )
            },
            AceWindowsReadoutItemKey.VehicleApproach.Root,
        ),
    )

internal fun aceWindowsManualReadoutItemName(itemKey: String): String =
    aceWindowsManualReadoutItemDefinitions[itemKey]?.name.orEmpty()

public fun aceWindowsManualReadoutItemTextDefault(itemKey: String): String =
    aceWindowsManualReadoutItemDefinitions[itemKey]?.textDefault.orEmpty()
