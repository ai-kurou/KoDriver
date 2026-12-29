package kurou.kodriver.domain.lmuwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_MINIMUM_METERS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehiclesData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsThreeWidePosition
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachThresholdsPreferencesRepository
import kotlin.math.abs

/** 同じ側の2台を、縦列ではなく横並びとみなす左右距離の差の下限（meters）。車幅より小さめに取る。 */
private const val SIDE_BY_SIDE_MINIMUM_SEPARATION_METERS = 1.5

/**
 * 周辺車両の位置から、自車を含むスリーワイドを判定して購読する。
 *
 * 車両接近と同じ端末の距離閾値を使う。自車が端の場合、外側の車両は内側の車両から左右の閾値以内であればよい
 * （自車からの距離は閾値を超えてよい）。
 */
public class ObserveLmuWindowsThreeWideUseCase(
    private val repository: LmuWindowsVehicleApproachRepository,
    private val thresholdsRepository: LmuWindowsVehicleApproachThresholdsPreferencesRepository,
) {
    public operator fun invoke(): Flow<LmuWindowsThreeWidePosition> =
        combine(
            repository.nearbyVehiclesStream(),
            thresholdsRepository.observeLongitudinalThresholdMeters(),
            thresholdsRepository.observeLateralThresholdMeters(),
            ::judge,
        )

    private fun judge(
        data: LmuWindowsNearbyVehiclesData,
        longitudinalThresholdMeters: Double,
        lateralThresholdMeters: Double,
    ): LmuWindowsThreeWidePosition {
        val (left, right) =
            data.vehicles
                .filter { abs(it.longitudinalMeters) < longitudinalThresholdMeters }
                .partition { it.lateralMeters < 0 }
        val adjacentLeft = left.hasAdjacentVehicle(lateralThresholdMeters)
        val adjacentRight = right.hasAdjacentVehicle(lateralThresholdMeters)
        return when {
            adjacentLeft && adjacentRight -> {
                LmuWindowsThreeWidePosition.CENTER
            }

            right.hasTwoAbreast(longitudinalThresholdMeters, lateralThresholdMeters) -> {
                LmuWindowsThreeWidePosition.LEFTMOST
            }

            left.hasTwoAbreast(longitudinalThresholdMeters, lateralThresholdMeters) -> {
                LmuWindowsThreeWidePosition.RIGHTMOST
            }

            else -> {
                LmuWindowsThreeWidePosition.NONE
            }
        }
    }

    private fun List<LmuWindowsNearbyVehicleData>.hasAdjacentVehicle(lateralThresholdMeters: Double): Boolean =
        any { it.isAdjacent(lateralThresholdMeters) }

    private fun List<LmuWindowsNearbyVehicleData>.hasTwoAbreast(
        longitudinalThresholdMeters: Double,
        lateralThresholdMeters: Double,
    ): Boolean {
        val separationRange = SIDE_BY_SIDE_MINIMUM_SEPARATION_METERS..lateralThresholdMeters
        return filter { it.isAdjacent(lateralThresholdMeters) }
            .any { inner ->
                any { outer ->
                    abs(outer.lateralMeters) - abs(inner.lateralMeters) in separationRange &&
                        abs(outer.longitudinalMeters - inner.longitudinalMeters) < longitudinalThresholdMeters
                }
            }
    }

    private fun LmuWindowsNearbyVehicleData.isAdjacent(lateralThresholdMeters: Double): Boolean =
        abs(lateralMeters) in LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_MINIMUM_METERS_DEFAULT..lateralThresholdMeters
}
