package kurou.kodriver.core.iracingwindowsdata

import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsFlagPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * iRacing の設定系 Repository と自動読み上げ設定の初期化処理をバインドする。
 * [directory] は DataStore の保存先（Desktop はホーム配下、Android は `filesDir`）。
 */
public fun iracingWindowsPreferencesDataModule(directory: String): Module =
    module {
        single {
            IracingWindowsAutoReadoutSettingsResetter(
                flagPreferencesRepository = get(),
                flagReadoutTextPreferencesRepository = get(),
            )
        } bind AutoReadoutSettingsResetter::class
        single<IracingWindowsFlagPreferencesRepository> {
            createIracingWindowsFlagPreferencesRepository(directory = directory)
        }
        single<IracingWindowsFlagReadoutTextPreferencesRepository> {
            createIracingWindowsFlagReadoutTextPreferencesRepository(directory = directory)
        }
    }
