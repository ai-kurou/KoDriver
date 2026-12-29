package kurou.kodriver.feature.main

import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * main feature のプラットフォーム別バインド（expect は MainModule.kt）。
 * LMU / ACE / ACR / iRacing 接続バナー用の各 BannerConnectionChecker を
 * プラットフォーム別に提供する（JVM=共有メモリ経由、Android=KoDriver サーバーへの疎通確認）。
 */
public actual val mainPlatformModule: Module =
    module {
        factory<LmuWindowsBannerConnectionChecker> { LmuWindowsServerBannerConnectionChecker(get(), get()) }
        factory<AceWindowsBannerConnectionChecker> { AceWindowsServerBannerConnectionChecker(get(), get()) }
        factory<AcrWindowsBannerConnectionChecker> { AcrWindowsServerBannerConnectionChecker(get(), get()) }
        factory<IracingWindowsBannerConnectionChecker> { IracingWindowsServerBannerConnectionChecker(get(), get()) }
    }
