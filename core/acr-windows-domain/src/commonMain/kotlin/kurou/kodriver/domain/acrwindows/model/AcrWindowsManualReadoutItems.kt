package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.domain.model.ManualReadoutItemDefinition
import kurou.kodriver.domain.model.manualReadoutItemDefinitionMapOf
import kurou.kodriver.domain.model.manualReadoutItemDefinitionOf

private const val PREVIEW_BRAKE_TEMPERATURE_CELSIUS = 500
private const val PREVIEW_TYRE_PRESSURE_KPA = 190

internal val acrWindowsManualReadoutItemDefinitions: Map<String, ManualReadoutItemDefinition> =
    manualReadoutItemDefinitionMapOf(
        manualReadoutItemDefinitionOf(
            AcrWindowsReadoutItemKey.BrakeTemperature.Root,
            ManualReadoutItemCategory.BRAKE,
            "ブレーキ温度",
            ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT,
            ACR_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER,
            ::findUnknownAcrWindowsBrakeTemperatureReadoutPlaceholders,
            { formatAcrWindowsBrakeTemperatureReadoutText(it, PREVIEW_BRAKE_TEMPERATURE_CELSIUS) },
        ),
        manualReadoutItemDefinitionOf(
            AcrWindowsReadoutItemKey.TyrePressure.Root,
            ManualReadoutItemCategory.TYRE,
            "タイヤ空気圧",
            ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT,
            ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER,
            ::findUnknownAcrWindowsTyrePressureReadoutPlaceholders,
            { formatAcrWindowsTyrePressureReadoutText(it, PREVIEW_TYRE_PRESSURE_KPA) },
        ),
    )
