package kurou.kodriver.domain.acrwindows.model

import kotlinx.serialization.Serializable

@Serializable
public data class AcrWindowsStatusData(
    val status: AcrWindowsStatusType,
)

/** Graphics 共有メモリの `status`（`AC_STATUS`）。ACR で実際にどの値になるかは未確認。 */
@Serializable
public enum class AcrWindowsStatusType(
    public val rawValue: Int,
) {
    OFF(0),
    REPLAY(1),
    LIVE(2),
    PAUSE(3),
    UNKNOWN(Int.MIN_VALUE),
    ;

    public companion object {
        public fun fromRaw(value: Int): AcrWindowsStatusType = entries.firstOrNull { it.rawValue == value } ?: UNKNOWN
    }
}
