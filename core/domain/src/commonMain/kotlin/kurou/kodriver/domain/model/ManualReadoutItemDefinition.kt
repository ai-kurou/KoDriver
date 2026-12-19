package kurou.kodriver.domain.model

/** 手動読み上げ項目のカテゴリ。ピッカーとリストの分類・表示順の基準になる。 */
public enum class ManualReadoutItemCategory {
    VIRTUAL_ENERGY,
    FUEL,
    TYRE,
    BRAKE,
    TIME,
    DISTANCE,
    FORCE_FEEDBACK,
}

/**
 * 残り周回数を消費量から推定する項目に付ける注記の種類。起動後に周回を重ねるまで読み上げできないことを案内するために使う。
 * [AFTER_LAUNCH] は起動後の1周以上の走行が必要、[AFTER_LAUNCH_EXCLUDING_PIT] はそれに加えて補給・タイヤ交換をした周を計測に使わない。
 */
public enum class LapEstimateNote {
    AFTER_LAUNCH,
    AFTER_LAUNCH_EXCLUDING_PIT,
}

/**
 * 手動読み上げ項目をシミュレーターとキーごとに定義する。
 *
 * [placeholder] は編集画面で挿入するプレースホルダー文字列、[findUnknownPlaceholders] は文言中の未知プレースホルダーを検出する関数、
 * [previewFormatter] はプレビュー用に文言へサンプル値を埋め込む関数、
 * [eventKey] は実読み上げとプレビューで開始音・優先度に使う event キー、
 * [lapEstimateNote] は残り周回数を推定する項目に付ける注記（付けない項目は null）。
 */
public data class ManualReadoutItemDefinition(
    val key: String,
    val category: ManualReadoutItemCategory,
    val name: String,
    val textDefault: String,
    val placeholder: String,
    val findUnknownPlaceholders: (String) -> List<String>,
    val previewFormatter: (String) -> String,
    val eventKey: ReadoutItemKey,
    val lapEstimateNote: LapEstimateNote? = null,
)

@Suppress("LongParameterList")
public fun manualReadoutItemDefinitionOf(
    key: ReadoutItemKey,
    category: ManualReadoutItemCategory,
    name: String,
    textDefault: String,
    placeholder: String,
    findUnknownPlaceholders: (String) -> List<String>,
    previewFormatter: (String) -> String,
    eventKey: ReadoutItemKey = key,
    lapEstimateNote: LapEstimateNote? = null,
): ManualReadoutItemDefinition =
    ManualReadoutItemDefinition(
        key.value,
        category,
        name,
        textDefault,
        placeholder,
        findUnknownPlaceholders,
        previewFormatter,
        eventKey,
        lapEstimateNote,
    )

public fun manualReadoutItemDefinitionMapOf(
    vararg definitions: ManualReadoutItemDefinition,
): Map<String, ManualReadoutItemDefinition> = definitions.associateBy { it.key }
