package kurou.kodriver.domain.model

/** 読み上げが聞こえない状況の警告。音量が低い場合と、端末側の無音の場合のどちらか一方だけを表す。 */
public sealed interface LowVolumeWarning {
    /** 音量が十分でも端末側の原因で読み上げが聞こえない。 */
    public data class Silent(
        val cause: SilentOutputCause,
    ) : LowVolumeWarning

    /** 警告対象の音量の現在値。nullでない音量が警告対象で、少なくとも一方はnullでない。 */
    public data class LowVolume(
        val deviceVolume: Int?,
        val soundVolume: Int?,
    ) : LowVolumeWarning
}
