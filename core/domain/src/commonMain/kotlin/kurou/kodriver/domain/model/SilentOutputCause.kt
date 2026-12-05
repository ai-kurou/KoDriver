package kurou.kodriver.domain.model

/** 音量が十分でも読み上げが聞こえなくなる、端末側の無音の原因。 */
public enum class SilentOutputCause {
    /** 音声の出力先（スピーカー・イヤホンなど）が1つも無い。 */
    NoOutputDevice,

    /** メディア音量がミュートされている。 */
    Muted,
}
