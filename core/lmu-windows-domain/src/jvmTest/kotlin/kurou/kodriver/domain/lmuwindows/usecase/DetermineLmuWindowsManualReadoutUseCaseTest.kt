package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsManualReadoutText
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX_ROUNDING_TOLERANCE
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_VIRTUAL_ENERGY_LAPS_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemName
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.LmuWindowsManualReadoutItem
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.ClassCarGap
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.LapTimeMs
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.Ratio
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.RemainingLaps
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.WheelRatio
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_NO_ITEMS_TEXT
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("TooManyFunctions")
class DetermineLmuWindowsManualReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val manualUseCase = DetermineLmuWindowsManualReadoutUseCase()

    @Test
    fun `手動燃料周回数は蓄積値だけを読み自動条件と状態を変更しない`() {
        val tracking =
            LmuWindowsPitTimingTrackingState(currentLap = 2, currentValue = 0.75, lastValidLapConsumption = 0.1)
        val state = LmuWindowsNarratorState(pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = tracking))
        assertEquals(7, manualUseCase.manualFuelRemainingLaps(state))
        listOf(
            tracking.copy(currentLap = -1),
            tracking.copy(lastValidLapConsumption = null),
            tracking.copy(lastValidLapConsumption = 0.0),
            tracking.copy(lastValidLapConsumption = -0.1),
            tracking.copy(currentValue = -0.2),
            tracking.copy(currentValue = Double.NaN),
            tracking.copy(currentValue = Double.POSITIVE_INFINITY),
            tracking.copy(currentValue = Double.MAX_VALUE, lastValidLapConsumption = Double.MIN_VALUE),
            tracking.copy(lastValidLapConsumption = Double.NaN),
            tracking.copy(lastValidLapConsumption = Double.POSITIVE_INFINITY),
            tracking.copy(lastValidLapConsumption = 1e-10),
        ).forEach {
            val invalidState = state.copy(pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = it))
            assertEquals(null, manualUseCase.manualFuelRemainingLaps(invalidState))
        }
        val lessThanOneLap =
            state.copy(
                pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = tracking.copy(currentValue = 0.05)),
            )
        assertEquals(0, manualUseCase.manualFuelRemainingLaps(lessThanOneLap))
        val maximumLapsTracking =
            tracking.copy(currentValue = 0.001, lastValidLapConsumption = 0.000001)
        val maximumLaps = state.copy(pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = maximumLapsTracking))
        assertEquals(
            LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX,
            manualUseCase.manualFuelRemainingLaps(maximumLaps),
        )
        val excessiveLapsTracking =
            tracking.copy(
                currentValue =
                    (LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX + 1) * 0.1 +
                        LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX_ROUNDING_TOLERANCE,
            )
        val excessiveLaps =
            state.copy(
                pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = excessiveLapsTracking),
            )
        assertEquals(null, manualUseCase.manualFuelRemainingLaps(excessiveLaps))
        assertEquals(tracking, state.pitTimingFuel.trackingState)
    }

    @Test
    fun `手動エネルギー周回数は蓄積値だけを読み自動条件と状態を変更しない`() {
        val tracking =
            LmuWindowsPitTimingTrackingState(currentLap = 2, currentValue = 0.75, lastValidLapConsumption = 0.1)
        val state =
            LmuWindowsNarratorState(pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = tracking))
        assertEquals(7, manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(state))
        listOf(
            tracking.copy(currentLap = -1),
            tracking.copy(lastValidLapConsumption = null),
            tracking.copy(lastValidLapConsumption = 0.0),
            tracking.copy(lastValidLapConsumption = -0.1),
            tracking.copy(currentValue = -0.2),
            tracking.copy(currentValue = Double.NaN),
            tracking.copy(currentValue = Double.POSITIVE_INFINITY),
            tracking.copy(currentValue = Double.MAX_VALUE, lastValidLapConsumption = Double.MIN_VALUE),
            tracking.copy(lastValidLapConsumption = Double.NaN),
            tracking.copy(lastValidLapConsumption = Double.POSITIVE_INFINITY),
            tracking.copy(lastValidLapConsumption = 1e-10),
        ).forEach {
            val invalidState = state.copy(pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = it))
            assertEquals(null, manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(invalidState))
        }
        val lessThanOneLap =
            state.copy(
                pitTimingVirtualEnergy =
                    LmuWindowsPitTimingItemState(
                        trackingState = tracking.copy(currentValue = 0.05),
                    ),
            )
        assertEquals(0, manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(lessThanOneLap))
        val maximumLapsTracking =
            tracking.copy(currentValue = 0.001, lastValidLapConsumption = 0.000001)
        val maximumLaps =
            state.copy(
                pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = maximumLapsTracking),
            )
        assertEquals(
            LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX,
            manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(maximumLaps),
        )
        val excessiveLapsTracking =
            tracking.copy(
                currentValue =
                    (LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX + 1) * 0.1 +
                        LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX_ROUNDING_TOLERANCE,
            )
        val excessiveLaps =
            state.copy(
                pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = excessiveLapsTracking),
            )
        assertEquals(null, manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(excessiveLaps))
        assertEquals(tracking, state.pitTimingVirtualEnergy.trackingState)
    }

    @Test
    fun `手動エネルギー周回数は文言と欠損と保存順を反映しPitTimingのRootを使う`() {
        val key = LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value
        val root = LmuWindowsReadoutItemKey.PitTiming.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state =
            LmuWindowsNarratorState(pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 2))
        val energy = LmuWindowsManualReadoutItem(key, "あと{laps}周 {unknown}", RemainingLaps(3))
        val wear = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT))
        listOf(
            Triple(listOf(energy), root, "あと3周 {unknown}"),
            Triple(listOf(energy.copy(value = RemainingLaps(0))), root, "バーチャルエネルギーは残り1周未満"),
            Triple(listOf(energy, wear), root, "あと3周 {unknown}、タイヤ80%"),
            Triple(listOf(wear, energy), tyre, "タイヤ80%、あと3周 {unknown}"),
            Triple(
                listOf(energy.copy(value = Ratio(1.0)), wear),
                root,
                "バーチャルエネルギーの残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(
                listOf(energy.copy(value = RemainingLaps(-1)), wear),
                root,
                "バーチャルエネルギーの残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(listOf(energy.copy(value = null)), root, "バーチャルエネルギーの残り周回数はデータがありません"),
            Triple(
                listOf(energy.copy(value = RemainingLaps(-1)), wear.copy(value = null)),
                root,
                "バーチャルエネルギーの残り周回数はデータがありません、タイヤ摩耗はデータがありません",
            ),
            Triple(listOf(energy.copy(textTemplate = "")), root, ""),
            Triple(listOf(energy.copy(textTemplate = "", value = RemainingLaps(0))), root, ""),
            Triple(listOf(energy, wear.copy(value = null)), root, "あと3周 {unknown}、タイヤ摩耗はデータがありません"),
            Triple(listOf(energy.copy(textTemplate = "エネルギーは残り約{laps}周")), root, "エネルギーは残り約3周"),
            Triple(
                listOf(energy.copy(textTemplate = LMU_WINDOWS_MANUAL_READOUT_VIRTUAL_ENERGY_LAPS_TEXT_DEFAULT)),
                root,
                "バーチャルエネルギーは残り約3周",
            ),
        ).forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動タイヤ摩耗周回数は蓄積値だけを読み自動条件と状態を変更しない`() {
        val tracking =
            LmuWindowsPitTimingTrackingState(currentLap = 2, currentValue = 0.75, lastValidLapConsumption = 0.1)
        val state = LmuWindowsNarratorState(pitTimingTyreWear = LmuWindowsPitTimingItemState(trackingState = tracking))
        assertEquals(7, manualUseCase.manualPitTimingTyreWearRemainingLaps(state))
        listOf(
            tracking.copy(currentLap = -1),
            tracking.copy(lastValidLapConsumption = null),
            tracking.copy(lastValidLapConsumption = 0.0),
            tracking.copy(lastValidLapConsumption = -0.1),
            tracking.copy(currentValue = -0.2),
            tracking.copy(currentValue = Double.NaN),
            tracking.copy(currentValue = Double.POSITIVE_INFINITY),
            tracking.copy(lastValidLapConsumption = Double.NaN),
            tracking.copy(lastValidLapConsumption = Double.POSITIVE_INFINITY),
        ).forEach {
            val invalidState = state.copy(pitTimingTyreWear = LmuWindowsPitTimingItemState(trackingState = it))
            assertEquals(null, manualUseCase.manualPitTimingTyreWearRemainingLaps(invalidState))
        }
        val lessThanOneLap =
            state.copy(
                pitTimingTyreWear = LmuWindowsPitTimingItemState(trackingState = tracking.copy(currentValue = 0.05)),
            )
        assertEquals(0, manualUseCase.manualPitTimingTyreWearRemainingLaps(lessThanOneLap))
        assertEquals(tracking, state.pitTimingTyreWear.trackingState)
        val energyOnly =
            LmuWindowsNarratorState(pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = tracking))
        assertEquals(null, manualUseCase.manualPitTimingTyreWearRemainingLaps(energyOnly))
    }

    @Test
    fun `手動タイヤ摩耗周回数は文言と欠損と保存順を反映しPitTimingのRootを使う`() {
        val key = LmuWindowsReadoutItemKey.PitTiming.TyreWear.value
        val root = LmuWindowsReadoutItemKey.PitTiming.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(pitTimingTyreWear = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 2))
        val laps = LmuWindowsManualReadoutItem(key, "あと{laps}周 {unknown}", RemainingLaps(3))
        val wear = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT))
        listOf(
            Triple(listOf(laps), root, "あと3周 {unknown}"),
            Triple(listOf(laps.copy(value = RemainingLaps(0))), root, "タイヤは残り1周未満"),
            Triple(listOf(laps, wear), root, "あと3周 {unknown}、タイヤ80%"),
            Triple(listOf(wear, laps), tyre, "タイヤ80%、あと3周 {unknown}"),
            Triple(
                listOf(laps.copy(value = Ratio(1.0)), wear),
                root,
                "タイヤ摩耗の残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(
                listOf(laps.copy(value = RemainingLaps(-1)), wear),
                root,
                "タイヤ摩耗の残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(listOf(laps.copy(value = null)), root, "タイヤ摩耗の残り周回数はデータがありません"),
            Triple(
                listOf(laps.copy(value = RemainingLaps(-1)), wear.copy(value = null)),
                root,
                "タイヤ摩耗の残り周回数はデータがありません、タイヤ摩耗はデータがありません",
            ),
            Triple(listOf(laps.copy(textTemplate = "")), root, ""),
            Triple(listOf(laps.copy(textTemplate = "", value = RemainingLaps(0))), root, ""),
            Triple(listOf(laps, wear.copy(value = null)), root, "あと3周 {unknown}、タイヤ摩耗はデータがありません"),
            Triple(listOf(laps.copy(textTemplate = "タイヤは残り約{laps}周")), root, "タイヤは残り約3周"),
        ).forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動燃料周回数は文言と欠損と保存順を反映しRemainingFuelのRootを使う`() {
        val key = LmuWindowsReadoutItemKey.RemainingFuel.Laps.value
        val root = LmuWindowsReadoutItemKey.RemainingFuel.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(remainingFuelWarned = true)
        val laps = LmuWindowsManualReadoutItem(key, "あと{laps}周 {unknown}", RemainingLaps(3))
        val wear = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT))
        listOf(
            Triple(listOf(laps), root, "あと3周 {unknown}"),
            Triple(listOf(laps.copy(value = RemainingLaps(0))), root, "燃料は残り1周未満"),
            Triple(listOf(laps, wear), root, "あと3周 {unknown}、タイヤ80%"),
            Triple(listOf(wear, laps), tyre, "タイヤ80%、あと3周 {unknown}"),
            Triple(
                listOf(laps.copy(value = Ratio(1.0)), wear),
                root,
                "燃料残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(
                listOf(laps.copy(value = RemainingLaps(-1)), wear),
                root,
                "燃料残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(listOf(laps.copy(value = null)), root, "燃料残り周回数はデータがありません"),
            Triple(
                listOf(laps.copy(value = RemainingLaps(-1)), wear.copy(value = null)),
                root,
                "燃料残り周回数はデータがありません、タイヤ摩耗はデータがありません",
            ),
            Triple(listOf(laps.copy(textTemplate = "")), root, ""),
            Triple(listOf(laps.copy(textTemplate = "", value = RemainingLaps(0))), root, ""),
            Triple(listOf(laps, wear.copy(value = null)), root, "あと3周 {unknown}、タイヤ摩耗はデータがありません"),
            Triple(listOf(laps.copy(textTemplate = "燃料は残り約{laps}周")), root, "燃料は残り約3周"),
        ).forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動クラス内ギャップは前方の後に後方の秒差をVehicleApproachのRootで読む`() {
        val key = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
        val root = LmuWindowsReadoutItemKey.VehicleApproach.Root
        val state = LmuWindowsNarratorState()
        val gap =
            LmuWindowsClassCarGapData(
                gapAheadSeconds = 1.26,
                gapBehindSeconds = 3.04,
                classPosition = 2,
                classVehicleCount = 5,
            )
        val item = LmuWindowsManualReadoutItem(key, "前方{ahead}秒、後方{behind}秒", ClassCarGap(gap))
        listOf(
            Triple(listOf(item), root, "前方1.3秒、後方3.0秒"),
            Triple(
                listOf(item.copy(textTemplate = "後方{behind}秒 / 前方{ahead}秒 {unknown}")),
                root,
                "後方3.0秒 / 前方1.3秒 {unknown}",
            ),
            Triple(listOf(item.copy(textTemplate = "{ahead}")), root, "1.3"),
            Triple(
                listOf(item.copy(value = ClassCarGap(gap.copy(gapAheadSeconds = 0.0, gapBehindSeconds = 0.0)))),
                root,
                "前方0.0秒、後方0.0秒",
            ),
            Triple(listOf(item.copy(textTemplate = "")), root, ""),
        ).forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動クラス内ギャップはトップと最後尾で固定文言を読みデータありとして扱う`() {
        val key = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
        val state = LmuWindowsNarratorState()
        val top = LmuWindowsClassCarGapData(null, 2.0, classPosition = 1, classVehicleCount = 4)
        val last = LmuWindowsClassCarGapData(2.0, null, classPosition = 4, classVehicleCount = 4)
        val alone = LmuWindowsClassCarGapData(null, null, classPosition = 1, classVehicleCount = 1)
        val unknownPosition = LmuWindowsClassCarGapData(null, null, classPosition = null, classVehicleCount = 4)
        val unknownCount = LmuWindowsClassCarGapData(null, null, classPosition = 4, classVehicleCount = null)
        val template = "前方{ahead}秒、後方{behind}秒"
        listOf(
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(top)) to "クラス内先頭です、後方2.0秒",
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(last)) to "前方2.0秒、クラス内最後尾です",
            LmuWindowsManualReadoutItem(key, "{ahead}、{behind}", ClassCarGap(top)) to "なし、2.0",
            LmuWindowsManualReadoutItem(key, "{ahead}、{behind}", ClassCarGap(last)) to "2.0、なし",
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(alone)) to "クラス内先頭です、クラス内最後尾です",
            LmuWindowsManualReadoutItem(key, " ", ClassCarGap(top)) to "",
            LmuWindowsManualReadoutItem(key, "", ClassCarGap(last)) to "",
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(unknownCount)) to
                "クラス内前後車とのギャップはデータがありません",
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(unknownPosition)) to
                "クラス内前後車とのギャップはデータがありません",
        ).forEach { (item, text) ->
            val decision = manualUseCase.determineManualReadout(state, listOf(item))
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動クラス内ギャップは欠損や不正な秒差をデータ無しとして扱う`() {
        val key = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
        val state = LmuWindowsNarratorState()
        val tyre =
            LmuWindowsManualReadoutItem(
                LmuWindowsReadoutItemKey.TyreWear.Root.value,
                "タイヤ{percent}%",
                WheelRatio(0.8, WheelIndex.FRONT_LEFT),
            )
        val valid = LmuWindowsClassCarGapData(1.0, 1.0, classPosition = 2, classVehicleCount = 3)
        val name = "クラス内前後車とのギャップ"
        listOf(
            null,
            valid.copy(gapAheadSeconds = null, gapBehindSeconds = null),
            valid.copy(gapAheadSeconds = null),
            valid.copy(gapBehindSeconds = null),
            valid.copy(gapAheadSeconds = -0.1),
            valid.copy(gapBehindSeconds = -0.1),
            valid.copy(gapAheadSeconds = Double.NaN),
            valid.copy(gapBehindSeconds = Double.NaN),
            valid.copy(gapAheadSeconds = Double.POSITIVE_INFINITY),
            valid.copy(gapBehindSeconds = Double.NEGATIVE_INFINITY),
        ).forEach { data ->
            val item = LmuWindowsManualReadoutItem(key, "{ahead}、{behind}", data?.let { ClassCarGap(it) })
            val single = manualUseCase.determineManualReadout(state, listOf(item))
            assertEquals("${name}はデータがありません", single.events.single().narratedText)
            assertEquals(LmuWindowsReadoutItemKey.VehicleApproach.Root, single.events.single().readoutItemKey)
            val combined = manualUseCase.determineManualReadout(state, listOf(item, tyre))
            assertEquals("${name}はデータがありません、タイヤ80%", combined.events.single().narratedText)
        }
        val topWithoutBehind = LmuWindowsClassCarGapData(null, null, classPosition = 1, classVehicleCount = 3)
        assertEquals(
            "${name}はデータがありません",
            manualUseCase
                .determineManualReadout(
                    state,
                    listOf(LmuWindowsManualReadoutItem(key, "{ahead}、{behind}", ClassCarGap(topWithoutBehind))),
                ).events
                .single()
                .narratedText,
        )
    }

    @Test
    fun `手動自己ベストは正のラップタイムを読み欠損と保存順を反映し自動状態を維持する`() {
        val key = LmuWindowsReadoutItemKey.MyBestLap.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(personalBestMs = 80_000L)
        val best = LmuWindowsManualReadoutItem(key.value, "自己ベストラップ {laptime}", LapTimeMs(83_456L))
        val wear = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT))
        val cases =
            listOf(
                Triple(listOf(best), key, "自己ベストラップ 1分23秒456"),
                Triple(listOf(best, wear), key, "自己ベストラップ 1分23秒456、タイヤ80%"),
                Triple(listOf(wear, best), tyre, "タイヤ80%、自己ベストラップ 1分23秒456"),
                Triple(listOf(best.copy(value = Ratio(1.0)), wear), key, "自己ベストラップはデータがありません、タイヤ80%"),
                Triple(listOf(best.copy(value = LapTimeMs(0L)), wear), key, "自己ベストラップはデータがありません、タイヤ80%"),
                Triple(listOf(best.copy(value = LapTimeMs(-1L)), wear), key, "自己ベストラップはデータがありません、タイヤ80%"),
                Triple(listOf(best, wear.copy(value = null)), key, "自己ベストラップ 1分23秒456、タイヤ摩耗はデータがありません"),
                Triple(listOf(best.copy(value = null)), key, "自己ベストラップはデータがありません"),
                Triple(listOf(best.copy(value = LapTimeMs(0L))), key, "自己ベストラップはデータがありません"),
                Triple(
                    listOf(best.copy(value = LapTimeMs(-1L)), wear.copy(value = null)),
                    key,
                    "自己ベストラップはデータがありません、タイヤ摩耗はデータがありません",
                ),
                Triple(listOf(best.copy(textTemplate = "")), key, ""),
                Triple(listOf(best.copy(textTemplate = "記録{laptime} {unknown}")), key, "記録1分23秒456 {unknown}"),
            )
        cases.forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動判定の先頭キーは全対応キーを既存のイベントキーへ対応付け空リストは仮想エネルギーのRootを使う`() {
        val state = LmuWindowsNarratorState()
        val expected: Map<String, LmuWindowsReadoutItemKey> =
            mapOf(
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value to
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value to LmuWindowsReadoutItemKey.PitTiming.Root,
                LmuWindowsReadoutItemKey.PitTiming.TyreWear.value to LmuWindowsReadoutItemKey.PitTiming.Root,
                LmuWindowsReadoutItemKey.RemainingFuel.Laps.value to LmuWindowsReadoutItemKey.RemainingFuel.Root,
                LmuWindowsReadoutItemKey.RemainingFuel.Root.value to LmuWindowsReadoutItemKey.RemainingFuel.Root,
                LmuWindowsReadoutItemKey.ClassCarGap.Root.value to LmuWindowsReadoutItemKey.VehicleApproach.Root,
                LmuWindowsReadoutItemKey.TyreWear.Root.value to LmuWindowsReadoutItemKey.TyreWear.Root,
                LmuWindowsReadoutItemKey.BrakeWear.Root.value to LmuWindowsReadoutItemKey.BrakeWear.Root,
                LmuWindowsReadoutItemKey.BrakeTemperature.Root.value to LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                LmuWindowsReadoutItemKey.MyBestLap.Root.value to LmuWindowsReadoutItemKey.MyBestLap.Root,
                LmuWindowsReadoutItemKey.TyreTemperature.Root.value to LmuWindowsReadoutItemKey.TyreTemperature.Root,
                LmuWindowsReadoutItemKey.FfbClipping.Root.value to LmuWindowsReadoutItemKey.FfbClipping.Root,
            )
        assertEquals(lmuWindowsManualReadoutItemKeys().toSet(), expected.keys)
        expected.forEach { (key, eventKey) ->
            val item = LmuWindowsManualReadoutItem(key, "", null)
            val decision = manualUseCase.determineManualReadout(state, listOf(item))
            assertEquals(eventKey, decision.events.single().readoutItemKey)
        }
        val empty = manualUseCase.determineManualReadout(state, emptyList())
        assertEquals(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root, empty.events.single().readoutItemKey)
        assertEquals(MANUAL_READOUT_NO_ITEMS_TEXT, empty.events.single().narratedText)
    }

    @Test
    fun `LMUの手動判定はGT7の残り燃料キーを読み上げ対象にしない`() {
        val state = LmuWindowsNarratorState()
        val decision =
            manualUseCase.determineManualReadout(
                state,
                listOf(LmuWindowsManualReadoutItem("gt7_ps5_auto_remaining_fuel", "読まない", Ratio(0.5))),
            )
        assertEquals(state, decision.state)
        assertEquals(
            listOf(
                LmuWindowsManualReadoutText(
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    "読み上げる項目がありません",
                ),
            ),
            decision.events,
        )
    }

    @Test
    fun `手動FFB出力は出力値の絶対値を整数パーセントで読みクリッピング相当は100を読む`() {
        val key = LmuWindowsReadoutItemKey.FfbClipping.Root
        val state = LmuWindowsNarratorState(ffbClipping = true)
        val item =
            LmuWindowsManualReadoutItem(
                key.value,
                "FFB出力は{percent}%",
                LmuWindowsManualReadoutValue.FfbOutputRatio(0.456),
            )
        listOf(
            item to "FFB出力は46%",
            item.copy(value = LmuWindowsManualReadoutValue.FfbOutputRatio(1.0)) to "FFB出力は100%",
            item.copy(value = LmuWindowsManualReadoutValue.FfbOutputRatio(0.999)) to "FFB出力は99%",
            item.copy(value = LmuWindowsManualReadoutValue.FfbOutputRatio(1.2)) to "FFB出力は120%",
            item.copy(value = null) to "FFB出力はデータがありません",
        ).forEach { (target, text) ->
            val decision = manualUseCase.determineManualReadout(state, listOf(target))
            assertEquals(state, decision.state)
            assertEquals(key, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `項目キーに対応しない種別の値はデータなしとして読む`() {
        val state = LmuWindowsNarratorState()
        val gap = LmuWindowsClassCarGapData(1.0, 2.0)
        val cases =
            listOf(
                LmuWindowsReadoutItemKey.MyBestLap.Root to Ratio(0.5),
                LmuWindowsReadoutItemKey.TyreWear.Root to
                    LmuWindowsManualReadoutValue.WheelCelsius(90f, WheelIndex.FRONT_LEFT),
                LmuWindowsReadoutItemKey.BrakeWear.Root to
                    LmuWindowsManualReadoutValue.WheelCelsius(90f, WheelIndex.FRONT_LEFT),
                LmuWindowsReadoutItemKey.TyreTemperature.Root to Ratio(0.5),
                LmuWindowsReadoutItemKey.BrakeTemperature.Root to Ratio(0.5),
                LmuWindowsReadoutItemKey.TyreWear.Root to LapTimeMs(83_456L),
                LmuWindowsReadoutItemKey.MyBestLap.Root to LapTimeMs(0L),
                LmuWindowsReadoutItemKey.TyreWear.Root to Ratio(0.5),
                LmuWindowsReadoutItemKey.BrakeWear.Root to Ratio(0.5),
                LmuWindowsReadoutItemKey.TyreWear.Root to RemainingLaps(3),
                LmuWindowsReadoutItemKey.TyreWear.Root to ClassCarGap(gap),
                LmuWindowsReadoutItemKey.BrakeWear.Root to ClassCarGap(gap),
                LmuWindowsReadoutItemKey.FfbClipping.Root to Ratio(0.5),
                LmuWindowsReadoutItemKey.TyreWear.Root to LmuWindowsManualReadoutValue.FfbOutputRatio(1.0),
                LmuWindowsReadoutItemKey.FfbClipping.Root to LmuWindowsManualReadoutValue.FfbOutputRatio(Double.NaN),
            )
        cases.forEach { (key, value) ->
            val decision =
                manualUseCase.determineManualReadout(state, listOf(LmuWindowsManualReadoutItem(key.value, "x", value)))
            val name = lmuWindowsManualReadoutItemName(key.value)
            assertEquals("${name}はデータがありません", decision.events.single().narratedText)
        }
    }

    @Test
    fun `ブレーキとタイヤの温度はそれぞれ摂氏の有無で欠損判定し保存順に連結する`() {
        val brake = LmuWindowsReadoutItemKey.BrakeTemperature.Root
        val tyre = LmuWindowsReadoutItemKey.TyreTemperature.Root
        val brakeItem =
            LmuWindowsManualReadoutItem(
                brake.value,
                "{wheel}ブレーキ{celsius}℃",
                LmuWindowsManualReadoutValue.WheelCelsius(500.5f, WheelIndex.FRONT_RIGHT),
            )
        val tyreItem =
            LmuWindowsManualReadoutItem(
                tyre.value,
                "{wheel}タイヤ{celsius}℃",
                LmuWindowsManualReadoutValue.WheelCelsius(90.5f, WheelIndex.REAR_RIGHT),
            )
        val state = LmuWindowsNarratorState()
        val cases =
            listOf(
                listOf(brakeItem, tyreItem) to "フロントライトブレーキ501℃、リアライトタイヤ91℃",
                listOf(tyreItem, brakeItem) to "リアライトタイヤ91℃、フロントライトブレーキ501℃",
                listOf(brakeItem, tyreItem.copy(value = Ratio(1.0))) to "フロントライトブレーキ501℃、タイヤ温度はデータがありません",
                listOf(brakeItem.copy(value = null), tyreItem) to "ブレーキ温度はデータがありません、リアライトタイヤ91℃",
                listOf(brakeItem.copy(value = null), tyreItem.copy(value = Ratio(1.0))) to
                    "ブレーキ温度はデータがありません、タイヤ温度はデータがありません",
            )
        cases.forEach { (items, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動タイヤ温度は四捨五入と欠損と保存順を反映し警告状態を維持する`() {
        val key = LmuWindowsReadoutItemKey.TyreTemperature.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state =
            LmuWindowsNarratorState(
                tyreOverheating = true,
                previousGamePhaseForTyreLowWarning = SessionPhase.GARAGE,
            )
        val temperature =
            LmuWindowsManualReadoutItem(
                key.value,
                "{wheel}のタイヤ温度は{celsius}℃",
                LmuWindowsManualReadoutValue.WheelCelsius(90.5f, WheelIndex.FRONT_LEFT),
            )
        val tyreItem = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT))
        val cases =
            listOf(
                Triple(listOf(temperature), key, "フロントレフトのタイヤ温度は91℃"),
                Triple(
                    listOf(
                        temperature.copy(
                            value = LmuWindowsManualReadoutValue.WheelCelsius(90.4f, WheelIndex.REAR_LEFT),
                        ),
                    ),
                    key,
                    "リアレフトのタイヤ温度は90℃",
                ),
                Triple(listOf(temperature, tyreItem), key, "フロントレフトのタイヤ温度は91℃、タイヤ80%"),
                Triple(listOf(tyreItem, temperature), tyre, "タイヤ80%、フロントレフトのタイヤ温度は91℃"),
                Triple(listOf(temperature.copy(value = null), tyreItem), key, "タイヤ温度はデータがありません、タイヤ80%"),
                Triple(listOf(temperature, tyreItem.copy(value = null)), key, "フロントレフトのタイヤ温度は91℃、タイヤ摩耗はデータがありません"),
                Triple(listOf(temperature.copy(value = null)), key, "タイヤ温度はデータがありません"),
                Triple(
                    listOf(temperature.copy(value = null), tyreItem.copy(value = null)),
                    key,
                    "タイヤ温度はデータがありません、タイヤ摩耗はデータがありません",
                ),
                Triple(listOf(temperature.copy(textTemplate = "")), key, ""),
                Triple(
                    listOf(temperature.copy(textTemplate = "{wheel}温度{celsius}℃ {unknown}")),
                    key,
                    "フロントレフト温度91℃ {unknown}",
                ),
            )
        cases.forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動ブレーキ温度は四捨五入と欠損と保存順を反映し警告状態を維持する`() {
        val key = LmuWindowsReadoutItemKey.BrakeTemperature.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(brakeOverheating = true)
        val temperature =
            LmuWindowsManualReadoutItem(
                key.value,
                "{wheel}のブレーキ温度は{celsius}℃",
                LmuWindowsManualReadoutValue.WheelCelsius(500.5f, WheelIndex.FRONT_LEFT),
            )
        val tyreItem = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT))
        val cases =
            listOf(
                Triple(listOf(temperature), key, "フロントレフトのブレーキ温度は501℃"),
                Triple(
                    listOf(
                        temperature.copy(
                            value = LmuWindowsManualReadoutValue.WheelCelsius(500.4f, WheelIndex.REAR_LEFT),
                        ),
                    ),
                    key,
                    "リアレフトのブレーキ温度は500℃",
                ),
                Triple(listOf(temperature, tyreItem), key, "フロントレフトのブレーキ温度は501℃、タイヤ80%"),
                Triple(listOf(tyreItem, temperature), tyre, "タイヤ80%、フロントレフトのブレーキ温度は501℃"),
                Triple(listOf(temperature.copy(value = null), tyreItem), key, "ブレーキ温度はデータがありません、タイヤ80%"),
                Triple(listOf(temperature, tyreItem.copy(value = null)), key, "フロントレフトのブレーキ温度は501℃、タイヤ摩耗はデータがありません"),
                Triple(listOf(temperature.copy(value = null)), key, "ブレーキ温度はデータがありません"),
                Triple(
                    listOf(temperature.copy(value = null), tyreItem.copy(value = null)),
                    key,
                    "ブレーキ温度はデータがありません、タイヤ摩耗はデータがありません",
                ),
                Triple(listOf(temperature.copy(textTemplate = "")), key, ""),
                Triple(
                    listOf(temperature.copy(textTemplate = "{wheel}温度{celsius}℃ {unknown}")),
                    key,
                    "フロントレフト温度501℃ {unknown}",
                ),
            )
        cases.forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動ブレーキ残量を含むセットは欠損名と空文言と保存順を反映する`() {
        val brake = LmuWindowsReadoutItemKey.BrakeWear.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(brakeWearWarned = true)
        val brakeItem =
            LmuWindowsManualReadoutItem(
                brake.value,
                "{wheel}ブレーキ{percent}%",
                WheelRatio(0.425, WheelIndex.REAR_LEFT),
            )
        val tyreItem = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT))
        val cases =
            listOf(
                Triple(listOf(brakeItem, tyreItem), brake, "リアレフトブレーキ43%、タイヤ80%"),
                Triple(listOf(tyreItem, brakeItem), tyre, "タイヤ80%、リアレフトブレーキ43%"),
                Triple(listOf(brakeItem.copy(value = null), tyreItem), brake, "ブレーキ残量はデータがありません、タイヤ80%"),
                Triple(listOf(brakeItem.copy(value = null)), brake, "ブレーキ残量はデータがありません"),
                Triple(listOf(brakeItem.copy(textTemplate = "")), brake, ""),
            )
        cases.forEach { (items, key, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(key, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動燃料は保存順と欠損を反映し先頭のキーと警告済み状態を維持する`() {
        val fuel = LmuWindowsReadoutItemKey.RemainingFuel.Root
        val energy = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
        val fuelItem = LmuWindowsManualReadoutItem(fuel.value, "燃料は残り{percent}%", Ratio(0.425))
        val energyItem = LmuWindowsManualReadoutItem(energy.value, "VE{percent}%", Ratio(0.8))
        val state = LmuWindowsNarratorState(remainingFuelWarned = true, remainingVirtualEnergyWarned = true)
        val cases =
            listOf(
                Triple(listOf(fuelItem), fuel, "燃料は残り43%"),
                Triple(listOf(fuelItem, energyItem), fuel, "燃料は残り43%、VE80%"),
                Triple(listOf(energyItem, fuelItem), energy, "VE80%、燃料は残り43%"),
                Triple(listOf(fuelItem.copy(value = null), energyItem), fuel, "燃料残量はデータがありません、VE80%"),
                Triple(listOf(fuelItem.copy(value = null)), fuel, "燃料残量はデータがありません"),
                Triple(
                    listOf(fuelItem.copy(value = null), energyItem.copy(value = null)),
                    fuel,
                    "燃料残量はデータがありません、バーチャルエネルギー残量はデータがありません",
                ),
                Triple(listOf(fuelItem.copy(textTemplate = "")), fuel, ""),
            )
        cases.forEach { (items, key, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(listOf(LmuWindowsManualReadoutText(key, text)), decision.events)
        }
    }

    @Test
    fun `手動セットは比率を整数パーセントへ四捨五入して警告状態を維持する`() {
        val state = LmuWindowsNarratorState(tyreWearWarned = true, remainingVirtualEnergyWarned = true)
        val keys =
            listOf(
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                LmuWindowsReadoutItemKey.RemainingFuel.Root,
            )
        keys.forEach { key ->
            listOf(0.0 to "0", 0.424 to "42", 0.425 to "43", 1.0 to "100").forEach { (ratio, percent) ->
                val decision =
                    manualUseCase.determineManualReadout(
                        state,
                        listOf(LmuWindowsManualReadoutItem(key.value, "残り{percent}%", Ratio(ratio))),
                    )
                assertEquals(state, decision.state)
                assertEquals("残り$percent%", decision.events.single().narratedText)
                assertEquals(key, decision.events.single().readoutItemKey)
            }
        }
    }

    @Test
    fun `手動セットは順序と文言を維持して一イベントへ連結し欠損は項目名で伝える`() {
        val energy = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val energyItem = LmuWindowsManualReadoutItem(energy.value, "VE{percent}%", Ratio(0.5))
        val tyreItem = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT))
        val state = LmuWindowsNarratorState(remainingVirtualEnergyWarned = true, tyreWearWarned = true)
        val cases =
            listOf(
                Triple(listOf(energyItem, tyreItem), energy, "VE50%、タイヤ80%"),
                Triple(listOf(tyreItem, energyItem), tyre, "タイヤ80%、VE50%"),
                Triple(listOf(energyItem.copy(value = null), tyreItem), energy, "バーチャルエネルギー残量はデータがありません、タイヤ80%"),
                Triple(listOf(tyreItem.copy(value = null), energyItem), tyre, "タイヤ摩耗はデータがありません、VE50%"),
                Triple(
                    listOf(energyItem.copy(value = null), tyreItem.copy(value = null)),
                    energy,
                    "バーチャルエネルギー残量はデータがありません、タイヤ摩耗はデータがありません",
                ),
                Triple(listOf(tyreItem.copy(value = null)), tyre, "タイヤ摩耗はデータがありません"),
                Triple(emptyList(), energy, "読み上げる項目がありません"),
                Triple(listOf(LmuWindowsManualReadoutItem("unknown", "無視", Ratio(1.0))), energy, "読み上げる項目がありません"),
                Triple(listOf(energyItem.copy(textTemplate = "")), energy, ""),
                Triple(listOf(energyItem.copy(textTemplate = " "), tyreItem), energy, "タイヤ80%"),
                Triple(listOf(energyItem.copy(textTemplate = ""), tyreItem.copy(textTemplate = " ")), energy, ""),
            )
        cases.forEach { (items, key, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            val event = LmuWindowsManualReadoutText(key, text)
            assertEquals(listOf(event), decision.events)
            assertEquals(text, event.narratedText)
            assertEquals(event.copy(resolvedText = "解決済み"), event.withResolvedText("解決済み"))
        }
    }

    @Test
    fun `手動セットは対応項目を先頭の上限件数までに切り詰めて開始音のキーも切り詰め後の先頭を使う`() {
        val energy = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val fuel = LmuWindowsReadoutItemKey.RemainingFuel.Root
        val brake = LmuWindowsReadoutItemKey.BrakeWear.Root
        val state = LmuWindowsNarratorState()
        val items =
            listOf(
                LmuWindowsManualReadoutItem(energy.value, "VE{percent}%", Ratio(0.5)),
                LmuWindowsManualReadoutItem("unknown", "無視", Ratio(1.0)),
                LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", WheelRatio(0.8, WheelIndex.FRONT_LEFT)),
                LmuWindowsManualReadoutItem(fuel.value, "燃料{percent}%", Ratio(0.4)),
                LmuWindowsManualReadoutItem(brake.value, "ブレーキ{percent}%", WheelRatio(0.3, WheelIndex.FRONT_LEFT)),
            )

        val decision = manualUseCase.determineManualReadout(state, items)

        assertEquals(listOf(LmuWindowsManualReadoutText(energy, "VE50%、タイヤ80%、燃料40%")), decision.events)
    }

    @Test
    fun `手動タイヤ摩耗は最も摩耗した輪名と整数パーセントを読み警告状態を維持する`() {
        val state = LmuWindowsNarratorState(tyreWearWarned = true)
        val key = LmuWindowsReadoutItemKey.TyreWear.Root
        listOf(0.0 to "0", 0.424 to "42", 0.425 to "43", 1.0 to "100").forEach { (ratio, percent) ->
            val decision =
                manualUseCase.determineManualReadout(
                    state,
                    listOf(
                        LmuWindowsManualReadoutItem(
                            key.value,
                            "{wheel}は残り{percent}%",
                            WheelRatio(ratio, WheelIndex.REAR_RIGHT),
                        ),
                    ),
                )
            assertEquals(state, decision.state)
            assertEquals("リアライトは残り$percent%", decision.events.single().narratedText)
            assertEquals(key, decision.events.single().readoutItemKey)
        }
    }

    @Test
    fun `手動セットは非有限の比率をデータ無しとして扱う`() {
        val key = LmuWindowsReadoutItemKey.TyreWear.Root
        val missing =
            manualUseCase.determineManualReadout(
                LmuWindowsNarratorState(),
                listOf(LmuWindowsManualReadoutItem(key.value, "残り{percent}%", null)),
            )
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { ratio ->
            val decision =
                manualUseCase.determineManualReadout(
                    LmuWindowsNarratorState(),
                    listOf(
                        LmuWindowsManualReadoutItem(
                            key.value,
                            "残り{percent}%",
                            WheelRatio(ratio, WheelIndex.FRONT_LEFT),
                        ),
                    ),
                )
            assertEquals(missing, decision)
        }
    }
}
