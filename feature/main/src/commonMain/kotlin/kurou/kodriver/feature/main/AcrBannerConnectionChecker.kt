package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow

/**
 * AcrBanner の接続状態を監視する実装。
 */
internal interface AcrBannerConnectionChecker {
    public fun statusFlow(): Flow<ConnectionBannerVmStatus>
}
