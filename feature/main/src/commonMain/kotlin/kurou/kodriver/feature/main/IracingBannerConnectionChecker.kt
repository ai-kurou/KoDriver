package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow

/**
 * IracingBanner の接続状態を監視する実装。
 */
internal interface IracingBannerConnectionChecker {
    public fun statusFlow(): Flow<ConnectionBannerVmStatus>
}
