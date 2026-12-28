package kurou.kodriver

import io.ktor.server.routing.Route
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator

internal fun Route.aceWindowsRoutes(useCases: KoDriverServerUseCases) {
    telemetryWebSocket(KoDriverServerFeature.FUEL, Simulator.AceWindows, distinct = false) {
        useCases.aceWindows.observeAceWindowsFuel()
    }
    telemetryWebSocket(KoDriverServerFeature.FLAGS, Simulator.AceWindows) {
        useCases.aceWindows.observeAceWindowsFlag()
    }
    telemetryWebSocket(KoDriverServerFeature.STATUS, Simulator.AceWindows, distinct = false) {
        useCases.aceWindows.observeAceWindowsStatus()
    }
    telemetryWebSocket(KoDriverServerFeature.TYRE_CARCASS_TEMPERATURE, Simulator.AceWindows, distinct = false) {
        useCases.aceWindows.observeAceWindowsTyreCarcassTemperature()
    }
    telemetryWebSocket(KoDriverServerFeature.BRAKE_TEMPERATURE, Simulator.AceWindows, distinct = false) {
        useCases.aceWindows.observeAceWindowsBrakeTemperature()
    }
    telemetryWebSocket(KoDriverServerFeature.VEHICLE_APPROACH, Simulator.AceWindows) {
        useCases.aceWindows.observeAceWindowsVehicleApproach()
    }
    telemetryWebSocket(KoDriverServerFeature.MY_BEST_LAP, Simulator.AceWindows) {
        useCases.aceWindows.observeAceWindowsMyBestLap()
    }
    telemetryWebSocket(KoDriverServerFeature.REMAINING_FUEL_LAPS, Simulator.AceWindows, distinct = false) {
        useCases.aceWindows.observeAceWindowsRemainingFuelLaps()
    }
    telemetryWebSocket(KoDriverServerFeature.CAR_GAP, Simulator.AceWindows, distinct = false) {
        useCases.aceWindows.observeAceWindowsCarGap()
    }
    telemetryWebSocket(KoDriverServerFeature.OVERALL_POSITION, Simulator.AceWindows, distinct = false) {
        useCases.aceWindows.observeAceWindowsOverallPosition()
    }
    telemetryWebSocket(KoDriverServerFeature.FFB_CLIPPING, Simulator.AceWindows) {
        useCases.aceWindows.observeAceWindowsFfbClipping()
    }
}
