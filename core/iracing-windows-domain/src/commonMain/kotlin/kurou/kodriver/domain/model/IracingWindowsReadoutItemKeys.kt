package kurou.kodriver.domain.model

import kurou.kodriver.domain.iracingwindows.model.iracingWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.iracingwindows.model.iracingWindowsManualReadoutItemPhrases

public val IRACING_WINDOWS_READOUT_ITEM_KEYS: List<ReadoutItemKey> =
    listOf(
        IracingWindowsReadoutItemKey.Flag.Root,
        IracingWindowsReadoutItemKey.Flag.CheckeredFlag,
        IracingWindowsReadoutItemKey.Flag.WhiteFlag,
        IracingWindowsReadoutItemKey.Flag.GreenFlag,
        IracingWindowsReadoutItemKey.Flag.YellowFlag,
        IracingWindowsReadoutItemKey.Flag.RedFlag,
        IracingWindowsReadoutItemKey.Flag.BlueFlag,
        IracingWindowsReadoutItemKey.Flag.DebrisFlag,
        IracingWindowsReadoutItemKey.Flag.CautionFlag,
        IracingWindowsReadoutItemKey.Flag.BlackFlag,
        IracingWindowsReadoutItemKey.Flag.DisqualifyFlag,
        IracingWindowsReadoutItemKey.Flag.RepairFlag,
        IracingWindowsReadoutItemKey.VehicleApproach.Root,
        IracingWindowsReadoutItemKey.VehicleApproach.StartReadout,
        IracingWindowsReadoutItemKey.VehicleApproach.Sustained,
        IracingWindowsReadoutItemKey.IncidentPoint.Root,
        IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled,
        IracingWindowsReadoutItemKey.EngineWarning.Root,
        IracingWindowsReadoutItemKey.EngineWarning.WaterTemperature,
        IracingWindowsReadoutItemKey.EngineWarning.FuelPressure,
        IracingWindowsReadoutItemKey.EngineWarning.OilPressure,
        IracingWindowsReadoutItemKey.EngineWarning.OilTemperature,
        IracingWindowsReadoutItemKey.RemainingFuel.Root,
        IracingWindowsReadoutItemKey.RemainingFuel.DetailEnabled,
        IracingWindowsReadoutItemKey.RemainingFuelLaps.Root,
        IracingWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled,
        IracingWindowsReadoutItemKey.MyBestLap.Root,
        IracingWindowsReadoutItemKey.MyBestLap.DetailEnabled,
        IracingWindowsReadoutItemKey.FfbClipping.Root,
        IracingWindowsReadoutItemKey.FfbClipping.DetailEnabled,
        IracingWindowsReadoutItemKey.PitLimiter.Root,
        IracingWindowsReadoutItemKey.PitLimiter.DetailEnabled,
    )

/** 一覧画面の TopLevel 項目と Narrator が共有する読み上げ順序の初期値。 */
private fun iracingWindowsDefaultAutoReadoutOrder(): List<ReadoutItemKey> =
    IRACING_WINDOWS_READOUT_ITEM_KEYS
        .filterIsInstance<IracingWindowsReadoutItemKey.TopLevel>()
        .sortedBy { key -> iracingWindowsOrderIndex(key) }

// 新しい TopLevel を追加した際、ここで対応を判断しないとコンパイルが通らない。
private fun iracingWindowsOrderIndex(key: IracingWindowsReadoutItemKey.TopLevel): Int =
    when (key) {
        IracingWindowsReadoutItemKey.Flag.Root -> 0
        IracingWindowsReadoutItemKey.VehicleApproach.Root -> 1
        IracingWindowsReadoutItemKey.IncidentPoint.Root -> 2
        IracingWindowsReadoutItemKey.EngineWarning.Root -> 3
        IracingWindowsReadoutItemKey.RemainingFuel.Root -> 4
        IracingWindowsReadoutItemKey.RemainingFuelLaps.Root -> 5
        IracingWindowsReadoutItemKey.MyBestLap.Root -> 6
        IracingWindowsReadoutItemKey.FfbClipping.Root -> 7
        IracingWindowsReadoutItemKey.PitLimiter.Root -> 8
    }

internal val iracingWindowsReadoutSpec: SimulatorReadoutSpec
    get() =
        SimulatorReadoutSpec(
            Simulator.IracingWindows,
            IRACING_WINDOWS_READOUT_ITEM_KEYS,
            iracingWindowsDefaultAutoReadoutOrder(),
            ManualReadoutSimulatorSpec(
                iracingWindowsManualReadoutItemDefinitions,
                itemPhrases = iracingWindowsManualReadoutItemPhrases,
            ),
        )

public fun registerIracingWindowsReadoutItemKeys(): Unit = ReadoutItemKeyRegistry.register(iracingWindowsReadoutSpec)
