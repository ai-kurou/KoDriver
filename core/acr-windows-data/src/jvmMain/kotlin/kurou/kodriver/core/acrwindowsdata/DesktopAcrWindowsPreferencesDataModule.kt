package kurou.kodriver.core.acrwindowsdata

import kurou.kodriver.core.acrwindowsdata.preferences.createAcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.core.acrwindowsdata.preferences.createAcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.core.acrwindowsdata.preferences.createAcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

/** Desktop 版の ACR 設定系バインド。 */
public fun desktopAcrWindowsPreferencesDataModule(directory: String): Module =
    module {
        single { AcrWindowsAutoReadoutSettingsResetter(get(), get(), get()) } bind AutoReadoutSettingsResetter::class
        single { createAcrWindowsTyrePressurePreferencesRepository(directory = directory) } binds
            arrayOf(
                AcrWindowsTyrePressurePreferencesRepository::class,
                AcrWindowsTyrePressureReadoutTextPreferencesRepository::class,
            )
        single<AcrWindowsRemainingDistancePreferencesRepository> {
            createAcrWindowsRemainingDistancePreferencesRepository(directory = directory)
        }
        single<AcrWindowsBrakeTemperaturePreferencesRepository> {
            createAcrWindowsBrakeTemperaturePreferencesRepository(directory = directory)
        }
    }
