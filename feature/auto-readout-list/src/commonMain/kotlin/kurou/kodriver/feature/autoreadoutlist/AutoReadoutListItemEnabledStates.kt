package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.ReadoutItemKey

/** 保存済みのキュー有効状態。未ロード時はキー定義の既定値（キュー非対応の項目は false）を使う。 */
internal fun queueEnabledOf(
    states: Map<ReadoutItemKey, Boolean>,
    item: ReadoutItemKey,
): Boolean = states[item] ?: (item as? ReadoutItemKey.TopLevel)?.queueEnabledDefault ?: false

/** 保存済みの開始音有効状態。未ロード時はキー定義の既定値を使う。 */
internal fun startSoundEnabledOf(
    states: Map<ReadoutItemKey, Boolean>,
    item: ReadoutItemKey,
): Boolean = states[item] ?: (item as? ReadoutItemKey.TopLevel)?.startSoundEnabledDefault ?: true
