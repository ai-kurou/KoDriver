package kurou.kodriver.core.acrwindowsdata

import kurou.kodriver.core.acrwindowsdata.preferences.createAcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

/** Desktop 版の ACR 設定系バインド。 */
public fun desktopAcrWindowsPreferencesDataModule(directory: String): Module =
    module {
        single { AcrWindowsAutoReadoutSettingsResetter(get()) } bind AutoReadoutSettingsResetter::class
        single<AcrWindowsBrakeTemperaturePreferencesRepository> {
            createAcrWindowsBrakeTemperaturePreferencesRepository(directory = directory)
        }
    }
