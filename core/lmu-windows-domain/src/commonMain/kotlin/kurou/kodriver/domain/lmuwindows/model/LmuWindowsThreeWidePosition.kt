package kurou.kodriver.domain.lmuwindows.model

/** LMU でスリーワイド（3台の横並び）になっているときの、自車の位置。 */
public enum class LmuWindowsThreeWidePosition {
    /** スリーワイドではない。 */
    NONE,

    /** 自車が中央（左右の両側に並走車両がいる）。 */
    CENTER,

    /** 自車が左端（右側に2台が横に並んでいる）。 */
    LEFTMOST,

    /** 自車が右端（左側に2台が横に並んでいる）。 */
    RIGHTMOST,
}
