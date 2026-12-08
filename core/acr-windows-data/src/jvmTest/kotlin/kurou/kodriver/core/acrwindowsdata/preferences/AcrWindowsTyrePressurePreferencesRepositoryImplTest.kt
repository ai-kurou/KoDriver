package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsTyrePressurePreferencesRepositoryImplTest {
    private val tempDir = Files.createTempDirectory("kodriver_acr_tyre_pressure_preferences_test").toFile()

    @BeforeTest
    fun setUp() {
        registerAcrWindowsReadoutItemKeys()
    }

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `設定は既定値から保存でき初期化で既定値に戻る`() =
        runTest {
            val repository = createAcrWindowsTyrePressurePreferencesRepository(tempDir.absolutePath)
            // 保存の仕組みはキーに依存しないため、登録済みのキーで確認する
            val key = AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning

            suspend fun values(): List<Any> =
                listOf(
                    repository.observeLowThresholdKpa().first(),
                    repository.observeHighThresholdKpa().first(),
                    repository.observeEnabledStates().first(),
                    repository.observeLowReadoutText().first(),
                    repository.observeHighReadoutText().first(),
                )
            val defaults =
                listOf(
                    PressureKpa(180.0),
                    PressureKpa(240.0),
                    emptyMap<ReadoutItemKey, Boolean>(),
                    "タイヤ空気圧は{kpa}キロパスカル以下",
                    "タイヤ空気圧は{kpa}キロパスカル以上",
                )
            assertEquals(defaults, values())

            repository.saveLowThresholdKpa(PressureKpa(150.0))
            repository.saveHighThresholdKpa(PressureKpa(280.0))
            repository.saveEnabledState(key, false)
            repository.saveLowReadoutText("低下")
            repository.saveHighReadoutText("")

            assertEquals(
                listOf(PressureKpa(150.0), PressureKpa(280.0), mapOf(key to false), "低下", ""),
                values(),
            )

            repository.resetToDefault()

            assertEquals(defaults, values())
        }

    @Test
    fun `登録されていないキーの有効状態は読み飛ばす`() =
        runTest {
            val dataStore = createAcrWindowsTyrePressurePreferencesDataStore(tempDir.absolutePath)
            dataStore.updateData { it.copy(enabledStates = mapOf("removed_key" to true)) }

            val repository = AcrWindowsTyrePressurePreferencesRepositoryImpl(dataStore)

            assertEquals(emptyMap(), repository.observeEnabledStates().first())
        }
}
