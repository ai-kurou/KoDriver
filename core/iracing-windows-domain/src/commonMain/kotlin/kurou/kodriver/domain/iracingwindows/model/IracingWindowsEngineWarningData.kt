package kurou.kodriver.domain.iracingwindows.model

/**
 * iRacing のエンジン警告の状態。変数 `EngineWarnings`（`irsdk_EngineWarnings` のビット値）から作る。
 * 複数の警告が同時に立つため、立っている警告の集合で持つ。
 */
public data class IracingWindowsEngineWarningData(
    val activeWarnings: Set<IracingWindowsEngineWarningType>,
) {
    public companion object {
        /** `EngineWarnings` のビット値から、扱う警告だけを取り出す。それ以外のビットは無視する。 */
        public fun fromEngineWarnings(engineWarnings: Int): IracingWindowsEngineWarningData =
            IracingWindowsEngineWarningData(
                IracingWindowsEngineWarningType.entries.filterTo(mutableSetOf()) { engineWarnings and it.bit != 0 },
            )
    }
}

/** `irsdk_EngineWarnings` のうち、ドライバーへの警告として扱うもの。 */
public enum class IracingWindowsEngineWarningType(
    public val bit: Int,
) {
    WATER_TEMPERATURE(0x0001),
    FUEL_PRESSURE(0x0002),
    OIL_PRESSURE(0x0004),
    OIL_TEMPERATURE(0x0040),
}
