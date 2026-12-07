package kurou.kodriver.domain.gt7ps5.model

import kurou.kodriver.domain.model.GT7_PS5_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** 一覧画面の TopLevel 項目と Narrator が共有する読み上げ順序の初期値。 */
internal fun gt7Ps5DefaultAutoReadoutOrder(): List<ReadoutItemKey> =
    GT7_PS5_READOUT_ITEM_KEYS
        .filterIsInstance<Gt7Ps5ReadoutItemKey.TopLevel>()
        .sortedBy { key -> gt7Ps5OrderIndex(key) }

// 新しい TopLevel を追加した際、ここで対応を判断しないとコンパイルが通らない。
private fun gt7Ps5OrderIndex(key: Gt7Ps5ReadoutItemKey.TopLevel): Int =
    when (key) {
        Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root -> 0
        Gt7Ps5ReadoutItemKey.RemainingFuel.Root -> 1
        Gt7Ps5ReadoutItemKey.TyreTemperature.Root -> 2
        Gt7Ps5ReadoutItemKey.MyBestLap.Root -> 3
    }
