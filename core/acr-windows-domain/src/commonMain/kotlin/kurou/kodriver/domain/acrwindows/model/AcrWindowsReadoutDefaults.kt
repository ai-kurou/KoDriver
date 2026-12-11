package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.ACR_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** 一覧画面の TopLevel 項目と Narrator が共有する読み上げ順序の初期値。 */
internal fun acrWindowsDefaultAutoReadoutOrder(): List<ReadoutItemKey> =
    ACR_WINDOWS_READOUT_ITEM_KEYS
        .filterIsInstance<AcrWindowsReadoutItemKey.TopLevel>()
        .sortedBy { key -> acrWindowsOrderIndex(key) }

// 新しい TopLevel を追加した際、ここで対応を判断しないとコンパイルが通らない。
private fun acrWindowsOrderIndex(key: AcrWindowsReadoutItemKey.TopLevel): Int =
    when (key) {
        AcrWindowsReadoutItemKey.BrakeTemperature.Root -> 0
        AcrWindowsReadoutItemKey.TyrePressure.Root -> 1
        AcrWindowsReadoutItemKey.RemainingDistance.Root -> 2
    }
