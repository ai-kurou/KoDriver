package kurou.kodriver.domain.model

public enum class KoDriverServerFeature(
    private val pathSegment: String,
) {
    TELEMETRY(pathSegment = "telemetry"),
    FLAGS(pathSegment = "flags"),
    VEHICLE_APPROACH(pathSegment = "vehicle_approach"),
    DAMAGE(pathSegment = "damage"),
    TYRE_CARCASS_TEMPERATURE(pathSegment = "tyre_carcass_temperature"),
    BRAKE_WEAR(pathSegment = "brake_wear"),
    BRAKE_TEMPERATURE(pathSegment = "brake_temperature"),
    VEHICLE_CLASS(pathSegment = "vehicle_class"),
    TYRE_WEAR(pathSegment = "tyre_wear"),
    MY_BEST_LAP(pathSegment = "my_best_lap"),
    VIRTUAL_ENERGY(pathSegment = "virtual_energy"),
    FUEL(pathSegment = "fuel"),
    STATUS(pathSegment = "status"),
    PIT_STATUS(pathSegment = "pit_status"),
    TYRE_DETACHED(pathSegment = "tyre_detached"),
    CAR_GAP(pathSegment = "car_gap"),
    OVERALL_POSITION(pathSegment = "overall_position"),
    CLASS_CAR_GAP(pathSegment = "class_car_gap"),
    REMAINING_FUEL_LAPS(pathSegment = "remaining_fuel_laps"),
    FFB_CLIPPING(pathSegment = "ffb_clipping"),
    VEHICLE(pathSegment = "vehicle"),
    STAGE_PROGRESS(pathSegment = "stage_progress"),
    ;

    public fun webSocketPath(simulator: Simulator): String = "/ws/${simulator.id}/$pathSegment"
}
