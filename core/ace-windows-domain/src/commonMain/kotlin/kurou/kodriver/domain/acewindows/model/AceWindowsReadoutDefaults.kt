package kurou.kodriver.domain.acewindows.model

import kurou.kodriver.domain.model.ACE_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** 一覧画面の TopLevel 項目と Narrator が共有する読み上げ順序の初期値。 */
internal fun aceWindowsDefaultAutoReadoutOrder(): List<ReadoutItemKey> =
    ACE_WINDOWS_READOUT_ITEM_KEYS
        .filterIsInstance<AceWindowsReadoutItemKey.TopLevel>()
        .sortedBy { key -> aceWindowsOrderIndex(key) }

// 新しい TopLevel を追加した際、ここで対応を判断しないとコンパイルが通らない。
private fun aceWindowsOrderIndex(key: AceWindowsReadoutItemKey.TopLevel): Int =
    when (key) {
        AceWindowsReadoutItemKey.Flag.Root -> 0
        AceWindowsReadoutItemKey.VehicleApproach.Root -> 1
        AceWindowsReadoutItemKey.RemainingFuelLaps.Root -> 2
        AceWindowsReadoutItemKey.RemainingFuel.Root -> 3
        AceWindowsReadoutItemKey.TyreTemperature.Root -> 4
        AceWindowsReadoutItemKey.BrakeTemperature.Root -> 5
        AceWindowsReadoutItemKey.MyBestLap.Root -> 6
        AceWindowsReadoutItemKey.FfbClipping.Root -> 7
    }
