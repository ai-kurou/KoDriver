package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.MANUAL_READOUT_NO_ITEMS_TEXT
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAcrWindowsManualReadoutUseCaseTest {
    private val useCase = DetermineAcrWindowsManualReadoutUseCase()
    private val key = AcrWindowsReadoutItemKey.BrakeTemperature.Root.value

    @Test
    fun `最も高温の輪のブレーキ温度を輪名つきで読み値がなければデータ無しにする`() {
        val set = ManualReadoutSet(id = "set", itemKeys = listOf(key, "other"))

        assertEquals("フロントライトのブレーキ温度は513℃", text(set, vehicle(300f, 512.6f, Float.NaN)))
        listOf(null, vehicle(), vehicle(Float.NaN)).forEach {
            assertEquals("ブレーキ温度はデータがありません", text(set, it))
        }
    }

    @Test
    fun `最も空気圧が低い輪のタイヤ空気圧を輪名つきで読み値がなければデータ無しにし保存文言と連結に対応する`() {
        val pressureKey = AcrWindowsReadoutItemKey.TyrePressure.Root.value
        val set = ManualReadoutSet(id = "set", itemKeys = listOf(key, pressureKey))

        assertEquals(
            "フロントレフトのブレーキ温度は300℃、フロントライトのタイヤ空気圧は200キロパスカル",
            text(set, vehicle(300f, pressures = listOf(230.0, 199.6, Double.NaN))),
        )
        assertEquals(
            "タイヤ空気圧はデータがありません",
            text(set.copy(itemKeys = listOf(pressureKey)), vehicle(300f, pressures = listOf(Double.NaN))),
        )
        assertEquals(
            "今はフロントレフト210kPa",
            text(
                set.copy(itemKeys = listOf(pressureKey), itemTexts = mapOf(pressureKey to "今は{wheel}{kpa}kPa")),
                vehicle(pressures = listOf(210.0)),
            ),
        )
        assertEquals("", text(set.copy(itemKeys = listOf(pressureKey), itemTexts = mapOf(pressureKey to " ")), null))
        assertEquals("タイヤ空気圧はデータがありません", text(set.copy(itemKeys = listOf(pressureKey)), null))
    }

    @Test
    fun `ステージ長から走行距離を引いた残り距離を読み値が不正ならデータ無しにし保存文言と連結に対応する`() {
        val distanceKey = AcrWindowsReadoutItemKey.RemainingDistance.Root.value
        val set = ManualReadoutSet(id = "set", itemKeys = listOf(key, distanceKey))

        assertEquals(
            "フロントレフトのブレーキ温度は300℃、残り距離は2.3キロです",
            useCase.determineManualReadout(set, vehicle(300f), AcrWindowsStageProgressData(3700f, 6000f)).text,
        )
        assertEquals(
            "あと850メートル",
            useCase
                .determineManualReadout(
                    set.copy(itemKeys = listOf(distanceKey), itemTexts = mapOf(distanceKey to "あと{distance}")),
                    null,
                    AcrWindowsStageProgressData(5150f, 6000f),
                ).text,
        )
        val distanceOnly = set.copy(itemKeys = listOf(distanceKey))
        // 小数部のある残り距離は、整数に丸めずに一度だけ丸めて読む。
        assertEquals(
            "残り距離は990メートルです",
            useCase.determineManualReadout(distanceOnly, null, AcrWindowsStageProgressData(5005.4f, 6000f)).text,
        )
        listOf(
            null,
            AcrWindowsStageProgressData(100f, 0f),
            AcrWindowsStageProgressData(-1f, 6000f),
            AcrWindowsStageProgressData(Float.NaN, 6000f),
            AcrWindowsStageProgressData(7000f, 6000f),
        ).forEach {
            assertEquals("残り距離はデータがありません", useCase.determineManualReadout(distanceOnly, null, it).text)
        }
        assertEquals(
            "",
            useCase
                .determineManualReadout(
                    distanceOnly.copy(itemTexts = mapOf(distanceKey to " ")),
                    null,
                    AcrWindowsStageProgressData(0f, 6000f),
                ).text,
        )
    }

    @Test
    fun `保存文言を使い空欄は読まず対応項目がなければその旨を読む`() {
        val set = ManualReadoutSet(id = "set", itemKeys = listOf(key))

        assertEquals("今はフロントレフト300度", text(set.copy(itemTexts = mapOf(key to "今は{wheel}{celsius}度")), vehicle(300f)))
        assertEquals("", text(set.copy(itemTexts = mapOf(key to " ")), null))
        assertEquals(MANUAL_READOUT_NO_ITEMS_TEXT, text(set.copy(itemKeys = listOf("other")), vehicle(300f)))
    }

    @Test
    fun `手動読み上げイベントは解決した本文を読み上げ内容にする`() {
        val event = AcrWindowsManualReadoutText("本文", AcrWindowsReadoutItemKey.BrakeTemperature.Root)

        assertEquals("本文", event.narratedText)
        assertEquals("解決後", event.withResolvedText("解決後").narratedText)
    }

    @Test
    fun `開始音とログのキーは先頭の対応項目から決め対応項目がなければブレーキ温度にする`() {
        val pressureKey = AcrWindowsReadoutItemKey.TyrePressure.Root.value
        val distanceKey = AcrWindowsReadoutItemKey.RemainingDistance.Root.value
        listOf(
            listOf(distanceKey, key) to AcrWindowsReadoutItemKey.RemainingDistance.Root,
            listOf(pressureKey, key) to AcrWindowsReadoutItemKey.TyrePressure.Root,
            listOf("other", pressureKey) to AcrWindowsReadoutItemKey.TyrePressure.Root,
            listOf(key, pressureKey) to AcrWindowsReadoutItemKey.BrakeTemperature.Root,
            listOf("other") to AcrWindowsReadoutItemKey.BrakeTemperature.Root,
        ).forEach { (itemKeys, expected) ->
            val event = useCase.determineManualReadout(ManualReadoutSet(id = "set", itemKeys = itemKeys), null)
            assertEquals(expected, event.readoutItemKey)
        }
    }

    private fun text(
        set: ManualReadoutSet,
        vehicle: AcrWindowsVehicleData?,
    ) = useCase.determineManualReadout(set, vehicle).text

    private fun vehicle(
        vararg celsius: Float,
        pressures: List<Double> = emptyList(),
    ) = AcrWindowsVehicleData(
        isActive = true,
        speedKmh = 0f,
        engineRpm = 0,
        gear = 0,
        brakeTemperatures = celsius.indices.associate { WheelIndex.entries[it] to CelsiusReading(celsius[it]) },
        tyrePressures = pressures.indices.associate { WheelIndex.entries[it] to PressureKpa(pressures[it]) },
    )
}
