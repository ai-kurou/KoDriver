package kurou.kodriver.domain.model

import kurou.kodriver.domain.acrwindows.model.acrWindowsDefaultAutoReadoutOrder
import kurou.kodriver.domain.acrwindows.model.acrWindowsManualReadoutItemDefinitions

public val ACR_WINDOWS_READOUT_ITEM_KEYS: List<ReadoutItemKey> =
    listOf(
        AcrWindowsReadoutItemKey.BrakeTemperature.Root,
        AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning,
    )

internal val acrWindowsReadoutSpec: SimulatorReadoutSpec
    get() =
        SimulatorReadoutSpec(
            Simulator.AcrWindows,
            ACR_WINDOWS_READOUT_ITEM_KEYS,
            acrWindowsDefaultAutoReadoutOrder(),
            ManualReadoutSimulatorSpec(acrWindowsManualReadoutItemDefinitions),
        )

public fun registerAcrWindowsReadoutItemKeys(): Unit = ReadoutItemKeyRegistry.register(acrWindowsReadoutSpec)
