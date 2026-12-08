package kurou.kodriver.domain.model

import kurou.kodriver.domain.acrwindows.model.acrWindowsDefaultAutoReadoutOrder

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
        )

public fun registerAcrWindowsReadoutItemKeys(): Unit = ReadoutItemKeyRegistry.register(acrWindowsReadoutSpec)
