package kurou.kodriver.feature.main

/** 音量が十分でも読み上げが聞こえない、端末側の無音の原因（app:shared が domain に依存しないための表示用）。 */
public enum class SilentOutputReason {
    NoOutputDevice,
    Muted,
}

/** app:shared に渡す音量警告の表示状態。[silentReason]があるときは音量値より優先して表示する。 */
public data class LowVolumeWarningUiState(
    val deviceVolume: Int? = null,
    val soundVolume: Int? = null,
    val silentReason: SilentOutputReason? = null,
) {
    val isVisible: Boolean get() = deviceVolume != null || soundVolume != null || silentReason != null
}
