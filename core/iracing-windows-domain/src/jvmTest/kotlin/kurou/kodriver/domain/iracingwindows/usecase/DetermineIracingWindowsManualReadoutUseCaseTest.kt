package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsManualReadoutText
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LapEstimateNote
import kurou.kodriver.domain.model.MANUAL_READOUT_NO_ITEMS_TEXT
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsManualReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsManualReadoutUseCase()
    private val key = IracingWindowsReadoutItemKey.MyBestLap.Root
    private val fuelKey = IracingWindowsReadoutItemKey.RemainingFuel.Root

    private val engineKey = IracingWindowsReadoutItemKey.EngineWarning.Root

    private fun telemetry(
        best: Float = 0f,
        fuel: Float = 0f,
    ) = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, best, 0f, fuel)

    private fun text(
        best: Float?,
        itemKeys: List<String> = listOf(key.value),
        template: String? = null,
    ): String {
        val set = ManualReadoutSet("set", itemKeys, itemTexts = template?.let { mapOf(key.value to it) }.orEmpty())
        val result = useCase.determineManualReadout(set, best?.let { telemetry(best = it) }, null, null, null, null)
        assertEquals(IracingWindowsManualReadoutText(result.text, key), result)
        return result.text
    }

    private fun fuelText(
        fuel: Float?,
        template: String? = null,
    ): String {
        val set =
            ManualReadoutSet(
                "set",
                listOf(fuelKey.value),
                itemTexts = template?.let { mapOf(fuelKey.value to it) }.orEmpty(),
            )
        // 鮮度切れの値は燃料に使わないことを確かめるため、最後の受信値には常に有効な残量を入れる。
        val result =
            useCase
                .determineManualReadout(
                    set,
                    telemetry(fuel = 0.9f),
                    fuel?.let { telemetry(fuel = it) },
                    null,
                    null,
                    null,
                )
        assertEquals(IracingWindowsManualReadoutText(result.text, fuelKey), result)
        return result.text
    }

    @Test
    fun `自己ベストラップを既定文言または保存文言で読み上げる`() {
        assertEquals("自己ベストラップ 1分23秒456", text(83.456f))
        assertEquals("ベスト 1分23秒456", text(83.456f, template = "ベスト {laptime}"))
        assertEquals("", text(83.456f, template = " "))
    }

    @Test
    fun `燃料残量を整数パーセントにして既定文言または保存文言で読み上げる`() {
        assertEquals("燃料は残り43%", fuelText(0.426f))
        assertEquals("燃料は残り100%", fuelText(1f))
        assertEquals("残量43", fuelText(0.426f, template = "残量{percent}"))
        assertEquals("", fuelText(0.426f, template = " "))
    }

    @Test
    fun `未受信と未計測と範囲外はデータ無しにする`() {
        val noLap = manualReadoutNoDataText("自己ベストラップ")
        assertEquals(noLap, text(null))
        assertEquals(noLap, text(-1f))
        val noFuel = manualReadoutNoDataText("燃料残量")
        listOf(null, 0f, -0.1f, 1.01f, Float.NaN, Float.POSITIVE_INFINITY).forEach {
            assertEquals(noFuel, fuelText(it), "fuel=$it")
        }
    }

    @Test
    fun `複数の項目は保存順に連結し開始音のキーは先頭の対応項目にする`() {
        val data = telemetry(best = 83.456f, fuel = 0.5f)
        val set = ManualReadoutSet("set", listOf("unknown", key.value, fuelKey.value))

        assertEquals(
            IracingWindowsManualReadoutText("自己ベストラップ 1分23秒456、燃料は残り50%", key),
            useCase.determineManualReadout(set, data, data, null, null, null),
        )
        assertEquals(
            IracingWindowsManualReadoutText("燃料は残り50%、自己ベストラップ 1分23秒456", fuelKey),
            useCase
                .determineManualReadout(
                    set.copy(itemKeys = listOf(fuelKey.value, key.value)),
                    data,
                    data,
                    null,
                    null,
                    null,
                ),
        )
    }

    @Test
    fun `エンジン警告は出ている警告の名前を定義順に読み上げる`() {
        fun engineText(
            warnings: Set<IracingWindowsEngineWarningType>?,
            fresh: Boolean = true,
            template: String? = null,
        ): String {
            val set =
                ManualReadoutSet(
                    "set",
                    listOf(engineKey.value),
                    itemTexts = template?.let { mapOf(engineKey.value to it) }.orEmpty(),
                )
            val result =
                useCase.determineManualReadout(
                    set,
                    telemetry(),
                    telemetry().takeIf { fresh },
                    warnings?.let { IracingWindowsEngineWarningData(it) },
                    null,
                    null,
                )
            assertEquals(IracingWindowsManualReadoutText(result.text, engineKey), result)
            return result.text
        }
        val all = IracingWindowsEngineWarningType.entries.reversed().toSet()
        val noData = manualReadoutNoDataText("エンジン警告")

        assertEquals("水温警告、燃圧警告、油圧警告、油温警告", engineText(all))
        assertEquals(
            "警告は油圧警告",
            engineText(setOf(IracingWindowsEngineWarningType.OIL_PRESSURE), template = "警告は{warnings}"),
        )
        assertEquals("エンジン警告はありません", engineText(emptySet()))
        assertEquals(noData, engineText(null))
        assertEquals(noData, engineText(all, fresh = false))
        assertEquals("", engineText(all, template = " "))
    }

    @Test
    fun `対応する項目がなければ燃料残量のキーで項目なしの文言にする`() {
        assertEquals(
            IracingWindowsManualReadoutText(MANUAL_READOUT_NO_ITEMS_TEXT, fuelKey),
            useCase.determineManualReadout(ManualReadoutSet("set", listOf("unknown")), null, null, null, null, null),
        )
    }

    @Test
    fun `手動読み上げの項目定義はプレビュー文言を持つ`() {
        registerIracingWindowsReadoutItemKeys()
        val definitions =
            ReadoutItemKeyRegistry.manualReadoutSpecOf(Simulator.IracingWindows.id)?.itemDefinitions.orEmpty()

        val incidentKey = IracingWindowsReadoutItemKey.IncidentPoint.Root.value
        val lapsKey = IracingWindowsReadoutItemKey.RemainingFuelLaps.Root.value
        val ffbKey = IracingWindowsReadoutItemKey.FfbClipping.Root.value
        assertEquals(
            listOf(fuelKey.value, lapsKey, key.value, engineKey.value, incidentKey, ffbKey),
            definitions.keys.toList(),
        )
        val ffb = definitions.getValue(ffbKey)
        assertEquals("出力100", ffb.previewFormatter("出力{percent}"))
        assertEquals(listOf("{laps}"), ffb.findUnknownPlaceholders("{percent}{laps}"))
        val laps = definitions.getValue(lapsKey)
        assertEquals(LapEstimateNote.AFTER_LAUNCH_EXCLUDING_PIT, laps.lapEstimateNote)
        assertEquals("あと3周", laps.previewFormatter("あと{laps}周"))
        assertEquals(listOf("{percent}"), laps.findUnknownPlaceholders("{laps}{percent}"))
        assertEquals("合計4", definitions.getValue(incidentKey).previewFormatter("合計{points}"))
        assertEquals("ベスト 1分23秒456", definitions.getValue(key.value).previewFormatter("ベスト {laptime}"))
        assertEquals("残量50", definitions.getValue(fuelKey.value).previewFormatter("残量{percent}"))
        val engine = definitions.getValue(engineKey.value)
        assertEquals("注意、水温警告、油圧警告", engine.previewFormatter("注意、{warnings}"))
        assertEquals(listOf("{percent}"), engine.findUnknownPlaceholders("{warnings}{percent}"))
    }

    @Test
    fun `インシデントポイントは最後の累計を読み、テレメトリや累計がなければデータ無しにする`() {
        val key = IracingWindowsReadoutItemKey.IncidentPoint.Root

        fun text(
            points: Int?,
            fresh: Boolean = true,
            template: String? = null,
        ): String {
            val set =
                ManualReadoutSet(
                    "set",
                    listOf(key.value),
                    itemTexts = template?.let { mapOf(key.value to it) }.orEmpty(),
                )
            val data = telemetry().takeIf { fresh }
            val result = useCase.determineManualReadout(set, data, data, null, points, null)
            assertEquals(IracingWindowsManualReadoutText(result.text, key), result)
            return result.text
        }

        assertEquals("インシデント 4ポイント", text(4))
        assertEquals("合計0", text(0, template = "合計{points}"))
        assertEquals("インシデントポイントはデータがありません", text(null))
        assertEquals("インシデントポイントはデータがありません", text(4, fresh = false))
        assertEquals("", text(4, template = " "))
    }

    @Test
    fun `燃料残り周回数は残量を消費量で割って切り捨て、算出できなければデータ無しにする`() {
        val lapsKey = IracingWindowsReadoutItemKey.RemainingFuelLaps.Root

        fun text(
            fuelLiters: Float?,
            consumptionLiters: Float? = 2f,
            template: String? = null,
        ): String {
            val set =
                ManualReadoutSet(
                    "set",
                    listOf(lapsKey.value),
                    itemTexts = template?.let { mapOf(lapsKey.value to it) }.orEmpty(),
                )
            val data = fuelLiters?.let { telemetry().copy(fuelLevelLiters = it) }
            val result = useCase.determineManualReadout(set, data, data, null, null, consumptionLiters)
            assertEquals(IracingWindowsManualReadoutText(result.text, lapsKey), result)
            return result.text
        }
        val noData = manualReadoutNoDataText("燃料残り周回数")

        assertEquals("燃料は残り約3周", text(7.9f))
        assertEquals("あと1000周", text(2000f, template = "あと{laps}周"))
        assertEquals("燃料は残り1周未満", text(1.9f))
        assertEquals("", text(7.9f, template = " "))
        assertEquals(noData, text(null))
        assertEquals(noData, text(7.9f, consumptionLiters = null))
        assertEquals(noData, text(0f))
        assertEquals(noData, text(Float.NaN))
        assertEquals(noData, text(2002f))
    }

    @Test
    fun `FFB出力は現在値を整数パーセントで読み、クリッピング未満は99を上限にする`() {
        val ffbKey = IracingWindowsReadoutItemKey.FfbClipping.Root

        fun text(
            ratio: Float?,
            template: String? = null,
        ): String {
            val set =
                ManualReadoutSet(
                    "set",
                    listOf(ffbKey.value),
                    itemTexts = template?.let { mapOf(ffbKey.value to it) }.orEmpty(),
                )
            val data = ratio?.let { telemetry().copy(steeringWheelPctTorque = it) }
            // 鮮度切れの値は使わないことを確かめるため、最後の受信値には常に有効な値を入れる。
            val result = useCase.determineManualReadout(set, telemetry(), data, null, null, null)
            assertEquals(IracingWindowsManualReadoutText(result.text, ffbKey), result)
            return result.text
        }
        val noData = manualReadoutNoDataText("FFB出力")

        assertEquals("FFB出力は0%", text(0f))
        assertEquals("FFB出力は43%", text(0.426f))
        assertEquals("FFB出力は99%", text(0.999f))
        assertEquals("FFB出力は100%", text(1f))
        assertEquals("出力43", text(0.426f, template = "出力{percent}"))
        assertEquals("", text(0.426f, template = " "))
        listOf(null, -0.1f, Float.NaN, Float.POSITIVE_INFINITY).forEach {
            assertEquals(noData, text(it), "ratio=$it")
        }
    }
}
