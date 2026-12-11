package kurou.kodriver.domain.telemetrylog.model

/** テレメトリログに保存する読み上げの起点を表す。 */
public enum class NarrationSource(
    public val id: String,
) {
    /** 自動読み上げ。 */
    AUTO("auto"),

    /** 手動読み上げ。 */
    MANUAL("manual"),

    /** 音声認識の発話による読み上げ。優先度判定などの扱いは手動読み上げと同じ。 */
    VOICE("voice"),
    ;

    public companion object {
        public fun fromId(id: String): NarrationSource? = entries.firstOrNull { it.id == id }
    }
}
