package kurou.kodriver.domain.serverconnection.model

/**
 * LAN 内で検出した PS5 の表示名・接続先 IPアドレス・電源状態。
 *
 * [isGt7Running] は、GT7 がテレメトリを返すことを確認できたときだけ true になる。
 * 確認できなかった場合や確認前は false で、GT7 が動いていないことを意味しない。
 */
public data class DiscoveredConsole(
    val hostName: String,
    val ipAddress: String,
    val status: DiscoveredConsoleStatus,
    val isGt7Running: Boolean = false,
)

/** 検出時点の PS5 の電源状態。 */
public enum class DiscoveredConsoleStatus {
    /** 起動中。 */
    Ready,

    /** スタンバイ（休止モード）。 */
    Standby,
}
