package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsWheelTemperature
import kurou.kodriver.domain.engine.AceWindowsTyreOverheat
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Suppress("TooManyFunctions")
class DetermineAceWindowsTyreTemperatureReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsTyreTemperatureReadoutUseCase()

    @Test
    fun `手動タイヤ温度は有限かつ正の最高温度を四捨五入する`() {
        assertEquals(null, useCase.currentMaxTyreTemperature(null))
        assertEquals(null, useCase.currentMaxTyreTemperature(AceWindowsTyreCarcassTemperatureData(emptyMap())))
        listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0f, -1f).forEach { value ->
            assertEquals(null, useCase.currentMaxTyreTemperature(tyreCarcassTemperature(value)))
        }
        val data =
            AceWindowsTyreCarcassTemperatureData(
                mapOf(
                    WheelIndex.FRONT_LEFT to CelsiusReading(Float.NaN),
                    WheelIndex.FRONT_RIGHT to CelsiusReading(80f),
                    WheelIndex.REAR_LEFT to CelsiusReading(89.5f),
                    WheelIndex.REAR_RIGHT to CelsiusReading(0f),
                ),
            )
        assertEquals(AceWindowsWheelTemperature(WheelIndex.REAR_LEFT, 90), useCase.currentMaxTyreTemperature(data))
        assertEquals(
            AceWindowsWheelTemperature(WheelIndex.FRONT_LEFT, 89),
            useCase.currentMaxTyreTemperature(tyreCarcassTemperature(89.4f)),
        )
    }

    @Test
    fun `いずれかのタイヤが閾値以上になるとAceWindowsTyreOverheatを返す`() {
        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = AceWindowsNarratorState(),
                data = tyreCarcassTemperature(fl = 95.0f),
                settings = tyreTemperatureSettings(highThresholdCelsius = 90),
            )

        assertEquals(listOf(AceWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT)), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `NaNや無限大のタイヤ温度は除外して有限値の最高温度で過熱を読み上げる`() {
        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = AceWindowsNarratorState(),
                data =
                    AceWindowsTyreCarcassTemperatureData(
                        wheels =
                            mapOf(
                                WheelIndex.FRONT_LEFT to CelsiusReading(96f),
                                WheelIndex.FRONT_RIGHT to CelsiusReading(Float.NaN),
                                WheelIndex.REAR_LEFT to CelsiusReading(Float.POSITIVE_INFINITY),
                            ),
                    ),
                settings = tyreTemperatureSettings(highThresholdCelsius = 90),
            )

        assertEquals(listOf(AceWindowsTyreOverheat(96, WheelIndex.FRONT_LEFT)), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `全輪のタイヤ温度がNaNや無限大なら過熱と判定せず読み上げない`() {
        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = AceWindowsNarratorState(),
                data =
                    AceWindowsTyreCarcassTemperatureData(
                        wheels =
                            mapOf(
                                WheelIndex.FRONT_LEFT to CelsiusReading(Float.NaN),
                                WheelIndex.FRONT_RIGHT to CelsiusReading(Float.POSITIVE_INFINITY),
                            ),
                    ),
                settings = tyreTemperatureSettings(highThresholdCelsius = 90),
            )

        assertTrue(decision.events.isEmpty())
        assertEquals(false, decision.state.tyreOverheating)
    }

    @Test
    fun `過熱中に全輪のタイヤ温度がNaNや無限大になっても過熱状態を保つ`() {
        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = AceWindowsNarratorState(tyreOverheating = true),
                data =
                    AceWindowsTyreCarcassTemperatureData(
                        wheels =
                            mapOf(
                                WheelIndex.FRONT_LEFT to CelsiusReading(Float.NaN),
                                WheelIndex.FRONT_RIGHT to CelsiusReading(Float.POSITIVE_INFINITY),
                            ),
                    ),
                settings = tyreTemperatureSettings(highThresholdCelsius = 90),
            )

        assertTrue(decision.events.isEmpty())
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `高温状態が継続しても再度読み上げない`() {
        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = AceWindowsNarratorState(tyreOverheating = true),
                data = tyreCarcassTemperature(fl = 95.0f),
                settings = tyreTemperatureSettings(highThresholdCelsius = 90),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `全タイヤが閾値以下に戻ると再度読み上げ可能になる`() {
        val overheatState =
            useCase
                .determineTyreTemperatureOverheat(
                    state = AceWindowsNarratorState(),
                    data = tyreCarcassTemperature(fl = 95.0f),
                    settings = tyreTemperatureSettings(highThresholdCelsius = 90),
                ).state

        val cooledState =
            useCase
                .determineTyreTemperatureOverheat(
                    state = overheatState,
                    data = tyreCarcassTemperature(fl = 85.0f),
                    settings = tyreTemperatureSettings(highThresholdCelsius = 90),
                ).state

        val reovertDecision =
            useCase.determineTyreTemperatureOverheat(
                state = cooledState,
                data = tyreCarcassTemperature(fl = 95.0f),
                settings = tyreTemperatureSettings(highThresholdCelsius = 90),
            )

        assertEquals(false, cooledState.tyreOverheating)
        assertEquals(listOf(AceWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT)), reovertDecision.events)
    }

    @Test
    fun `タイヤ温度項目が無効なら読み上げない`() {
        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = AceWindowsNarratorState(),
                data = tyreCarcassTemperature(fl = 95.0f),
                settings =
                    tyreTemperatureSettings(
                        highThresholdCelsius = 90,
                        enabledOverrides = mapOf(AceWindowsReadoutItemKey.TyreTemperature.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `過熱警告スイッチがOFFの場合は読み上げられない`() {
        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = AceWindowsNarratorState(),
                data = tyreCarcassTemperature(fl = 95.0f),
                settings =
                    tyreTemperatureSettings(
                        highThresholdCelsius = 90,
                        enabledOverrides = mapOf(AceWindowsReadoutItemKey.TyreTemperature.OverheatWarning to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `閾値ちょうどは高温扱い`() {
        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = AceWindowsNarratorState(),
                data = tyreCarcassTemperature(fl = 90.0f),
                settings = tyreTemperatureSettings(highThresholdCelsius = 90),
            )

        assertEquals(listOf(AceWindowsTyreOverheat(90, WheelIndex.FRONT_LEFT)), decision.events)
    }

    @Test
    fun `ヒステリシス範囲内に下がっただけでは過熱状態を維持し再度読み上げない`() {
        val overheatState =
            useCase
                .determineTyreTemperatureOverheat(
                    state = AceWindowsNarratorState(),
                    data = tyreCarcassTemperature(fl = 95.0f),
                    settings = tyreTemperatureSettings(highThresholdCelsius = 90),
                ).state

        val decision =
            useCase.determineTyreTemperatureOverheat(
                state = overheatState,
                data = tyreCarcassTemperature(fl = 87.0f),
                settings = tyreTemperatureSettings(highThresholdCelsius = 90),
            )

        assertEquals(true, decision.state.tyreOverheating)
        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `タイヤ過熱は全輪の最大カーカス温度を四捨五入し最高温の輪を示す`() {
        listOf(110.49f to 110, 110.5f to 111).forEach { (maximum, expected) ->
            val decision =
                useCase.determineTyreTemperatureOverheat(
                    state = AceWindowsNarratorState(),
                    data =
                        AceWindowsTyreCarcassTemperatureData(
                            wheels =
                                mapOf(
                                    WheelIndex.FRONT_LEFT to CelsiusReading(95.0f),
                                    WheelIndex.FRONT_RIGHT to CelsiusReading(99.0f),
                                    WheelIndex.REAR_LEFT to CelsiusReading(maximum),
                                    WheelIndex.REAR_RIGHT to CelsiusReading(100.0f),
                                ),
                        ),
                    settings = tyreTemperatureSettings(highThresholdCelsius = 90),
                )
            assertEquals(listOf(AceWindowsTyreOverheat(expected, WheelIndex.REAR_LEFT)), decision.events)
        }
    }

    private fun tyreCarcassTemperature(fl: Float) =
        AceWindowsTyreCarcassTemperatureData(wheels = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(fl)))

    private fun tyreTemperatureSettings(
        highThresholdCelsius: Int,
        enabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
    ) = AceWindowsNarratorReadoutSettings(
        enabledStates =
            mapOf(
                AceWindowsReadoutItemKey.TyreTemperature.Root to true,
                AceWindowsReadoutItemKey.TyreTemperature.OverheatWarning to true,
            ) + enabledOverrides,
        remainingFuelThresholdPercent = 0,
        tyreTemperatureHighThresholdCelsius = Celsius(highThresholdCelsius),
    )
}
