package kurou.kodriver.core.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class ReadoutItemDisplayTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val expectedDisplayNames =
        listOf(
            "lmu_windows_auto_vehicle_approach" to "車両接近",
            "lmu_windows_auto_vehicle_approach_sustained" to "接近継続",
            "lmu_windows_auto_vehicle_approach_start_readout" to "接近開始時の読み上げ",
            "lmu_windows_auto_flag" to "フラッグ",
            "lmu_windows_auto_blue_flag" to "ブルーフラッグ",
            "lmu_windows_auto_sector_yellow_flag" to "イエローフラッグ",
            "lmu_windows_auto_full_course_yellow" to "フルコースイエロー",
            "lmu_windows_auto_red_flag" to "レッドフラッグ",
            "lmu_windows_auto_brake_temperature" to "ブレーキ温度",
            "ace_windows_auto_tyre_temperature" to "タイヤ温度",
            "ace_windows_auto_brake_temperature" to "ブレーキ温度",
            "acr_windows_auto_brake_temperature" to "ブレーキ温度",
            "acr_windows_auto_remaining_distance" to "残り距離",
            "iracing_windows_auto_engine_warning" to "エンジン警告",
            "lmu_windows_auto_brake_wear" to "ブレーキ摩耗",
            "lmu_windows_auto_ffb_clipping" to "FFBクリッピング",
            "lmu_windows_auto_vehicle_damage" to "車両故障",
            "lmu_windows_auto_overheat" to "オーバーヒート",
            "lmu_windows_auto_part_detached" to "部品脱落（ホイール除く）",
            "lmu_windows_auto_tyre_temperature" to "タイヤ温度",
            "lmu_windows_auto_tyre_temperature_overheat_warning" to "過熱警告",
            "lmu_windows_auto_tyre_temperature_low_warning" to "低温警告",
            "lmu_windows_auto_pit_timing" to "ピットタイミング",
            "lmu_windows_auto_remaining_virtual_energy" to "バーチャルエネルギー残量",
            "lmu_windows_auto_tyre_wear" to "タイヤ摩耗",
            "lmu_windows_auto_my_best_lap" to "自己ベストラップ",
            "gt7_ps5_auto_my_best_lap" to "自己ベストラップ",
            "gt7_ps5_auto_remaining_fuel_laps" to "燃料残り周回数",
            "gt7_ps5_auto_remaining_fuel" to "燃料残量",
            "gt7_ps5_auto_tyre_temperature" to "タイヤ温度",
            "ace_windows_auto_flag" to "フラッグ",
            "iracing_windows_auto_flag" to "フラッグ",
            "iracing_windows_auto_my_best_lap" to "自己ベストラップ",
            "iracing_windows_auto_incident_point" to "インシデントポイント",
            "iracing_windows_auto_ffb_clipping" to "FFBクリッピング",
            "iracing_windows_auto_pit_limiter" to "ピットリミッター",
            "iracing_windows_auto_remaining_fuel_laps" to "燃料残り周回数",
            "iracing_windows_auto_checkered_flag" to "チェッカーフラッグ",
            "iracing_windows_auto_white_flag" to "ホワイトフラッグ",
            "iracing_windows_auto_green_flag" to "グリーンフラッグ",
            "iracing_windows_auto_yellow_flag" to "イエローフラッグ",
            "iracing_windows_auto_red_flag" to "レッドフラッグ",
            "iracing_windows_auto_blue_flag" to "ブルーフラッグ",
            "iracing_windows_auto_debris_flag" to "デブリフラッグ",
            "iracing_windows_auto_caution_flag" to "コーション",
            "iracing_windows_auto_black_flag" to "ブラックフラッグ",
            "iracing_windows_auto_disqualify_flag" to "失格フラッグ",
            "iracing_windows_auto_repair_flag" to "リペアフラッグ",
            "ace_windows_auto_white_flag" to "ホワイトフラッグ",
            "ace_windows_auto_green_flag" to "グリーンフラッグ",
            "ace_windows_auto_red_flag" to "レッドフラッグ",
            "ace_windows_auto_blue_flag" to "ブルーフラッグ",
            "ace_windows_auto_yellow_flag" to "イエローフラッグ",
            "ace_windows_auto_black_flag" to "ブラックフラッグ",
            "ace_windows_auto_black_white_flag" to "ブラック・ホワイトフラッグ",
            "ace_windows_auto_checkered_flag" to "チェッカーフラッグ",
            "ace_windows_auto_orange_circle_flag" to "オレンジボールフラッグ",
            "ace_windows_auto_red_yellow_stripes_flag" to "レッド・イエローストライプフラッグ",
            "ace_windows_auto_remaining_fuel" to "燃料残量",
            "ace_windows_auto_vehicle_approach" to "車両接近",
            "ace_windows_auto_my_best_lap" to "自己ベストラップ",
            "ace_windows_auto_remaining_fuel_laps" to "燃料残り周回数",
            "ace_windows_auto_ffb_clipping" to "FFBクリッピング",
        )

    @Test
    fun `全readoutItemKeyValueを日本語の表示名に変換する`() {
        var actualDisplayNames by mutableStateOf(emptyList<String>())

        composeRule.setContent {
            actualDisplayNames = expectedDisplayNames.map { (value, _) -> readoutItemDisplayName(value) }
        }

        assertEquals(expectedDisplayNames.map { it.second }, actualDisplayNames)
    }

    @Test
    fun `未対応のreadoutItemKeyValueを渡すとキー文字列をそのまま返す`() {
        var actual by mutableStateOf("")

        composeRule.setContent {
            actual = readoutItemDisplayName("unknown_readout_item")
        }

        assertEquals("unknown_readout_item", actual)
    }
}
