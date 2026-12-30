package kurou.kodriver.feature.autoreadoutlist

import androidx.compose.ui.graphics.Color
import kurou.kodriver.core.designsystem.ExtendedColorScheme
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AutoReadoutItemCategoryTest {
    @Test
    fun `LMUの項目を手動タブと同じカテゴリに分類する`() {
        val expected =
            mapOf(
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to ManualReadoutItemCategory.VIRTUAL_ENERGY,
                LmuWindowsReadoutItemKey.RemainingFuel.Root to ManualReadoutItemCategory.FUEL,
                LmuWindowsReadoutItemKey.TyreTemperature.Root to ManualReadoutItemCategory.TYRE,
                LmuWindowsReadoutItemKey.TyreWear.Root to ManualReadoutItemCategory.TYRE,
                LmuWindowsReadoutItemKey.BrakeTemperature.Root to ManualReadoutItemCategory.BRAKE,
                LmuWindowsReadoutItemKey.BrakeWear.Root to ManualReadoutItemCategory.BRAKE,
                LmuWindowsReadoutItemKey.MyBestLap.Root to ManualReadoutItemCategory.TIME,
            )
        assertEquals(
            ManualReadoutItemCategory.FORCE_FEEDBACK,
            autoReadoutItemCategory(LmuWindowsReadoutItemKey.FfbClipping.Root),
        )
        for ((key, category) in expected) {
            assertEquals(category, autoReadoutItemCategory(key), key.value)
        }
    }

    @Test
    fun `LMUのカテゴリを持たない項目はnullを返す`() {
        val keys: List<ReadoutItemKey> =
            listOf(
                LmuWindowsReadoutItemKey.VehicleApproach.Root,
                LmuWindowsReadoutItemKey.Flag.Root,
                LmuWindowsReadoutItemKey.VehicleDamage.Root,
                LmuWindowsReadoutItemKey.PitTiming.Root,
                LmuWindowsReadoutItemKey.ClassCarGap.Root,
            )
        for (key in keys) {
            assertNull(autoReadoutItemCategory(key), key.value)
        }
    }

    @Test
    fun `GT7の全項目をカテゴリに分類する`() {
        val expected =
            mapOf(
                Gt7Ps5ReadoutItemKey.MyBestLap.Root to ManualReadoutItemCategory.TIME,
                Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root to ManualReadoutItemCategory.FUEL,
                Gt7Ps5ReadoutItemKey.RemainingFuel.Root to ManualReadoutItemCategory.FUEL,
                Gt7Ps5ReadoutItemKey.TyreTemperature.Root to ManualReadoutItemCategory.TYRE,
            )
        for ((key, category) in expected) {
            assertEquals(category, autoReadoutItemCategory(key), key.value)
        }
    }

    @Test
    fun `ACEの項目を分類しフラッグと車両接近はnullを返す`() {
        val expected =
            mapOf(
                AceWindowsReadoutItemKey.RemainingFuel.Root to ManualReadoutItemCategory.FUEL,
                AceWindowsReadoutItemKey.RemainingFuelLaps.Root to ManualReadoutItemCategory.FUEL,
                AceWindowsReadoutItemKey.TyreTemperature.Root to ManualReadoutItemCategory.TYRE,
                AceWindowsReadoutItemKey.BrakeTemperature.Root to ManualReadoutItemCategory.BRAKE,
                AceWindowsReadoutItemKey.MyBestLap.Root to ManualReadoutItemCategory.TIME,
            )
        for ((key, category) in expected) {
            assertEquals(category, autoReadoutItemCategory(key), key.value)
        }
        assertNull(autoReadoutItemCategory(AceWindowsReadoutItemKey.VehicleApproach.Root))
        assertNull(autoReadoutItemCategory(AceWindowsReadoutItemKey.Flag.Root))
        assertEquals(
            ManualReadoutItemCategory.FORCE_FEEDBACK,
            autoReadoutItemCategory(AceWindowsReadoutItemKey.FfbClipping.Root),
        )
    }

    @Test
    fun `ACRのブレーキ温度はブレーキに分類する`() {
        assertEquals(
            ManualReadoutItemCategory.BRAKE,
            autoReadoutItemCategory(AcrWindowsReadoutItemKey.BrakeTemperature.Root),
        )
    }

    @Test
    fun `ACRの残り距離は距離に分類する`() {
        assertEquals(
            ManualReadoutItemCategory.DISTANCE,
            autoReadoutItemCategory(AcrWindowsReadoutItemKey.RemainingDistance.Root),
        )
    }

    @Test
    fun `どのシミュレーターにも属さないキーはnullを返す`() {
        val key =
            object : ReadoutItemKey {
                override val value = "unknown"
            }

        assertNull(autoReadoutItemCategory(key))
    }

    @Test
    fun `カテゴリごとに拡張カラーの対応する色を返す`() {
        val colors =
            ExtendedColorScheme(
                warningContainer = Color.Unspecified,
                onWarningContainer = Color.Unspecified,
                heatCool = Color.Unspecified,
                heatOk = Color.Unspecified,
                heatWarm = Color.Unspecified,
                heatHot = Color.Unspecified,
                categoryVirtualEnergy = Color(0xFF000001),
                categoryFuel = Color(0xFF000002),
                categoryTyre = Color(0xFF000003),
                categoryBrake = Color(0xFF000004),
                categoryTime = Color(0xFF000005),
                categoryDistance = Color(0xFF000006),
                categoryForceFeedback = Color(0xFF000007),
                categoryEngine = Color(0xFF000008),
                categoryIncident = Color(0xFF000009),
            )

        val expected =
            mapOf(
                ManualReadoutItemCategory.VIRTUAL_ENERGY to colors.categoryVirtualEnergy,
                ManualReadoutItemCategory.FUEL to colors.categoryFuel,
                ManualReadoutItemCategory.TYRE to colors.categoryTyre,
                ManualReadoutItemCategory.BRAKE to colors.categoryBrake,
                ManualReadoutItemCategory.TIME to colors.categoryTime,
                ManualReadoutItemCategory.DISTANCE to colors.categoryDistance,
                ManualReadoutItemCategory.FORCE_FEEDBACK to colors.categoryForceFeedback,
                ManualReadoutItemCategory.ENGINE to colors.categoryEngine,
                ManualReadoutItemCategory.INCIDENT to colors.categoryIncident,
            )
        for ((category, color) in expected) {
            assertEquals(color, autoReadoutCategoryColor(category, colors), category.name)
        }
    }

    @Test
    fun `iRacingの自己ベストラップはタイムで燃料残量は燃料に分類しフラッグと車両接近はnullを返す`() {
        assertEquals(
            ManualReadoutItemCategory.TIME,
            autoReadoutItemCategory(IracingWindowsReadoutItemKey.MyBestLap.Root),
        )
        assertEquals(
            ManualReadoutItemCategory.FUEL,
            autoReadoutItemCategory(IracingWindowsReadoutItemKey.RemainingFuel.Root),
        )
        assertEquals(
            ManualReadoutItemCategory.FUEL,
            autoReadoutItemCategory(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root),
        )
        assertNull(autoReadoutItemCategory(IracingWindowsReadoutItemKey.VehicleApproach.Root))
        assertNull(autoReadoutItemCategory(IracingWindowsReadoutItemKey.Flag.Root))
        assertNull(autoReadoutItemCategory(IracingWindowsReadoutItemKey.FfbClipping.Root))
        assertNull(autoReadoutItemCategory(IracingWindowsReadoutItemKey.PitLimiter.Root))
        assertEquals(
            ManualReadoutItemCategory.INCIDENT,
            autoReadoutItemCategory(IracingWindowsReadoutItemKey.IncidentPoint.Root),
        )
        assertEquals(
            ManualReadoutItemCategory.ENGINE,
            autoReadoutItemCategory(IracingWindowsReadoutItemKey.EngineWarning.Root),
        )
    }
}
