package kurou.kodriver.core.acewindowsdata

import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsFfbClippingPreferencesRepository
import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsFlagPreferencesRepository
import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsMyBestLapPreferencesRepository
import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsTyreTemperaturePreferencesRepository
import kurou.kodriver.core.acewindowsdata.preferences.createAceWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsTyreTemperaturePreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Desktop 版の AceWindows 設定系バインド（LongMethod 対策）。
 */
public fun desktopAceWindowsPreferencesDataModule(directory: String): Module =
    module {
        single {
            AceWindowsAutoReadoutSettingsResetter(
                brakeTemperaturePreferencesRepository = get(),
                ffbClippingPreferencesRepository = get(),
                flagPreferencesRepository = get(),
                flagReadoutTextPreferencesRepository = get(),
                myBestLapPreferencesRepository = get(),
                remainingFuelLapsPreferencesRepository = get(),
                remainingFuelPreferencesRepository = get(),
                tyreTemperaturePreferencesRepository = get(),
                vehicleApproachPreferencesRepository = get(),
            )
        } bind AutoReadoutSettingsResetter::class
        single<AceWindowsMyBestLapPreferencesRepository> {
            createAceWindowsMyBestLapPreferencesRepository(directory = directory)
        }
        single<AceWindowsRemainingFuelPreferencesRepository> {
            createAceWindowsRemainingFuelPreferencesRepository(directory = directory)
        }
        single<AceWindowsRemainingFuelLapsPreferencesRepository> {
            createAceWindowsRemainingFuelLapsPreferencesRepository(directory = directory)
        }
        single<AceWindowsFlagPreferencesRepository> {
            createAceWindowsFlagPreferencesRepository(directory = directory)
        }
        single<AceWindowsFlagReadoutTextPreferencesRepository> {
            createAceWindowsFlagReadoutTextPreferencesRepository(directory = directory)
        }
        single<AceWindowsTyreTemperaturePreferencesRepository> {
            createAceWindowsTyreTemperaturePreferencesRepository(directory = directory)
        }
        single<AceWindowsBrakeTemperaturePreferencesRepository> {
            createAceWindowsBrakeTemperaturePreferencesRepository(directory = directory)
        }
        single<AceWindowsFfbClippingPreferencesRepository> {
            createAceWindowsFfbClippingPreferencesRepository(directory = directory)
        }
        single<AceWindowsVehicleApproachPreferencesRepository> {
            createAceWindowsVehicleApproachPreferencesRepository(directory = directory)
        }
    }
