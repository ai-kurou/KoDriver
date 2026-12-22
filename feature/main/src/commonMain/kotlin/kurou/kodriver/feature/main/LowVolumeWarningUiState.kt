package kurou.kodriver.feature.main

/** 音量が十分でも読み上げが聞こえない、端末側の無音の原因（app:shared が domain に依存しないための表示用）。 */
public enum class SilentOutputReason {
    NoOutputDevice,
    Muted,
}

/** app:shared に渡す音量警告の表示状態。 */
public sealed interface LowVolumeWarningUiState {
    /** 警告を表示しない（警告なし、または閉じた状態）。 */
    public data object Hidden : LowVolumeWarningUiState

    /** 端末側の無音の原因を表示する。 */
    public data class Silent(
        val reason: SilentOutputReason,
    ) : LowVolumeWarningUiState

    /** 低い音量を表示する。nullでない音量が警告対象で、少なくとも一方はnullでない。 */
    public data class LowVolume(
        val deviceVolume: Int?,
        val soundVolume: Int?,
    ) : LowVolumeWarningUiState
}

public val LowVolumeWarningUiState.isVisible: Boolean get() = this !is LowVolumeWarningUiState.Hidden
