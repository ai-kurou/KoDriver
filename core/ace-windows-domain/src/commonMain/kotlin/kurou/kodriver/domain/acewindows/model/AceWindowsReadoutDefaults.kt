package kurou.kodriver.domain.acewindows.model

import kurou.kodriver.domain.model.ACE_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * ACE の読み上げ有効状態。一覧画面と Narrator が共有する。
 * 新しい TopLevel は必ずここにも列挙すること（省略＝デフォルトtrue、ではない）。
 */
internal val ACE_WINDOWS_AUTO_READOUT_ENABLED_STATE_DEFAULT: Map<ReadoutItemKey, Boolean> =
    mapOf(
        AceWindowsReadoutItemKey.Flag.Root to true,
        AceWindowsReadoutItemKey.VehicleApproach.Root to true,
        AceWindowsReadoutItemKey.TyreTemperature.Root to true,
        AceWindowsReadoutItemKey.BrakeTemperature.Root to false,
        AceWindowsReadoutItemKey.RemainingFuel.Root to true,
        AceWindowsReadoutItemKey.RemainingFuelLaps.Root to true,
        AceWindowsReadoutItemKey.MyBestLap.Root to false,
        AceWindowsReadoutItemKey.FfbClipping.Root to false,
    )

/**
 * ACE の開始音有効状態。車両接近は頻繁に再生されるためOFF、FFBクリッピングは既定OFF、それ以外はON。
 * 新しい TopLevel は必ずここにも列挙すること（省略＝デフォルトtrue、ではない）。
 */
internal val ACE_WINDOWS_READOUT_START_SOUND_ENABLED_STATE_DEFAULT: Map<ReadoutItemKey, Boolean> =
    mapOf(
        AceWindowsReadoutItemKey.Flag.Root to true,
        AceWindowsReadoutItemKey.VehicleApproach.Root to false,
        AceWindowsReadoutItemKey.RemainingFuel.Root to true,
        AceWindowsReadoutItemKey.RemainingFuelLaps.Root to true,
        AceWindowsReadoutItemKey.TyreTemperature.Root to true,
        AceWindowsReadoutItemKey.BrakeTemperature.Root to true,
        AceWindowsReadoutItemKey.MyBestLap.Root to true,
        AceWindowsReadoutItemKey.FfbClipping.Root to false,
    )

/**
 * ACE のキュー有効状態。supportsQueue が true の TopLevel は必ずここに列挙すること。
 * 省略＝デフォルトfalse、ではない。
 */
internal val ACE_WINDOWS_QUEUE_ENABLED_STATE_DEFAULT: Map<ReadoutItemKey, Boolean> =
    mapOf(
        AceWindowsReadoutItemKey.Flag.Root to false,
        AceWindowsReadoutItemKey.RemainingFuel.Root to true,
        AceWindowsReadoutItemKey.RemainingFuelLaps.Root to true,
        AceWindowsReadoutItemKey.TyreTemperature.Root to true,
        AceWindowsReadoutItemKey.BrakeTemperature.Root to true,
        AceWindowsReadoutItemKey.MyBestLap.Root to false,
        AceWindowsReadoutItemKey.FfbClipping.Root to false,
    )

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
