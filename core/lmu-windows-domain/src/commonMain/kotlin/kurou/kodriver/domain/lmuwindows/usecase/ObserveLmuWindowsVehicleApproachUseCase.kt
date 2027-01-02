package kurou.kodriver.domain.lmuwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_MINIMUM_METERS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehiclesData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsThreeWidePosition
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleApproachData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachThresholdsPreferencesRepository
import kurou.kodriver.domain.model.LateralDistanceMeters
import kotlin.math.abs

/** 同じ側の2台を、縦列ではなく横並びとみなす左右距離の差の下限（meters）。車幅より小さめに取る。 */
private const val SIDE_BY_SIDE_MINIMUM_SEPARATION_METERS = 1.5

/**
 * 周辺車両の位置に、この端末に保存された距離閾値を適用して並走状態とスリーワイドを購読する。
 *
 * スリーワイドで自車が中央の場合は、左右の車両どうしの前後の差も前後の閾値未満であることを条件にする。
 * 自車が端の場合、外側の車両は内側の車両から左右の閾値以内であればよい（自車からの距離は閾値を超えてよい）。
 */
public class ObserveLmuWindowsVehicleApproachUseCase(
    private val repository: LmuWindowsVehicleApproachRepository,
    private val thresholdsRepository: LmuWindowsVehicleApproachThresholdsPreferencesRepository,
) {
    public operator fun invoke(): Flow<LmuWindowsVehicleApproachData> =
        combine(
            repository.nearbyVehiclesStream(),
            thresholdsRepository.observeLongitudinalThresholdMeters(),
            thresholdsRepository.observeLateralThresholdMeters(),
            ::judgeSideBySide,
        )

    private fun judgeSideBySide(
        data: LmuWindowsNearbyVehiclesData,
        longitudinalThresholdMeters: Double,
        lateralThresholdMeters: Double,
    ): LmuWindowsVehicleApproachData {
        val lateralRange = LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_MINIMUM_METERS_DEFAULT..lateralThresholdMeters
        val (overlappingLeft, overlappingRight) =
            data.vehicles
                .filter { abs(it.longitudinalMeters) < longitudinalThresholdMeters }
                .partition { it.lateralMeters < 0 }
        val left = overlappingLeft.filter { abs(it.lateralMeters) in lateralRange }
        val right = overlappingRight.filter { abs(it.lateralMeters) in lateralRange }
        val threeWidePosition =
            when {
                isSandwiched(left, right, longitudinalThresholdMeters) -> {
                    LmuWindowsThreeWidePosition.CENTER
                }

                hasTwoAbreast(right, overlappingRight, longitudinalThresholdMeters, lateralThresholdMeters) -> {
                    LmuWindowsThreeWidePosition.LEFTMOST
                }

                hasTwoAbreast(left, overlappingLeft, longitudinalThresholdMeters, lateralThresholdMeters) -> {
                    LmuWindowsThreeWidePosition.RIGHTMOST
                }

                else -> {
                    LmuWindowsThreeWidePosition.NONE
                }
            }
        return LmuWindowsVehicleApproachData(
            sideBySideLeftVehicleIds = left.mapTo(mutableSetOf()) { it.vehicleId },
            sideBySideRightVehicleIds = right.mapTo(mutableSetOf()) { it.vehicleId },
            lateralDistanceLeftMeters = nearestLateralDistance(left),
            lateralDistanceRightMeters = nearestLateralDistance(right),
            threeWidePosition = threeWidePosition,
        )
    }

    /** 左右の並走車両に、互いも前後で重なっている組があるかを返す。 */
    private fun isSandwiched(
        left: List<LmuWindowsNearbyVehicleData>,
        right: List<LmuWindowsNearbyVehicleData>,
        longitudinalThresholdMeters: Double,
    ): Boolean =
        left.any { leftVehicle ->
            right.any { abs(it.longitudinalMeters - leftVehicle.longitudinalMeters) < longitudinalThresholdMeters }
        }

    /** [inner]（自車と並走中の車両）の外側に、もう1台が横並びになっているかを返す。 */
    private fun hasTwoAbreast(
        inner: List<LmuWindowsNearbyVehicleData>,
        overlapping: List<LmuWindowsNearbyVehicleData>,
        longitudinalThresholdMeters: Double,
        lateralThresholdMeters: Double,
    ): Boolean {
        val separationRange = SIDE_BY_SIDE_MINIMUM_SEPARATION_METERS..lateralThresholdMeters
        return inner.any { innerVehicle ->
            overlapping.any { outer ->
                abs(outer.lateralMeters) - abs(innerVehicle.lateralMeters) in separationRange &&
                    abs(outer.longitudinalMeters - innerVehicle.longitudinalMeters) < longitudinalThresholdMeters
            }
        }
    }

    private fun nearestLateralDistance(vehicles: List<LmuWindowsNearbyVehicleData>): LateralDistanceMeters =
        LateralDistanceMeters(vehicles.minOfOrNull { abs(it.lateralMeters) } ?: Double.MAX_VALUE)
}
