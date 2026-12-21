package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.LMU_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** 一覧画面の TopLevel 項目と Narrator が共有する読み上げ順序の初期値。 */
internal fun lmuWindowsDefaultAutoReadoutOrder(): List<ReadoutItemKey> =
    LMU_WINDOWS_READOUT_ITEM_KEYS
        .filterIsInstance<LmuWindowsReadoutItemKey.TopLevel>()
        .sortedBy { key -> lmuWindowsOrderIndex(key) }

// 新しい TopLevel を追加した際、ここで対応を判断しないとコンパイルが通らない。
private fun lmuWindowsOrderIndex(key: LmuWindowsReadoutItemKey.TopLevel): Int =
    when (key) {
        LmuWindowsReadoutItemKey.Flag.Root -> 0
        LmuWindowsReadoutItemKey.VehicleApproach.Root -> 1
        LmuWindowsReadoutItemKey.PitTiming.Root -> 2
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root -> 3
        LmuWindowsReadoutItemKey.RemainingFuel.Root -> 4
        LmuWindowsReadoutItemKey.TyreWear.Root -> 5
        LmuWindowsReadoutItemKey.TyreTemperature.Root -> 6
        LmuWindowsReadoutItemKey.BrakeTemperature.Root -> 7
        LmuWindowsReadoutItemKey.BrakeWear.Root -> 8
        LmuWindowsReadoutItemKey.VehicleDamage.Root -> 9
        LmuWindowsReadoutItemKey.MyBestLap.Root -> 10
        LmuWindowsReadoutItemKey.FfbClipping.Root -> 11
    }
