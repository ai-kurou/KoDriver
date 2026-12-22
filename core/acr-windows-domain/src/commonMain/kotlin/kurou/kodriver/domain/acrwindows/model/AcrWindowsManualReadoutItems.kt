package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.domain.model.ManualReadoutItemDefinition
import kurou.kodriver.domain.model.ManualReadoutValueKind
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.manualReadoutItemDefinitionMapOf
import kurou.kodriver.domain.model.manualReadoutItemDefinitionOf

private const val PREVIEW_BRAKE_TEMPERATURE_CELSIUS = 500
private const val PREVIEW_TYRE_PRESSURE_KPA = 190
private val PREVIEW_WHEEL = WheelIndex.FRONT_LEFT
private const val PREVIEW_REMAINING_DISTANCE_METERS = 2300f

internal val acrWindowsManualReadoutItemDefinitions: Map<String, ManualReadoutItemDefinition> =
    manualReadoutItemDefinitionMapOf(
        manualReadoutItemDefinitionOf(
            AcrWindowsReadoutItemKey.BrakeTemperature.Root,
            ManualReadoutItemCategory.BRAKE,
            ManualReadoutValueKind.WHEEL_CELSIUS,
            "ブレーキ温度",
            ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT,
            ACR_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER,
            ::findUnknownAcrWindowsBrakeOverheatReadoutPlaceholders,
            { formatAcrWindowsBrakeOverheatReadoutText(it, PREVIEW_WHEEL, PREVIEW_BRAKE_TEMPERATURE_CELSIUS) },
        ),
        manualReadoutItemDefinitionOf(
            AcrWindowsReadoutItemKey.TyrePressure.Root,
            ManualReadoutItemCategory.TYRE,
            ManualReadoutValueKind.WHEEL_KPA,
            "タイヤ空気圧",
            ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT,
            ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER,
            ::findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders,
            { formatAcrWindowsTyrePressureWarningReadoutText(it, PREVIEW_WHEEL, PREVIEW_TYRE_PRESSURE_KPA) },
        ),
        manualReadoutItemDefinitionOf(
            AcrWindowsReadoutItemKey.RemainingDistance.Root,
            ManualReadoutItemCategory.DISTANCE,
            ManualReadoutValueKind.DISTANCE,
            "残り距離",
            ACR_WINDOWS_MANUAL_READOUT_REMAINING_DISTANCE_TEXT_DEFAULT,
            ACR_WINDOWS_REMAINING_DISTANCE_PLACEHOLDER,
            ::findUnknownAcrWindowsRemainingDistanceReadoutPlaceholders,
            { formatAcrWindowsManualRemainingDistanceText(it, PREVIEW_REMAINING_DISTANCE_METERS) },
        ),
    )
