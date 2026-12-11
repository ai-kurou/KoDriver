package kurou.kodriver.core.acrwindowsdata

import android.content.Context
import kurou.kodriver.core.acrwindowsdata.preferences.createAcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.core.acrwindowsdata.preferences.createAcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.core.acrwindowsdata.preferences.createAcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.core.acrwindowsdata.websocket.WebSocketAcrWindowsStageProgressRepository
import kurou.kodriver.core.acrwindowsdata.websocket.WebSocketAcrWindowsStatusRepository
import kurou.kodriver.core.acrwindowsdata.websocket.WebSocketAcrWindowsVehicleRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Android 版の ACR の Repository バインド。走行情報は KoDriver サーバーの WebSocket から受信し、設定は端末に保存する。
 */
public fun androidAcrWindowsDataModule(context: Context): Module =
    module {
        single { AcrWindowsAutoReadoutSettingsResetter(get(), get(), get()) } bind AutoReadoutSettingsResetter::class
        single { createAcrWindowsTyrePressurePreferencesRepository(context.filesDir.absolutePath) } binds
            arrayOf(
                AcrWindowsTyrePressurePreferencesRepository::class,
                AcrWindowsTyrePressureReadoutTextPreferencesRepository::class,
            )
        single<AcrWindowsRemainingDistancePreferencesRepository> {
            createAcrWindowsRemainingDistancePreferencesRepository(context.filesDir.absolutePath)
        }
        single<AcrWindowsBrakeTemperaturePreferencesRepository> {
            createAcrWindowsBrakeTemperaturePreferencesRepository(context.filesDir.absolutePath)
        }
        single<AcrWindowsVehicleRepository> {
            WebSocketAcrWindowsVehicleRepository(serverIpRepository = get(), client = get())
        }
        single<AcrWindowsStageProgressRepository> {
            WebSocketAcrWindowsStageProgressRepository(serverIpRepository = get(), client = get())
        }
        single<AcrWindowsStatusRepository> {
            WebSocketAcrWindowsStatusRepository(serverIpRepository = get(), client = get())
        }
    }
