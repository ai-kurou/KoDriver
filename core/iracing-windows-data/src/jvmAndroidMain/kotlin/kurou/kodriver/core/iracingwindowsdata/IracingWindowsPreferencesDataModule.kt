package kurou.kodriver.core.iracingwindowsdata

import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsFfbClippingPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsFlagPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsIncidentPointPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsMyBestLapPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsPitLimiterPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.core.iracingwindowsdata.preferences.createIracingWindowsVehicleApproachReadoutTextPreferencesRepository
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFfbClippingPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository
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
                vehicleApproachPreferencesRepository = get(),
                vehicleApproachReadoutTextPreferencesRepository = get(),
                myBestLapPreferencesRepository = get(),
                incidentPointPreferencesRepository = get(),
                remainingFuelPreferencesRepository = get(),
                engineWarningPreferencesRepository = get(),
                remainingFuelLapsPreferencesRepository = get(),
                ffbClippingPreferencesRepository = get(),
                pitLimiterPreferencesRepository = get(),
            )
        } bind AutoReadoutSettingsResetter::class
        single<IracingWindowsEngineWarningPreferencesRepository> {
            createIracingWindowsEngineWarningPreferencesRepository(directory = directory)
        }
        single<IracingWindowsFfbClippingPreferencesRepository> {
            createIracingWindowsFfbClippingPreferencesRepository(directory = directory)
        }
        single<IracingWindowsFlagPreferencesRepository> {
            createIracingWindowsFlagPreferencesRepository(directory = directory)
        }
        single<IracingWindowsFlagReadoutTextPreferencesRepository> {
            createIracingWindowsFlagReadoutTextPreferencesRepository(directory = directory)
        }
        single<IracingWindowsIncidentPointPreferencesRepository> {
            createIracingWindowsIncidentPointPreferencesRepository(directory = directory)
        }
        single<IracingWindowsMyBestLapPreferencesRepository> {
            createIracingWindowsMyBestLapPreferencesRepository(directory = directory)
        }
        single<IracingWindowsPitLimiterPreferencesRepository> {
            createIracingWindowsPitLimiterPreferencesRepository(directory = directory)
        }
        single<IracingWindowsRemainingFuelLapsPreferencesRepository> {
            createIracingWindowsRemainingFuelLapsPreferencesRepository(directory = directory)
        }
        single<IracingWindowsRemainingFuelPreferencesRepository> {
            createIracingWindowsRemainingFuelPreferencesRepository(directory = directory)
        }
        single<IracingWindowsVehicleApproachPreferencesRepository> {
            createIracingWindowsVehicleApproachPreferencesRepository(directory = directory)
        }
        single<IracingWindowsVehicleApproachReadoutTextPreferencesRepository> {
            createIracingWindowsVehicleApproachReadoutTextPreferencesRepository(directory = directory)
        }
    }
