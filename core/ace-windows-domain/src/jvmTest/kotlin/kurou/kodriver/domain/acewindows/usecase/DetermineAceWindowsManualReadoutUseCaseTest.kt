package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemName
import kurou.kodriver.domain.engine.AceWindowsManualReadoutText
import kurou.kodriver.domain.model.AceWindowsManualReadoutItem
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.ManualReadoutValue
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DetermineAceWindowsManualReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsManualReadoutUseCase()

    @Test
    fun `手動タイヤ温度は文言とデータなしと空欄を扱い自動警告状態を維持する`() {
        val key = AceWindowsReadoutItemKey.TyreTemperature.Root.value
        val state = AceWindowsNarratorState(tyreOverheating = true)
        listOf(
            AceWindowsManualReadoutItem(
                key,
                "{wheel}温度{celsius}℃ {other}",
                ManualReadoutValue.WheelCelsius(90, WheelIndex.REAR_LEFT),
            ) to
                "リアレフト温度90℃ {other}",
            AceWindowsManualReadoutItem(key, "{wheel}のタイヤ温度は{celsius}℃", null) to "タイヤ温度はデータがありません",
            AceWindowsManualReadoutItem(key, "", null) to "",
            AceWindowsManualReadoutItem(key, "", ManualReadoutValue.WheelCelsius(90, WheelIndex.REAR_LEFT)) to "",
        ).forEach { (item, expected) ->
            val decision = useCase.determineManualReadout(state, listOf(item))
            assertEquals(state, decision.state)
            assertEquals(expected, (decision.events.single() as AceWindowsManualReadoutText).text)
        }
    }

    @Test
    fun `手動ブレーキ温度は文言とデータなしと空欄を扱い自動警告状態を維持する`() {
        val key = AceWindowsReadoutItemKey.BrakeTemperature.Root.value
        val state = AceWindowsNarratorState(brakeOverheating = true)
        listOf(
            AceWindowsManualReadoutItem(
                key,
                "{wheel}温度{celsius}℃ {other}",
                ManualReadoutValue.WheelCelsius(500, WheelIndex.FRONT_RIGHT),
            ) to
                "フロントライト温度500℃ {other}",
            AceWindowsManualReadoutItem(key, "{wheel}のブレーキ温度は{celsius}℃", null) to "ブレーキ温度はデータがありません",
            AceWindowsManualReadoutItem(key, "", null) to "",
            AceWindowsManualReadoutItem(key, "", ManualReadoutValue.WheelCelsius(500, WheelIndex.FRONT_RIGHT)) to "",
        ).forEach { (item, expected) ->
            val decision = useCase.determineManualReadout(state, listOf(item))
            assertEquals(state, decision.state)
            assertEquals(expected, (decision.events.single() as AceWindowsManualReadoutText).text)
        }
    }

    @Test
    fun `手動前後車ギャップは文言とデータなしと空欄を扱い状態を維持する`() {
        val key = AceWindowsReadoutItemKey.CarGap.Root.value
        val state = AceWindowsNarratorState(vehicleApproaching = true)
        val gap = AceWindowsCarGapData(1.5f, -2.34f)
        listOf(
            AceWindowsManualReadoutItem(key, "前方{ahead}秒、後方{behind}秒 {other}", null, gap) to "前方1.5秒、後方2.3秒 {other}",
            AceWindowsManualReadoutItem(
                key,
                "前方{ahead}秒、後方{behind}秒",
                null,
                AceWindowsCarGapData(0f, 0f),
            ) to "前方車なし、後方車なし",
            AceWindowsManualReadoutItem(key, "前方{ahead}秒、後方{behind}秒", null, null) to "前後車とのギャップはデータがありません",
            AceWindowsManualReadoutItem(key, "", null, null) to "",
            AceWindowsManualReadoutItem(key, "", null, gap) to "",
        ).forEach { (item, expected) ->
            val decision = useCase.determineManualReadout(state, listOf(item))
            assertEquals(state, decision.state)
            assertEquals(expected, (decision.events.single() as AceWindowsManualReadoutText).text)
        }
    }

    @Test
    fun `手動燃料は編集文言と現在値を保存順に連結し空白と非対応キーを除外する`() {
        val key = AceWindowsReadoutItemKey.RemainingFuel.Root.value
        val state = AceWindowsNarratorState(remainingFuelWarned = true, lastRemainingFuelLaps = 2)
        val items =
            listOf(
                AceWindowsManualReadoutItem("unknown", "非対応", ManualReadoutValue.Percent(1)),
                AceWindowsManualReadoutItem(key, "あと{percent}% {unknown}", ManualReadoutValue.Percent(42)),
                AceWindowsManualReadoutItem(key, "  ", null),
                AceWindowsManualReadoutItem(key, "残量", null),
                AceWindowsManualReadoutItem(key, "上限超過", ManualReadoutValue.Percent(1)),
            )
        val decision = useCase.determineManualReadout(state, items)
        assertTrue(state === decision.state)
        assertEquals(
            listOf(
                AceWindowsManualReadoutText(
                    AceWindowsReadoutItemKey.RemainingFuel.Root,
                    "あと42% {unknown}、燃料残量はデータがありません",
                ),
            ),
            decision.events,
        )
    }

    @Test
    fun `手動燃料の単一項目とデータなしと空テンプレートと非対応キーを処理する`() {
        val key = AceWindowsReadoutItemKey.RemainingFuel.Root.value
        val cases =
            listOf(
                listOf(AceWindowsManualReadoutItem(key, "燃料{percent}%", ManualReadoutValue.Percent(42))) to "燃料42%",
                listOf(AceWindowsManualReadoutItem(key, "燃料{percent}%", null)) to "燃料残量はデータがありません",
                listOf(
                    AceWindowsManualReadoutItem(key, "燃料{percent}%", null),
                    AceWindowsManualReadoutItem(key, "残量{percent}%", null),
                ) to "燃料残量はデータがありません、燃料残量はデータがありません",
                listOf(
                    AceWindowsManualReadoutItem(key, "", ManualReadoutValue.Percent(42)),
                    AceWindowsManualReadoutItem(key, "残量{percent}%", null),
                ) to "燃料残量はデータがありません",
                listOf(AceWindowsManualReadoutItem(key, "", ManualReadoutValue.Percent(42))) to "",
                listOf(AceWindowsManualReadoutItem(key, "  ", null)) to "",
                listOf(
                    AceWindowsManualReadoutItem("unknown", "非対応", ManualReadoutValue.Percent(42)),
                ) to "読み上げる項目がありません",
                emptyList<AceWindowsManualReadoutItem>() to "読み上げる項目がありません",
            )
        cases.forEach { (items, text) ->
            val decision = useCase.determineManualReadout(AceWindowsNarratorState(), items)
            assertEquals(
                listOf(AceWindowsManualReadoutText(AceWindowsReadoutItemKey.RemainingFuel.Root, text)),
                decision.events,
            )
        }
    }

    @Test
    fun `手動燃料周回数は現在値を文言に整形し燃料と保存順に連結しデータなしと空テンプレートを処理する`() {
        val fuelKey = AceWindowsReadoutItemKey.RemainingFuel.Root.value
        val lapsKey = AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value
        val cases =
            listOf(
                listOf(AceWindowsManualReadoutItem(lapsKey, "約{laps}周", ManualReadoutValue.RemainingLaps(5))) to "約5周",
                listOf(AceWindowsManualReadoutItem(lapsKey, "約{laps}周", ManualReadoutValue.RemainingLaps(0))) to
                    "燃料は残り1周未満",
                listOf(AceWindowsManualReadoutItem(lapsKey, "", ManualReadoutValue.RemainingLaps(0))) to "",
                listOf(AceWindowsManualReadoutItem(lapsKey, "約{laps}周", null)) to "燃料残り周回数はデータがありません",
                listOf(AceWindowsManualReadoutItem(lapsKey, "", ManualReadoutValue.RemainingLaps(5))) to "",
                listOf(
                    AceWindowsManualReadoutItem(fuelKey, "燃料{percent}%", ManualReadoutValue.Percent(42)),
                    AceWindowsManualReadoutItem(lapsKey, "約{laps}周", ManualReadoutValue.RemainingLaps(5)),
                ) to "燃料42%、約5周",
            )
        cases.forEach { (items, text) ->
            val decision = useCase.determineManualReadout(AceWindowsNarratorState(), items)
            val expectedKey =
                if (items.first().key == lapsKey) {
                    AceWindowsReadoutItemKey.RemainingFuelLaps.Root
                } else {
                    AceWindowsReadoutItemKey.RemainingFuel.Root
                }
            assertEquals(listOf(AceWindowsManualReadoutText(expectedKey, text)), decision.events)
        }
    }

    @Test
    fun `手動自己ベストラップを整形しデータなしと空テンプレートを扱う`() {
        val key = AceWindowsReadoutItemKey.MyBestLap.Root.value
        val cases =
            listOf(
                AceWindowsManualReadoutItem(key, "自己ベスト {laptime}", ManualReadoutValue.LapTimeMs(83_456)) to
                    "自己ベスト 1分23秒456",
                AceWindowsManualReadoutItem(key, "", null) to "",
                AceWindowsManualReadoutItem(key, "自己ベスト {laptime}", null) to "自己ベストラップはデータがありません",
            )
        cases.forEach { (item, expected) ->
            val decision = useCase.determineManualReadout(AceWindowsNarratorState(), listOf(item))
            assertEquals(expected, decision.events.single().let { (it as AceWindowsManualReadoutText).text })
        }
    }

    @Test
    fun `手動読み上げは固定の項目なし文言を返し自動判定の状態を変更しない`() {
        val state = AceWindowsNarratorState(personalBestMs = 80_000, previousLapCount = 5)
        val decision = useCase.determineManualReadout(state, emptyList())
        assertEquals(state, decision.state)
        assertTrue(state === decision.state)
        assertEquals(
            listOf(AceWindowsManualReadoutText(AceWindowsReadoutItemKey.RemainingFuel.Root, "読み上げる項目がありません")),
            decision.events,
        )
    }

    @Test
    fun `開始音とログのキーは先頭の対応項目から決める`() {
        val brake = AceWindowsReadoutItemKey.BrakeTemperature.Root
        val fuel = AceWindowsReadoutItemKey.RemainingFuel.Root
        val approach = AceWindowsReadoutItemKey.VehicleApproach.Root
        listOf(
            brake to brake,
            AceWindowsReadoutItemKey.TyreTemperature.Root to AceWindowsReadoutItemKey.TyreTemperature.Root,
            AceWindowsReadoutItemKey.MyBestLap.Root to AceWindowsReadoutItemKey.MyBestLap.Root,
            AceWindowsReadoutItemKey.CarGap.Root to approach,
        ).forEach { (first, expected) ->
            val decision =
                useCase.determineManualReadout(
                    AceWindowsNarratorState(),
                    listOf(
                        AceWindowsManualReadoutItem("unknown", "非対応", null),
                        AceWindowsManualReadoutItem(first.value, "文言", null),
                        AceWindowsManualReadoutItem(fuel.value, "文言", null),
                    ),
                )
            assertEquals(expected, (decision.events.single() as AceWindowsManualReadoutText).readoutItemKey)
        }
    }

    @Test
    fun `項目キーに対応しない種別の値はデータなしとして読む`() {
        val state = AceWindowsNarratorState()
        listOf(
            AceWindowsReadoutItemKey.RemainingFuel.Root to ManualReadoutValue.Celsius(90),
            AceWindowsReadoutItemKey.RemainingFuelLaps.Root to ManualReadoutValue.Percent(42),
            AceWindowsReadoutItemKey.MyBestLap.Root to ManualReadoutValue.RemainingLaps(5),
            AceWindowsReadoutItemKey.TyreTemperature.Root to ManualReadoutValue.LapTimeMs(83_456),
        ).forEach { (key, value) ->
            val decision =
                useCase
                    .determineManualReadout(state, listOf(AceWindowsManualReadoutItem(key.value, "x", value)))
            assertEquals(
                "${aceWindowsManualReadoutItemName(key.value)}はデータがありません",
                decision.events.single().narratedText,
            )
        }
    }
}
