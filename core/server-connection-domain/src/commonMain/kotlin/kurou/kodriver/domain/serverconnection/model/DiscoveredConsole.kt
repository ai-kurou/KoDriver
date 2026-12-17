package kurou.kodriver.domain.serverconnection.model

/**
 * LAN 内で検出した PS5 の表示名・接続先 IPアドレス・電源状態。
 */
public data class DiscoveredConsole(
    val hostName: String,
    val ipAddress: String,
    val status: DiscoveredConsoleStatus,
)

/** 検出時点の PS5 の電源状態。 */
public enum class DiscoveredConsoleStatus {
    /** 起動中。 */
    Ready,

    /** スタンバイ（休止モード）。 */
    Standby,
}
