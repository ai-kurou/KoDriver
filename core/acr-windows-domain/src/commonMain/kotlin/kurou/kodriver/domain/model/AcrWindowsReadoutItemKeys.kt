package kurou.kodriver.domain.model

import kurou.kodriver.domain.acrwindows.model.acrWindowsDefaultAutoReadoutOrder
import kurou.kodriver.domain.acrwindows.model.acrWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.acrwindows.model.acrWindowsManualReadoutItemPhrases

public val ACR_WINDOWS_READOUT_ITEM_KEYS: List<ReadoutItemKey> =
    listOf(
        AcrWindowsReadoutItemKey.BrakeTemperature.Root,
        AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning,
        AcrWindowsReadoutItemKey.TyrePressure.Root,
        AcrWindowsReadoutItemKey.TyrePressure.LowWarning,
        AcrWindowsReadoutItemKey.TyrePressure.HighWarning,
        AcrWindowsReadoutItemKey.RemainingDistance.Root,
        AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled,
        AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled,
    )

internal val acrWindowsReadoutSpec: SimulatorReadoutSpec
    get() =
        SimulatorReadoutSpec(
            Simulator.AcrWindows,
            ACR_WINDOWS_READOUT_ITEM_KEYS,
            acrWindowsDefaultAutoReadoutOrder(),
            ManualReadoutSimulatorSpec(
                acrWindowsManualReadoutItemDefinitions,
                itemPhrases = acrWindowsManualReadoutItemPhrases,
            ),
        )

public fun registerAcrWindowsReadoutItemKeys(): Unit = ReadoutItemKeyRegistry.register(acrWindowsReadoutSpec)
