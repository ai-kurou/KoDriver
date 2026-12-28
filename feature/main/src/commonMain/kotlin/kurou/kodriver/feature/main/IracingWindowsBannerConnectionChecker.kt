package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow

/**
 * IracingWindowsBanner の接続状態を監視するインターフェース。
 */
internal interface IracingWindowsBannerConnectionChecker {
    public fun statusFlow(): Flow<ConnectionBannerVmStatus>
}
