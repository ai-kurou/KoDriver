@file:Suppress("TooManyFunctions")

package kurou.kodriver.domain.engine

import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_IMMINENT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_IMMINENT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LmuWindowsSpeechEventTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    @Test
    fun `LMUイベントだけがLMU由来の共通マーカーを持つ`() {
        val events =

            listOf<ReadoutTextEvent>(
                LmuWindowsCarLeft(),
                LmuWindowsCarRight(),
                LmuWindowsCarLeftSustained(),
                LmuWindowsCarRightSustained(),
                LmuWindowsThreeWide(),
                LmuWindowsBlueFlag(),
                LmuWindowsYellowFlag(),
                LmuWindowsFullCourseYellow(),
                LmuWindowsRedFlag(),
                LmuWindowsCheckeredFlag(),
                LmuWindowsOverheating(),
                LmuWindowsPartDetached(),
                LmuWindowsTyreDetached(),
                LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT),
                LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT),
                LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT),
                LmuWindowsBrakeOverheat(700, WheelIndex.FRONT_LEFT),
                LmuWindowsBrakeWearLow(30, WheelIndex.FRONT_LEFT),
                LmuWindowsRemainingVirtualEnergyWarning(50),
                LmuWindowsManualReadoutText(LmuWindowsReadoutItemKey.TyreWear.Root, "連結本文"),
                LmuWindowsMyBestLap(83_456L),
                LmuWindowsFfbClipping(),
                LmuWindowsPitTimingWarning(2, PitTimingSource.TyreWear),
            )

        events.forEach { event ->

            assertTrue(event is LmuWindowsSpeechEvent)

            assertTrue(event.withResolvedText("判定時の本文") is LmuWindowsSpeechEvent)
        }

        val debugEvent: SpeechEvent = DebugReadoutText(LmuWindowsReadoutItemKey.Flag.Root, "入力文言")
        assertFalse(debugEvent is LmuWindowsSpeechEvent)
    }

    @Test
    fun `LMUの全自由文字列イベントは解決済み本文を保持して型とキーを維持する`() {
        val events =

            listOf<ReadoutTextEvent>(
                LmuWindowsCarLeft(),
                LmuWindowsCarRight(),
                LmuWindowsCarLeftSustained(),
                LmuWindowsCarRightSustained(),
                LmuWindowsThreeWide(),
                LmuWindowsBlueFlag(),
                LmuWindowsYellowFlag(),
                LmuWindowsFullCourseYellow(),
                LmuWindowsRedFlag(),
                LmuWindowsCheckeredFlag(),
                LmuWindowsOverheating(),
                LmuWindowsPartDetached(),
                LmuWindowsTyreDetached(),
                LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT),
                LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT),
                LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT),
                LmuWindowsBrakeOverheat(700, WheelIndex.FRONT_LEFT),
                LmuWindowsRemainingVirtualEnergyWarning(50),
                LmuWindowsMyBestLap(83_456L),
                LmuWindowsFfbClipping(),
                LmuWindowsPitTimingWarning(2, PitTimingSource.TyreWear),
            )

        val expected =

            listOf<ReadoutTextEvent>(
                LmuWindowsCarLeft("判定時の本文"),
                LmuWindowsCarRight("判定時の本文"),
                LmuWindowsCarLeftSustained("判定時の本文"),
                LmuWindowsCarRightSustained("判定時の本文"),
                LmuWindowsThreeWide("判定時の本文"),
                LmuWindowsBlueFlag("判定時の本文"),
                LmuWindowsYellowFlag("判定時の本文"),
                LmuWindowsFullCourseYellow("判定時の本文"),
                LmuWindowsRedFlag("判定時の本文"),
                LmuWindowsCheckeredFlag("判定時の本文"),
                LmuWindowsOverheating("判定時の本文"),
                LmuWindowsPartDetached("判定時の本文"),
                LmuWindowsTyreDetached("判定時の本文"),
                LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT, "判定時の本文"),
                LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT, "判定時の本文"),
                LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT, "判定時の本文"),
                LmuWindowsBrakeOverheat(700, WheelIndex.FRONT_LEFT, "判定時の本文"),
                LmuWindowsRemainingVirtualEnergyWarning(50, "判定時の本文"),
                LmuWindowsMyBestLap(83_456L, "判定時の本文"),
                LmuWindowsFfbClipping("判定時の本文"),
                LmuWindowsPitTimingWarning(2, PitTimingSource.TyreWear, "判定時の本文"),
            )

        assertEquals(expected, events.map { it.withResolvedText("判定時の本文") })

        events.forEach { event ->

            assertEquals(null, event.resolvedText)

            val resolved = event.withResolvedText("判定時の本文")

            assertEquals(event::class, resolved::class)

            assertEquals("判定時の本文", resolved.resolvedText)

            assertEquals(
                event.narratedText,
                resolved.narratedText,
            )

            assertEquals(event.readoutItemKey, resolved.readoutItemKey)

            assertEquals("変更後の本文", resolved.withResolvedText("変更後の本文").resolvedText)

            assertEquals("", resolved.withResolvedText("").resolvedText)
        }
    }

    @Test
    fun `LMU車両接近系のnarratedTextは既定文言を返す`() {
        assertEquals("カーレフト", LmuWindowsCarLeft().narratedText)

        assertEquals("カーライト", LmuWindowsCarRight().narratedText)

        assertEquals("キープレフト", LmuWindowsCarRightSustained().narratedText)

        assertEquals("キープライト", LmuWindowsCarLeftSustained().narratedText)

        assertEquals("スリーワイド", LmuWindowsThreeWide().narratedText)
    }

    @Test
    fun `LMUフラッグ系のnarratedTextは既定文言を返す`() {
        assertEquals("ブルーフラッグ", LmuWindowsBlueFlag().narratedText)

        assertEquals("イエローフラッグ", LmuWindowsYellowFlag().narratedText)

        assertEquals("フルコースイエロー", LmuWindowsFullCourseYellow().narratedText)

        assertEquals("レッドフラッグ", LmuWindowsRedFlag().narratedText)

        assertEquals("チェッカーフラッグ", LmuWindowsCheckeredFlag().narratedText)
    }

    @Test
    fun `LMU車両故障系のnarratedTextは既定文言を返す`() {
        assertEquals("オーバーヒート", LmuWindowsOverheating().narratedText)

        assertEquals("部品脱落", LmuWindowsPartDetached().narratedText)

        assertEquals("タイヤ脱落", LmuWindowsTyreDetached().narratedText)
    }

    @Test
    fun `LMUタイヤ・エネルギー系のnarratedTextはChipと同じ文言を返す`() {
        assertEquals(
            "ブレーキ過熱 リアライト 800度",
            LmuWindowsBrakeOverheat(800, WheelIndex.REAR_RIGHT).narratedText,
        )

        assertEquals("タイヤ過熱 フロントレフト 100℃", LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT).narratedText)

        assertEquals("タイヤ低温 フロントレフト 60℃", LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT).narratedText)

        assertEquals("タイヤ摩耗 フロントレフト 残り50%", LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT).narratedText)

        assertEquals("バーチャルエネルギーは残り50%以下", LmuWindowsRemainingVirtualEnergyWarning(50).narratedText)
        assertEquals("燃料は残り50%", LmuWindowsRemainingFuelWarning(50).narratedText)
        assertEquals(LmuWindowsReadoutItemKey.RemainingFuel.Root, LmuWindowsRemainingFuelWarning(50).readoutItemKey)
    }

    @Test
    fun `LMUの手動連結イベントは指定キーと本文を保持し解決済み文言を優先する`() {
        listOf(
            LmuWindowsReadoutItemKey.PitTiming.Root,
            LmuWindowsReadoutItemKey.MyBestLap.Root,
            LmuWindowsReadoutItemKey.BrakeTemperature.Root,
            LmuWindowsReadoutItemKey.TyreTemperature.Root,
            LmuWindowsReadoutItemKey.TyreWear.Root,
            LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
        ).forEach { key ->

            val event = LmuWindowsManualReadoutText(key, "タイヤ80%、VE50%")

            assertEquals(key, event.readoutItemKey)

            assertEquals(null, event.resolvedText)

            assertEquals("タイヤ80%、VE50%", event.narratedText)

            assertEquals("解決済み", event.withResolvedText("解決済み").narratedText)

            assertEquals("", event.withResolvedText("").narratedText)

            assertEquals(" ", event.withResolvedText(" ").narratedText)

            assertEquals(event, event.withResolvedText("解決済み").copy(resolvedText = null))
        }
    }

    @Test
    fun `LMUのタイヤ温度警告は温度と解決済み文言を保持し既定文言とキーを維持する`() {
        val overheat = LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT)

        val cold = LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT)

        assertEquals(null, overheat.resolvedText)

        assertEquals(null, cold.resolvedText)

        assertEquals(100, overheat.celsius)

        assertEquals(60, cold.celsius)

        assertEquals(LmuWindowsReadoutItemKey.TyreTemperature.Root, overheat.readoutItemKey)

        assertEquals(LmuWindowsReadoutItemKey.TyreTemperature.Root, cold.readoutItemKey)

        assertEquals("過熱100℃", overheat.copy(resolvedText = "過熱100℃").resolvedText)

        assertEquals("低温60℃", cold.copy(resolvedText = "低温60℃").resolvedText)

        assertEquals(WheelIndex.FRONT_LEFT, overheat.wheel)

        assertEquals("タイヤ過熱 フロントレフト 100℃", overheat.copy(resolvedText = "過熱100℃").narratedText)

        assertEquals("タイヤ低温 フロントレフト 60℃", cold.copy(resolvedText = "低温60℃").narratedText)
    }

    @Test
    fun `LMUのFFBクリッピングは既定文言とRootキーを返す`() {
        assertEquals("FFBクリッピング", LmuWindowsFfbClipping().narratedText)
        assertEquals(LmuWindowsReadoutItemKey.FfbClipping.Root, LmuWindowsFfbClipping().readoutItemKey)
    }

    @Test
    fun `LMUの自己ベストラップは既定文言を返す`() {
        assertEquals("自己ベストラップ更新 1分23秒456", LmuWindowsMyBestLap(83_456L).narratedText)

        assertEquals("自己ベストラップ更新 23秒005", LmuWindowsMyBestLap(23_005L, "カスタム").narratedText)
    }

    @Test
    fun `LMU自己ベストラップはLongのタイムと解決文言を保持しRootキーを維持する`() {
        val event = LmuWindowsMyBestLap(3_000_000_005L)

        assertEquals(3_000_000_005L, event.lapTimeMs)

        assertEquals(null, event.resolvedText)

        assertEquals(LmuWindowsReadoutItemKey.MyBestLap.Root, event.readoutItemKey)

        assertEquals("50000分0秒005", event.copy(resolvedText = "50000分0秒005").resolvedText)

        assertEquals("自己ベストラップ更新 50000分0秒005", event.copy(resolvedText = "カスタム").narratedText)
    }

    @Test
    fun `LMUのピットタイミング警告の1以上の周回数は通常既定文言を置換する`() {
        listOf(
            PitTimingSource.VirtualEnergy to LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT,
            PitTimingSource.TyreWear to LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_READOUT_TEXT_DEFAULT,
        ).forEach { (source, default) ->
            listOf(1, 3).forEach { laps ->
                assertEquals(
                    default.replace("{laps}", laps.toString()),
                    LmuWindowsPitTimingWarning(laps, source).narratedText,
                    "$source laps=$laps",
                )
            }
        }
    }

    @Test
    fun `LMUのピットタイミング警告の0以下の周回数は切迫既定文言を返す`() {
        listOf(
            PitTimingSource.VirtualEnergy to LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_IMMINENT_READOUT_TEXT_DEFAULT,
            PitTimingSource.TyreWear to LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_IMMINENT_READOUT_TEXT_DEFAULT,
        ).forEach { (source, imminent) ->
            listOf(0, -1).forEach { laps ->
                assertEquals(imminent, LmuWindowsPitTimingWarning(laps, source).narratedText, "$source laps=$laps")
            }
        }
    }

    @Test
    fun `LMUの車両故障イベントは解決済み文言を保持し既定文言とRootキーを維持する`() {
        val events =

            listOf(
                LmuWindowsOverheating("カスタム"),
                LmuWindowsPartDetached("カスタム"),
                LmuWindowsTyreDetached("カスタム"),
            )

        assertEquals("カスタム", (events[0] as LmuWindowsOverheating).resolvedText)

        assertEquals("カスタム", (events[1] as LmuWindowsPartDetached).resolvedText)

        assertEquals("カスタム", (events[2] as LmuWindowsTyreDetached).resolvedText)

        assertEquals(listOf("オーバーヒート", "部品脱落", "タイヤ脱落"), events.map { it.narratedText })

        events.forEach { assertEquals(LmuWindowsReadoutItemKey.VehicleDamage.Root, it.readoutItemKey) }
    }
}
