package kurou.kodriver.domain.acewindows.model

import kotlinx.serialization.Serializable

/**
 * Assetto Corsa EVO の Windows 共有メモリから読み取った前車・後車とのギャップ。
 * 符号付きの値を保持し、前車・後車がいない場合も共有メモリの生値をそのまま返す。
 *
 * `debugActiveCars` / `debugRawWords` は、ACE の前後車ギャップが実機で常に 0.0 秒になる原因（オフセットずれ・ゲーム側が未出力・条件付き出力）を
 * 切り分けるための調査用フィールド（#3161）。原因が判明したら、このフィールド・Mapper の読み取り・デバッグカードの表示をまとめて削除する。
 */
@Serializable
public data class AceWindowsCarGapData(
    /** 前車とのギャップ。単位は秒。 */
    val gapAheadSeconds: Float,
    /** 後車とのギャップ。単位は秒。 */
    val gapBehindSeconds: Float,
    /** デバッグ用: `active_cars`（+3852）の生値。旧バージョンのサーバーなど未提供の場合は null。 */
    val debugActiveCars: Int? = null,
    /** デバッグ用: `gap_ahead` 付近を 4 バイトずつ読んだ生の整数列（先頭は [GAP_DEBUG_WINDOW_START_OFFSET]）。 */
    val debugRawWords: List<Int> = emptyList(),
) {
    public companion object {
        public const val GAP_DEBUG_WINDOW_START_OFFSET: Int = 3820
    }
}
