package kurou.kodriver.domain.iracingwindows.model

/**
 * iRacing のフラッグ状態。変数 `SessionFlags`（`irsdk_Flags` のビット値）から作る。
 * iRacing は複数のフラッグを同時に立てるため、立っているフラッグの集合で持つ。
 */
public data class IracingWindowsFlagData(
    val activeFlags: Set<IracingWindowsFlagType>,
) {
    public companion object {
        /** `SessionFlags` のビット値から、定義済みのフラッグだけを取り出す。未定義のビットは無視する。 */
        public fun fromSessionFlags(sessionFlags: Int): IracingWindowsFlagData =
            IracingWindowsFlagData(
                IracingWindowsFlagType.entries.filterTo(mutableSetOf()) { sessionFlags and it.bit != 0 },
            )
    }
}

/** `irsdk_Flags` のうち、ドライバーへの提示として扱うフラッグ。 */
public enum class IracingWindowsFlagType(
    public val bit: Int,
) {
    CHECKERED(0x0001),
    WHITE(0x0002),
    GREEN(0x0004),
    YELLOW(0x0008),
    RED(0x0010),
    BLUE(0x0020),
    DEBRIS(0x0040),
    YELLOW_WAVING(0x0100),
    CAUTION(0x4000),
    CAUTION_WAVING(0x8000),
    BLACK(0x010000),
    DISQUALIFY(0x020000),
    REPAIR(0x100000),
}
