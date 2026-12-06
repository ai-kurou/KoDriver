package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AutoReadoutListItemTypeAceWindowsTest {
    init {
        registerAllReadoutItemKeys()
    }

    @Test
    fun `ace_windows のRootキーは対応するAceWindowsの項目種別を返す`() {
        mapOf(
            AceWindowsReadoutItemKey.RemainingFuel.Root to AceWindowsAutoReadoutListItemType.RemainingFuel,
            AceWindowsReadoutItemKey.Flag.Root to AceWindowsAutoReadoutListItemType.Flag,
            AceWindowsReadoutItemKey.MyBestLap.Root to AceWindowsAutoReadoutListItemType.MyBestLap,
            AceWindowsReadoutItemKey.RemainingFuelLaps.Root to AceWindowsAutoReadoutListItemType.RemainingFuelLaps,
            AceWindowsReadoutItemKey.TyreTemperature.Root to AceWindowsAutoReadoutListItemType.TyreTemperature,
            AceWindowsReadoutItemKey.BrakeTemperature.Root to AceWindowsAutoReadoutListItemType.BrakeTemperature,
            AceWindowsReadoutItemKey.VehicleApproach.Root to AceWindowsAutoReadoutListItemType.VehicleApproach,
        ).forEach { (key, expected) ->
            assertEquals(expected, AutoReadoutListItemType.fromId(Simulator.AceWindows, key))
        }
    }

    @Test
    fun `ace_windows のFFBクリッピングは詳細画面の追加までは項目種別を返さない`() {
        assertNull(AutoReadoutListItemType.fromId(Simulator.AceWindows, AceWindowsReadoutItemKey.FfbClipping.Root))
    }

    @Test
    fun `ace_windows でシミュレーターに属さないキーは null を返す`() {
        assertNull(AutoReadoutListItemType.fromId(Simulator.AceWindows, Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root))
    }

    @Test
    fun `ace_windows の非Rootキーと他シミュレーターのRootキーは null を返す`() {
        assertNull(AceWindowsAutoReadoutListItemType.fromId(AceWindowsReadoutItemKey.Flag.WhiteFlag))
        assertNull(AceWindowsAutoReadoutListItemType.fromId(LmuWindowsReadoutItemKey.Flag.Root))
    }

    @Test
    fun `ace_windows のデフォルト並び順はフラッグ・車両接近・燃料残り周回数・燃料残量・タイヤ温度・ブレーキ温度・自己ベストラップ・FFBクリッピングの順`() {
        assertEquals(
            listOf(
                AceWindowsReadoutItemKey.Flag.Root,
                AceWindowsReadoutItemKey.VehicleApproach.Root,
                AceWindowsReadoutItemKey.RemainingFuelLaps.Root,
                AceWindowsReadoutItemKey.RemainingFuel.Root,
                AceWindowsReadoutItemKey.TyreTemperature.Root,
                AceWindowsReadoutItemKey.BrakeTemperature.Root,
                AceWindowsReadoutItemKey.MyBestLap.Root,
                AceWindowsReadoutItemKey.FfbClipping.Root,
            ),
            AutoReadoutListItemType.defaultOrder(Simulator.AceWindows),
        )
    }
}
