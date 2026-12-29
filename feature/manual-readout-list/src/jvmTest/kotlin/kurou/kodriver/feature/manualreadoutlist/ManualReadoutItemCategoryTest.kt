package kurou.kodriver.feature.manualreadoutlist

import kurou.kodriver.core.designsystem.ReadoutBackground
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.gt7ps5.model.gt7Ps5ManualReadoutItemDefinitions
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ManualReadoutItemCategoryTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `全simulatorの手動読み上げ項目定義を定義のカテゴリに分類する`() {
        val definitions =
            lmuWindowsManualReadoutItemDefinitions.values +
                aceWindowsManualReadoutItemDefinitions.values +
                gt7Ps5ManualReadoutItemDefinitions.values
        assertTrue(definitions.isNotEmpty())
        definitions.forEach { definition ->
            assertNotNull(manualReadoutItemCategory(definition.key), definition.key)
            assertEquals(definition.category, manualReadoutItemCategory(definition.key), definition.key)
        }
    }

    @Test
    fun `代表項目は定義とは独立した期待カテゴリに分類する`() {
        val expected =
            mapOf(
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value to ManualReadoutItemCategory.VIRTUAL_ENERGY,
                LmuWindowsReadoutItemKey.RemainingFuel.Root.value to ManualReadoutItemCategory.FUEL,
                AceWindowsReadoutItemKey.TyreTemperature.Root.value to ManualReadoutItemCategory.TYRE,
                LmuWindowsReadoutItemKey.BrakeWear.Root.value to ManualReadoutItemCategory.BRAKE,
                Gt7Ps5ReadoutItemKey.MyBestLap.Root.value to ManualReadoutItemCategory.TIME,
            )
        expected.forEach { (key, category) -> assertEquals(category, manualReadoutItemCategory(key), key) }
    }

    @Test
    fun `未知キーと空文字と手動対象外の自動キーは分類しない`() {
        listOf("unknown", "", LmuWindowsReadoutItemKey.PitTiming.Root.value).forEach {
            assertNull(manualReadoutItemCategory(it))
        }
    }

    @Test
    fun `集計は先頭の出現順と同カテゴリの件数を保ち未知キーを除く`() {
        assertEquals(
            listOf(ManualReadoutItemCategory.TYRE to 2, ManualReadoutItemCategory.FUEL to 2),
            manualReadoutCategoryCounts(
                listOf(
                    "unknown",
                    LmuWindowsReadoutItemKey.TyreWear.Root.value,
                    LmuWindowsReadoutItemKey.RemainingFuel.Root.value,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root.value,
                    LmuWindowsReadoutItemKey.RemainingFuel.Laps.value,
                ),
            ),
        )
        assertEquals(emptyList(), manualReadoutCategoryCounts(emptyList()))
        assertEquals(emptyList(), manualReadoutCategoryCounts(listOf("unknown")))
        assertEquals(
            listOf(ManualReadoutItemCategory.FUEL to 2),
            manualReadoutCategoryCounts(List(2) { LmuWindowsReadoutItemKey.RemainingFuel.Root.value }),
        )
    }

    @Test
    fun `同じカテゴリの3項目は1カテゴリに集計する`() {
        assertEquals(
            listOf(ManualReadoutItemCategory.TYRE to 3),
            manualReadoutCategoryCounts(
                listOf(
                    LmuWindowsReadoutItemKey.TyreWear.Root.value,
                    LmuWindowsReadoutItemKey.TyreTemperature.Root.value,
                    LmuWindowsReadoutItemKey.PitTiming.TyreWear.value,
                ),
            ),
        )
    }

    @Test
    fun `カテゴリごとに対応する背景画像を返す`() {
        val expected =
            mapOf(
                ManualReadoutItemCategory.VIRTUAL_ENERGY to ReadoutBackground.VIRTUAL_ENERGY,
                ManualReadoutItemCategory.FUEL to ReadoutBackground.FUEL,
                ManualReadoutItemCategory.TYRE to ReadoutBackground.TYRE,
                ManualReadoutItemCategory.BRAKE to ReadoutBackground.BRAKE,
                ManualReadoutItemCategory.TIME to ReadoutBackground.BEST_LAP,
                ManualReadoutItemCategory.DISTANCE to ReadoutBackground.REMAINING_DISTANCE,
                ManualReadoutItemCategory.FORCE_FEEDBACK to ReadoutBackground.FFB,
                ManualReadoutItemCategory.ENGINE to ReadoutBackground.VEHICLE_FAILURE,
                ManualReadoutItemCategory.INCIDENT to ReadoutBackground.PIT_TIMING,
            )
        assertEquals(ManualReadoutItemCategory.entries.toSet(), expected.keys)
        expected.forEach { (category, background) ->
            assertEquals(background, manualReadoutCategoryBackground(category), category.name)
        }
    }
}
