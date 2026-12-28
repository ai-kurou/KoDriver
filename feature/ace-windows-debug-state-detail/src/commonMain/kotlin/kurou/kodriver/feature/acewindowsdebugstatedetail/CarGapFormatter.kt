package kurou.kodriver.feature.acewindowsdebugstatedetail

import kurou.kodriver.domain.util.formatOneDecimal

/** 時間差の符号を保持して小数1桁に整形し、非有限値は欠損として表示する。 */
internal fun formatCarGapSeconds(seconds: Float): String =
    if (seconds.isFinite()) formatOneDecimal(seconds.toDouble()) else "--"

/** 総合順位・総台数を整形し、未受信または未確定の値は欠損表示にする。 */
internal fun formatOverallPosition(value: Int?): String = value?.takeIf { it > 0 }?.toString() ?: "--"

/**
 * デバッグ用: 4 バイトの生値を「+オフセット float値 / 0x16進」の1行に整形する（オフセット検証用の一時表示）。
 *
 * ACE の前後車ギャップが実機で常に 0.0 秒になる原因（オフセットずれ・ゲーム側が未出力・条件付き出力）を切り分けるための調査用表示（#3161）。
 * 原因が判明したら、この関数・`AceWindowsCarGapData` の調査用フィールド・Mapper の読み取り・デバッグカードの表示をまとめて削除する。
 */
internal fun formatGapDebugWord(
    offset: Int,
    raw: Int,
): String {
    val hex =
        raw
            .toUInt()
            .toString(HEX_RADIX)
            .uppercase()
            .padStart(HEX_WORD_DIGITS, '0')
    return "+$offset ${Float.fromBits(raw)} / 0x$hex"
}

private const val HEX_RADIX = 16
private const val HEX_WORD_DIGITS = 8
