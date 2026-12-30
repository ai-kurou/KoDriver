package kurou.kodriver.core.designsystem

import androidx.compose.runtime.Composable
import kurou.kodriver.core.designsystem.generated.resources.Res
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_black_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_black_white_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_blue_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_checkered_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_green_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_orange_circle_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_red_yellow_stripes_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_white_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ace_yellow_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_blue_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_brake_temperature
import kurou.kodriver.core.designsystem.generated.resources.readout_item_brake_wear
import kurou.kodriver.core.designsystem.generated.resources.readout_item_engine_warning
import kurou.kodriver.core.designsystem.generated.resources.readout_item_ffb_clipping
import kurou.kodriver.core.designsystem.generated.resources.readout_item_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_full_course_yellow
import kurou.kodriver.core.designsystem.generated.resources.readout_item_incident_point
import kurou.kodriver.core.designsystem.generated.resources.readout_item_iracing_caution_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_iracing_debris_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_iracing_disqualify_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_iracing_repair_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_my_best_lap
import kurou.kodriver.core.designsystem.generated.resources.readout_item_overheat
import kurou.kodriver.core.designsystem.generated.resources.readout_item_part_detached
import kurou.kodriver.core.designsystem.generated.resources.readout_item_pit_limiter
import kurou.kodriver.core.designsystem.generated.resources.readout_item_pit_timing
import kurou.kodriver.core.designsystem.generated.resources.readout_item_red_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_remaining_distance
import kurou.kodriver.core.designsystem.generated.resources.readout_item_remaining_fuel
import kurou.kodriver.core.designsystem.generated.resources.readout_item_remaining_fuel_laps
import kurou.kodriver.core.designsystem.generated.resources.readout_item_remaining_virtual_energy
import kurou.kodriver.core.designsystem.generated.resources.readout_item_sector_yellow_flag
import kurou.kodriver.core.designsystem.generated.resources.readout_item_tyre_low_warning
import kurou.kodriver.core.designsystem.generated.resources.readout_item_tyre_overheat_warning
import kurou.kodriver.core.designsystem.generated.resources.readout_item_tyre_pressure
import kurou.kodriver.core.designsystem.generated.resources.readout_item_tyre_temperature
import kurou.kodriver.core.designsystem.generated.resources.readout_item_tyre_wear
import kurou.kodriver.core.designsystem.generated.resources.readout_item_vehicle_approach
import kurou.kodriver.core.designsystem.generated.resources.readout_item_vehicle_approach_start_readout
import kurou.kodriver.core.designsystem.generated.resources.readout_item_vehicle_approach_sustained
import kurou.kodriver.core.designsystem.generated.resources.readout_item_vehicle_damage
import org.jetbrains.compose.resources.stringResource

@Composable
private fun aceFlagDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "ace_windows_auto_white_flag" -> {
            stringResource(Res.string.readout_item_ace_white_flag)
        }

        "ace_windows_auto_green_flag" -> {
            stringResource(Res.string.readout_item_ace_green_flag)
        }

        "ace_windows_auto_blue_flag" -> {
            stringResource(Res.string.readout_item_ace_blue_flag)
        }

        "ace_windows_auto_yellow_flag" -> {
            stringResource(Res.string.readout_item_ace_yellow_flag)
        }

        "ace_windows_auto_black_flag" -> {
            stringResource(Res.string.readout_item_ace_black_flag)
        }

        "ace_windows_auto_black_white_flag" -> {
            stringResource(Res.string.readout_item_ace_black_white_flag)
        }

        "ace_windows_auto_checkered_flag" -> {
            stringResource(Res.string.readout_item_ace_checkered_flag)
        }

        "ace_windows_auto_orange_circle_flag" -> {
            stringResource(Res.string.readout_item_ace_orange_circle_flag)
        }

        "ace_windows_auto_red_yellow_stripes_flag" -> {
            stringResource(Res.string.readout_item_ace_red_yellow_stripes_flag)
        }

        else -> {
            null
        }
    }

