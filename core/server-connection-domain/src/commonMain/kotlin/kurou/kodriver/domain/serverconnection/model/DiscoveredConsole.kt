package kurou.kodriver.domain.serverconnection.model

/**
 * LAN 内で検出した PS5 の表示名・接続先 IPアドレス・電源状態。
 *
 * [runningGames] は、PS5 上でそのゲームが動いていると確認できたものだけを持つ。
 * 確認できなかった場合や確認前は含まれず、そのゲームが動いていないことを意味しない。
 */
public data class DiscoveredConsole(
    val hostName: String,
    val ipAddress: String,
    val status: DiscoveredConsoleStatus,
    val runningGames: Set<Ps5Game> = emptySet(),
)

/** PS5 上で動いているかを確認できるゲーム。対応ゲームを増やすときはここに追加する。 */
public enum class Ps5Game {
    /** Gran Turismo 7。 */
    Gt7,
}

/** 検出時点の PS5 の電源状態。 */
public enum class DiscoveredConsoleStatus {
    /** 起動中。 */
    Ready,

    /** スタンバイ（休止モード）。 */
    Standby,
}
