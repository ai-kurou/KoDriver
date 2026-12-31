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
    ENGINE,
    INCIDENT,
}

/**
 * 手動読み上げ項目の値の種類。文言編集画面で出す挿入ボタンと説明文の選択に使う。
 * 項目を追加するときは、いずれかの種類を必ず選ばせて、案内の書き忘れをなくす。
 */
public enum class ManualReadoutValueKind {
    /** 残量などの割合（％）。 */
    PERCENT,

    /** 最も摩耗した輪の名前と残量（％）。 */
    WHEEL_PERCENT,

    /** 最も高温の輪の名前と温度（℃）。 */
    WHEEL_CELSIUS,

    /** 最も空気圧が低い輪の名前と空気圧（psi）。 */
    WHEEL_PSI,

    /** ラップタイム。 */
    LAP_TIME,

    /** 残り燃料で走れる周回数。 */
    LAPS_FUEL,

    /** 残りエネルギーで走れる周回数。 */
    LAPS_VIRTUAL_ENERGY,

    /** 残りタイヤ摩耗で走れる周回数。 */
    LAPS_TYRE_WEAR,

    /** 前後車とのギャップ。 */
    CAR_GAP,

    /** クラス内前後車とのギャップ。 */
    CLASS_CAR_GAP,

    /** ステージの残り距離。 */
    DISTANCE,

    /** FFB 出力の割合（％）。 */
    FFB_OUTPUT,

    /** 出ているエンジン警告の名前。 */
    ENGINE_WARNINGS,

    /** チームのインシデントポイントの累計。 */
    INCIDENT_POINTS,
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
 * [valueKind] は値の種類で、文言編集画面の挿入ボタンと説明文を決める。
 * [placeholder] は編集画面で挿入するプレースホルダー文字列、[findUnknownPlaceholders] は文言中の未知プレースホルダーを検出する関数、
 * [previewFormatter] はプレビュー用に文言へサンプル値を埋め込む関数、
 * [eventKey] は実読み上げとプレビューで開始音・優先度に使う event キー、
 * [lapEstimateNote] は残り周回数を推定する項目に付ける注記（付けない項目は null）。
 */
public data class ManualReadoutItemDefinition(
    val key: String,
    val category: ManualReadoutItemCategory,
    val valueKind: ManualReadoutValueKind,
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
    valueKind: ManualReadoutValueKind,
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
        valueKind,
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
