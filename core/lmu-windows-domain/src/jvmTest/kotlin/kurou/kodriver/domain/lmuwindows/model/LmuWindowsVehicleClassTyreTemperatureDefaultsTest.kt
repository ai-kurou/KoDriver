package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.Celsius
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsVehicleClassTyreTemperatureDefaultsTest {
    @Test
    fun `lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefaultは各クラスのデフォルト値を返す`() {
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_HYPERCAR_DEFAULT,
            lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(LmuWindowsVehicleClassData.Hypercar),
        )
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_P2_DEFAULT,
            lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(LmuWindowsVehicleClassData.P2),
        )
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_P2_ELMS_DEFAULT,
            lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(LmuWindowsVehicleClassData.P2Elms),
        )
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_P3_DEFAULT,
            lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(LmuWindowsVehicleClassData.P3),
        )
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_GTE_DEFAULT,
            lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(LmuWindowsVehicleClassData.Gte),
        )
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_GT3_DEFAULT,
            lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(LmuWindowsVehicleClassData.Gt3),
        )
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_INNOVATIVE_DEFAULT,
            lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(LmuWindowsVehicleClassData.Innovative),
        )
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_UNKNOWN_DEFAULT,
            lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(
                LmuWindowsVehicleClassData.Unknown("Formula2026"),
            ),
        )
    }

    @Test
    fun `resolveLmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusはマップの値を返す`() {
        val thresholds: Map<LmuWindowsVehicleClassData, Celsius> = mapOf(LmuWindowsVehicleClassData.Gt3 to Celsius(100))

        assertEquals(
            Celsius(100),
            resolveLmuWindowsVehicleClassTyreTemperatureHighThresholdCelsius(
                thresholds,
                LmuWindowsVehicleClassData.Gt3,
            ),
        )
    }

    @Test
    fun `resolveLmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusはマップに無いクラスはデフォルト値を返す`() {
        assertEquals(
            LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_GT3_DEFAULT,
            resolveLmuWindowsVehicleClassTyreTemperatureHighThresholdCelsius(
                emptyMap(),
                LmuWindowsVehicleClassData.Gt3,
            ),
        )
    }

    @Test
    fun `resolveLmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusはUnknownのraw値によらず代表キーを参照する`() {
        val thresholds: Map<LmuWindowsVehicleClassData, Celsius> =
            mapOf(LmuWindowsVehicleClassData.Unknown(LMU_WINDOWS_VEHICLE_CLASS_UNKNOWN_KEY) to Celsius(100))

        assertEquals(
            Celsius(100),
            resolveLmuWindowsVehicleClassTyreTemperatureHighThresholdCelsius(
                thresholds,
                LmuWindowsVehicleClassData.Unknown("Formula2026"),
            ),
        )
    }

    @Test
    fun `lmuWindowsAllVehicleClassesは既知の7クラスとUnknownの代表インスタンスを1件含む`() {
        assertEquals(
            listOf(
                LmuWindowsVehicleClassData.Hypercar,
                LmuWindowsVehicleClassData.P2,
                LmuWindowsVehicleClassData.P2Elms,
                LmuWindowsVehicleClassData.P3,
                LmuWindowsVehicleClassData.Gte,
                LmuWindowsVehicleClassData.Gt3,
                LmuWindowsVehicleClassData.Innovative,
                LmuWindowsVehicleClassData.Unknown(LMU_WINDOWS_VEHICLE_CLASS_UNKNOWN_KEY),
            ),
            lmuWindowsAllVehicleClasses,
        )
    }
}