@Composable
private fun iracingFlagDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "iracing_windows_auto_checkered_flag" -> stringResource(Res.string.readout_item_ace_checkered_flag)
        "iracing_windows_auto_white_flag" -> stringResource(Res.string.readout_item_ace_white_flag)
        "iracing_windows_auto_green_flag" -> stringResource(Res.string.readout_item_ace_green_flag)
        "iracing_windows_auto_yellow_flag" -> stringResource(Res.string.readout_item_ace_yellow_flag)
        "iracing_windows_auto_red_flag" -> stringResource(Res.string.readout_item_red_flag)
        "iracing_windows_auto_blue_flag" -> stringResource(Res.string.readout_item_ace_blue_flag)
        "iracing_windows_auto_debris_flag" -> stringResource(Res.string.readout_item_iracing_debris_flag)
        "iracing_windows_auto_caution_flag" -> stringResource(Res.string.readout_item_iracing_caution_flag)
        "iracing_windows_auto_black_flag" -> stringResource(Res.string.readout_item_ace_black_flag)
        "iracing_windows_auto_disqualify_flag" -> stringResource(Res.string.readout_item_iracing_disqualify_flag)
        "iracing_windows_auto_repair_flag" -> stringResource(Res.string.readout_item_iracing_repair_flag)
        else -> null
    }

@Composable
private fun flagDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "lmu_windows_auto_flag", "ace_windows_auto_flag" -> stringResource(Res.string.readout_item_flag)
        "iracing_windows_auto_flag" -> stringResource(Res.string.readout_item_flag)
        "lmu_windows_auto_blue_flag" -> stringResource(Res.string.readout_item_blue_flag)
        "lmu_windows_auto_sector_yellow_flag" -> stringResource(Res.string.readout_item_sector_yellow_flag)
        "lmu_windows_auto_full_course_yellow" -> stringResource(Res.string.readout_item_full_course_yellow)
        "lmu_windows_auto_red_flag", "ace_windows_auto_red_flag" -> stringResource(Res.string.readout_item_red_flag)
        else -> aceFlagDisplayName(readoutItemKeyValue) ?: iracingFlagDisplayName(readoutItemKeyValue)
    }

@Composable
private fun vehicleApproachDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "lmu_windows_auto_vehicle_approach",
        "ace_windows_auto_vehicle_approach",
        "iracing_windows_auto_vehicle_approach",
        -> {
            stringResource(Res.string.readout_item_vehicle_approach)
        }

        "lmu_windows_auto_vehicle_approach_sustained", "iracing_windows_auto_vehicle_approach_sustained" -> {
            stringResource(Res.string.readout_item_vehicle_approach_sustained)
        }

        "lmu_windows_auto_vehicle_approach_start_readout",
        "iracing_windows_auto_vehicle_approach_start_readout",
        -> {
            stringResource(Res.string.readout_item_vehicle_approach_start_readout)
        }

        else -> {
            null
        }
    }

@Composable
private fun tyreDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "lmu_windows_auto_tyre_temperature", "gt7_ps5_auto_tyre_temperature", "ace_windows_auto_tyre_temperature" -> {
            stringResource(Res.string.readout_item_tyre_temperature)
        }

        "lmu_windows_auto_tyre_temperature_overheat_warning" -> {
            stringResource(Res.string.readout_item_tyre_overheat_warning)
        }

        "acr_windows_auto_tyre_pressure" -> {
            stringResource(Res.string.readout_item_tyre_pressure)
        }

        "lmu_windows_auto_tyre_temperature_low_warning" -> {
            stringResource(Res.string.readout_item_tyre_low_warning)
        }

        else -> {
            null
        }
    }

@Composable
private fun vehicleDamageDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "lmu_windows_auto_vehicle_damage" -> stringResource(Res.string.readout_item_vehicle_damage)
        "lmu_windows_auto_overheat" -> stringResource(Res.string.readout_item_overheat)
        "lmu_windows_auto_part_detached" -> stringResource(Res.string.readout_item_part_detached)
        else -> null
    }

