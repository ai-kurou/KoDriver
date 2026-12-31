package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.pressureKpaFromPsi
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsTyrePressurePreferencesRepositoryImplTest {
    private val tempDir = Files.createTempDirectory("kodriver_acr_tyre_pressure_preferences_test").toFile()

    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = AcrWindowsTyrePressurePreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("tyre_pressure.pb") },
        )

    @BeforeTest
    fun setUp() {
        registerAcrWindowsReadoutItemKeys()
    }

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `設定は既定値から保存でき初期化で既定値に戻る`() =
        runTest {
            val repository = AcrWindowsTyrePressurePreferencesRepositoryImpl(dataStore)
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
                    pressureKpaFromPsi(26.0),
                    pressureKpaFromPsi(35.0),
                    emptyMap<ReadoutItemKey, Boolean>(),
                    "タイヤ空気圧低下 {wheel} {psi}PSI",
                    "タイヤ空気圧上昇 {wheel} {psi}PSI",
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
    fun `Factoryで作成したRepositoryは既定の閾値を返す`() =
        runTest {
            val repository =
                createAcrWindowsTyrePressurePreferencesRepository(
                    directory = tempDir.resolve("factory").absolutePath,
                    scope = dataStoreScope,
                )

            assertEquals(pressureKpaFromPsi(26.0), repository.observeLowThresholdKpa().first())
        }

    @Test
    fun `登録されていないキーの有効状態は読み飛ばす`() =
        runTest {
            dataStore.updateData { it.copy(enabledStates = mapOf("removed_key" to true)) }

            val repository = AcrWindowsTyrePressurePreferencesRepositoryImpl(dataStore)

            assertEquals(emptyMap(), repository.observeEnabledStates().first())
        }
}
