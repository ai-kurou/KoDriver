package kurou.kodriver.feature.acewindowsdebugstatedetail

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsOverallPositionData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsCarGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsOverallPositionUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase

internal data class AceWindowsDebugStateUseCases(
    val observeFuel: ObserveAceWindowsFuelUseCase,
    val observeFlag: ObserveAceWindowsFlagUseCase,
    val observeStatus: ObserveAceWindowsStatusUseCase,
    val observeTyreCarcassTemperature: ObserveAceWindowsTyreCarcassTemperatureUseCase,
    val observeVehicleApproach: ObserveAceWindowsVehicleApproachUseCase,
    val observeBestLapTime: ObserveAceWindowsMyBestLapUseCase,
    val observeRemainingFuelLaps: ObserveAceWindowsRemainingFuelLapsUseCase,
    val observeGap: ObserveAceWindowsCarGapUseCase,
    val observeOverallPosition: ObserveAceWindowsOverallPositionUseCase,
    val observeBrakeTemperature: ObserveAceWindowsBrakeTemperatureUseCase,
    val observeFfbClipping: ObserveAceWindowsFfbClippingUseCase,
)

internal class AceWindowsDebugStateSource(
    scope: CoroutineScope,
    useCases: AceWindowsDebugStateUseCases,
    markCardsReceived: (Set<AceWindowsDebugStateCardKey>) -> Unit,
) {
    private val fuel: StateFlow<AceWindowsFuelData?> =
        useCases
            .observeFuel()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.FUEL_CONSUMPTION))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val flag: StateFlow<AceWindowsFlagData?> =
        useCases
            .observeFlag()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.FLAG_INFO))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val status: StateFlow<AceWindowsStatusData?> =
        useCases
            .observeStatus()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.VEHICLE_LOCATION))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val tyreCarcassTemperature: StateFlow<AceWindowsTyreCarcassTemperatureData?> =
        useCases
            .observeTyreCarcassTemperature()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.TYRE_CARCASS_TEMPERATURE))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val brakeTemperature: StateFlow<AceWindowsBrakeTemperatureData?> =
        useCases
            .observeBrakeTemperature()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.BRAKE_TEMPERATURE))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val ffbClipping: StateFlow<AceWindowsFfbClippingData?> =
        useCases
            .observeFfbClipping()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.FFB_CLIPPING))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val vehicleApproach: StateFlow<AceWindowsVehicleApproachData?> =
        useCases
            .observeVehicleApproach()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.SIDE_BY_SIDE_VEHICLES))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val bestLapTime: StateFlow<AceWindowsMyBestLapData?> =
        useCases
            .observeBestLapTime()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.BEST_LAP))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val remainingFuelLaps: StateFlow<AceWindowsRemainingFuelLapsData?> =
        useCases
            .observeRemainingFuelLaps()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.FUEL_CONSUMPTION))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val gap: StateFlow<AceWindowsCarGapData?> =
        useCases
            .observeGap()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.CAR_GAP))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val overallPosition: StateFlow<AceWindowsOverallPositionData?> =
        useCases
            .observeOverallPosition()
            .onEach {
                markCardsReceived(setOf(AceWindowsDebugStateCardKey.CAR_GAP))
            }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val base: StateFlow<AceWindowsDebugState> =
        combine(
            fuel,
            flag,
            status,
            bestLapTime,
            remainingFuelLaps,
        ) { fuel, flag, status, bestLapTime, remainingFuelLaps ->
            AceWindowsDebugState(
                fuel = fuel,
                flag = flag,
                status = status,
                bestLapTime = bestLapTime,
                remainingFuelLaps = remainingFuelLaps,
            )
        }.stateIn(scope, SharingStarted.Eagerly, AceWindowsDebugState())

    // combine の型付きオーバーロードは5引数までのため、温度とFFBは先にまとめる。
    private val temperatures =
        combine(tyreCarcassTemperature, brakeTemperature, ffbClipping, ::Triple)

    val state: StateFlow<AceWindowsDebugState> =
        combine(
            base,
            vehicleApproach,
            temperatures,
            gap,
            overallPosition,
        ) { base, vehicleApproach, (tyreCarcassTemperature, brakeTemperature, ffbClipping), gap, overallPosition ->
            base.copy(
                gap = gap,
                overallPosition = overallPosition,
                vehicleApproach = vehicleApproach,
                tyreCarcassTemperature = tyreCarcassTemperature,
                brakeTemperature = brakeTemperature,
                ffbClipping = ffbClipping,
            )
        }.stateIn(scope, SharingStarted.Eagerly, AceWindowsDebugState())
}