/** 主に LMU の、サブ項目を持たない単独の設定項目（ピットタイミング・バーチャルエネルギー残量・タイヤ摩耗など）。ブレーキ温度は ACE と共有する。 */
@Composable
private fun lmuStandaloneDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "lmu_windows_auto_pit_timing" -> {
            stringResource(Res.string.readout_item_pit_timing)
        }

        "lmu_windows_auto_remaining_virtual_energy" -> {
            stringResource(Res.string.readout_item_remaining_virtual_energy)
        }

        "lmu_windows_auto_remaining_fuel" -> {
            stringResource(Res.string.readout_item_remaining_fuel)
        }

        "lmu_windows_auto_tyre_wear" -> {
            stringResource(Res.string.readout_item_tyre_wear)
        }

        "lmu_windows_auto_brake_temperature",
        "ace_windows_auto_brake_temperature",
        "acr_windows_auto_brake_temperature",
        -> {
            stringResource(
                Res.string.readout_item_brake_temperature,
            )
        }

        "lmu_windows_auto_brake_wear" -> {
            stringResource(Res.string.readout_item_brake_wear)
        }

        else -> {
            null
        }
    }

/** ACE・LMU・iRacing で共有する FFB 関連の項目。 */
@Composable
private fun aceWindowsStandaloneDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "ace_windows_auto_ffb_clipping",
        "lmu_windows_auto_ffb_clipping",
        "iracing_windows_auto_ffb_clipping",
        -> {
            stringResource(Res.string.readout_item_ffb_clipping)
        }

        "iracing_windows_auto_pit_limiter" -> {
            stringResource(Res.string.readout_item_pit_limiter)
        }

        else -> {
            null
        }
    }

/** ACR 固有の項目。 */
@Composable
private fun acrWindowsStandaloneDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "acr_windows_auto_remaining_distance" -> {
            stringResource(Res.string.readout_item_remaining_distance)
        }

        else -> {
            null
        }
    }

/** iRacing 固有の項目。 */
@Composable
private fun iracingWindowsStandaloneDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "iracing_windows_auto_engine_warning" -> {
            stringResource(Res.string.readout_item_engine_warning)
        }

        "iracing_windows_auto_incident_point" -> {
            stringResource(Res.string.readout_item_incident_point)
        }

        else -> {
            null
        }
    }

/** LMU・GT7・ACE・iRacing をまたいで存在する自己ベストラップ・燃料関連の項目。 */
@Composable
private fun bestLapAndFuelDisplayName(readoutItemKeyValue: String): String? =
    when (readoutItemKeyValue) {
        "lmu_windows_auto_my_best_lap",
        "gt7_ps5_auto_my_best_lap",
        "ace_windows_auto_my_best_lap",
        "iracing_windows_auto_my_best_lap",
        -> {
            stringResource(Res.string.readout_item_my_best_lap)
        }

        "gt7_ps5_auto_remaining_fuel_laps",
        "ace_windows_auto_remaining_fuel_laps",
        "iracing_windows_auto_remaining_fuel_laps",
        -> {
            stringResource(Res.string.readout_item_remaining_fuel_laps)
        }

        "gt7_ps5_auto_remaining_fuel",
        "ace_windows_auto_remaining_fuel",
        "iracing_windows_auto_remaining_fuel",
        -> {
            stringResource(Res.string.readout_item_remaining_fuel)
        }

        else -> {
            null
        }
    }

/**
 * [readoutItemKeyValue] は `kurou.kodriver.domain.model.ReadoutItemKey.value` の値と一致させる必要がある。
 * このモジュールは core:domain に依存しないため、型ではなく文字列IDを引数にとる。
 * 対応表にないキーは、ログ一覧などの画面を落とさないよう、キー文字列をそのまま返す。
 */
@Composable
public fun readoutItemDisplayName(readoutItemKeyValue: String): String =
    flagDisplayName(readoutItemKeyValue)
        ?: vehicleApproachDisplayName(readoutItemKeyValue)
        ?: vehicleDamageDisplayName(readoutItemKeyValue)
        ?: tyreDisplayName(readoutItemKeyValue)
        ?: lmuStandaloneDisplayName(readoutItemKeyValue)
        ?: aceWindowsStandaloneDisplayName(readoutItemKeyValue)
        ?: acrWindowsStandaloneDisplayName(readoutItemKeyValue)
        ?: iracingWindowsStandaloneDisplayName(readoutItemKeyValue)
        ?: bestLapAndFuelDisplayName(readoutItemKeyValue)
        ?: readoutItemKeyValue
