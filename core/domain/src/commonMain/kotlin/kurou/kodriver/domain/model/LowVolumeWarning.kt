package kurou.kodriver.domain.model

/**
 * 読み上げが聞こえない状況の警告。[silentCause]があるときは音量値より優先し、[deviceVolume]と[soundVolume]はnullにする。
 * nullでない音量が警告対象の音量とその現在値を表す。
 */
public data class LowVolumeWarning(
    val deviceVolume: Int?,
    val soundVolume: Int?,
    val silentCause: SilentOutputCause? = null,
)
