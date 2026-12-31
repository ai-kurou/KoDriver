package kurou.kodriver.domain.model

import kurou.kodriver.domain.lmuwindows.model.lmuWindowsDefaultAutoReadoutOrder
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemPhrases
import kurou.kodriver.domain.lmuwindows.model.migrateLmuWindowsManualReadoutLegacyClassCarGap

public val LMU_WINDOWS_READOUT_ITEM_KEYS: List<ReadoutItemKey> =
    listOf(
        LmuWindowsReadoutItemKey.VehicleApproach.Root,
        LmuWindowsReadoutItemKey.VehicleApproach.Sustained,
        LmuWindowsReadoutItemKey.VehicleApproach.StartReadout,
        LmuWindowsReadoutItemKey.Flag.Root,
        LmuWindowsReadoutItemKey.Flag.BlueFlag,
        LmuWindowsReadoutItemKey.Flag.SectorYellowFlag,
        LmuWindowsReadoutItemKey.Flag.FullCourseYellowFlag,
        LmuWindowsReadoutItemKey.Flag.RedFlag,
        LmuWindowsReadoutItemKey.Flag.CheckeredFlag,
        LmuWindowsReadoutItemKey.VehicleDamage.Root,
        LmuWindowsReadoutItemKey.VehicleDamage.Overheat,
        LmuWindowsReadoutItemKey.VehicleDamage.PartDetached,
        LmuWindowsReadoutItemKey.VehicleDamage.TyreDetached,
        LmuWindowsReadoutItemKey.TyreTemperature.Root,
        LmuWindowsReadoutItemKey.TyreTemperature.OverheatWarning,
        LmuWindowsReadoutItemKey.TyreTemperature.LowWarning,
        LmuWindowsReadoutItemKey.PitTiming.Root,
        LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy,
        LmuWindowsReadoutItemKey.PitTiming.TyreWear,
        LmuWindowsReadoutItemKey.PitTiming.Fuel,
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.WarningReadout,
        LmuWindowsReadoutItemKey.RemainingFuel.Root,
        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout,
        LmuWindowsReadoutItemKey.RemainingFuel.Laps,
        LmuWindowsReadoutItemKey.TyreWear.Root,
        LmuWindowsReadoutItemKey.TyreWear.WarningReadout,
        LmuWindowsReadoutItemKey.BrakeTemperature.Root,
        LmuWindowsReadoutItemKey.BrakeTemperature.WarningReadout,
        LmuWindowsReadoutItemKey.BrakeWear.Root,
        LmuWindowsReadoutItemKey.BrakeWear.WarningReadout,
        LmuWindowsReadoutItemKey.MyBestLap.Root,
        LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled,
        LmuWindowsReadoutItemKey.FfbClipping.Root,
        LmuWindowsReadoutItemKey.FfbClipping.DetailEnabled,
        LmuWindowsReadoutItemKey.ClassCarGap.Root,
    )

internal val lmuWindowsReadoutSpec: SimulatorReadoutSpec
    get() =
        SimulatorReadoutSpec(
            Simulator.LmuWindows,
            LMU_WINDOWS_READOUT_ITEM_KEYS,
            lmuWindowsDefaultAutoReadoutOrder(),
            ManualReadoutSimulatorSpec(
                lmuWindowsManualReadoutItemDefinitions,
                itemPhrases = lmuWindowsManualReadoutItemPhrases,
                migrateLegacySet = ::migrateLmuWindowsManualReadoutLegacyClassCarGap,
            ),
        )

public fun registerLmuWindowsReadoutItemKeys(): Unit = ReadoutItemKeyRegistry.register(lmuWindowsReadoutSpec)
