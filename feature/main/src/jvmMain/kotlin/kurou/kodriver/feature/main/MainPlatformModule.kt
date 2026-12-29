package kurou.kodriver.feature.main

import kurou.kodriver.domain.iracingwindows.usecase.CheckIracingWindowsConnectionUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * main feature のプラットフォーム別バインド（expect は MainModule.kt）。
 * LMU / ACE / ACR / iRacing 接続バナー用の各 BannerConnectionChecker を
 * プラットフォーム別に提供する（JVM=共有メモリ経由、Android=KoDriver サーバーへの疎通確認）。
 */
public actual val mainPlatformModule: Module =
    module {
        factory<LmuWindowsBannerConnectionChecker> { LmuWindowsLocalBannerConnectionChecker(get()) }
        factory<AceWindowsBannerConnectionChecker> { AceWindowsLocalBannerConnectionChecker(get()) }
        factory<AcrWindowsBannerConnectionChecker> { AcrWindowsLocalBannerConnectionChecker(get()) }
        // iRacing の Repository は JVM（共有メモリ）にだけあるため、UseCase もここで提供する。
        factory { CheckIracingWindowsConnectionUseCase(get()) }
        factory<IracingWindowsBannerConnectionChecker> { IracingWindowsLocalBannerConnectionChecker(get()) }
    }
