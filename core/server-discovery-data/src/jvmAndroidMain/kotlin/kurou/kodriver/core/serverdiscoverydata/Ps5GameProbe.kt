package kurou.kodriver.core.serverdiscoverydata

import kurou.kodriver.domain.serverconnection.model.Ps5Game

/**
 * PS5 で特定のゲームが動いているかを確認する。ゲームごとに実装を用意する。
 * 確認できなかったことは、そのゲームが動いていないことを意味しない。
 */
internal interface Ps5GameProbe {
    /** この実装が確認するゲーム。 */
    val game: Ps5Game

    /** [ipAddress] の PS5 でゲームが動いていると確認できたとき true。 */
    suspend fun isRunning(ipAddress: String): Boolean
}
