package kurou.kodriver.feature.main

import kurou.kodriver.domain.acrwindows.usecase.CheckAcrWindowsConnectionUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * main feature のプラットフォーム別バインド（expect は MainModule.kt）。
 * LMU / ACE / ACR 接続バナー用の各 BannerConnectionChecker を
 * プラットフォーム別に提供する（JVM=共有メモリ経由、Android=KoDriver サーバーへの疎通確認）。
 */
public actual val mainPlatformModule: Module =
    module {
        factory<LmuBannerConnectionChecker> { LmuWindowsBannerConnectionChecker(get()) }
        factory<AceBannerConnectionChecker> { AceWindowsBannerConnectionChecker(get()) }
        // ACR の Repository は Desktop にしか登録しないため、UseCase も mainModule ではなくここで生成する。
        factory<AcrBannerConnectionChecker> {
            AcrWindowsBannerConnectionChecker(CheckAcrWindowsConnectionUseCase(get()))
        }
    }
