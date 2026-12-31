package kurou.kodriver.domain.model

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * タイヤ内圧（単位: kPa）。他の生Doubleとの取り違えをコンパイル時に防ぐために使う。
 */
@Serializable
@JvmInline
public value class PressureKpa(
    public val value: Double,
) : Comparable<PressureKpa> {
    override fun compareTo(other: PressureKpa): Int = value.compareTo(other.value)
}

/** 1 psi あたりの kPa。 */
public const val KPA_PER_PSI: Double = 6.894757

/** psi に換算した値。 */
public val PressureKpa.psi: Double
    get() = value / KPA_PER_PSI

/** psi の値からタイヤ内圧を作る。 */
public fun pressureKpaFromPsi(psi: Double): PressureKpa = PressureKpa(psi * KPA_PER_PSI)

/** psi に換算して小数第一位まで表記する（例: `26.0`）。オフセット確認用の画面でも使うため、NaN・無限大・負の値も例外にせず表記する。 */
public fun PressureKpa.formatPsi(): String {
    if (!psi.isFinite()) return psi.toString()
    val tenths = (psi * 10).roundToInt()
    val sign = if (tenths < 0) "-" else ""
    return "$sign${abs(tenths) / 10}.${abs(tenths) % 10}"
}
