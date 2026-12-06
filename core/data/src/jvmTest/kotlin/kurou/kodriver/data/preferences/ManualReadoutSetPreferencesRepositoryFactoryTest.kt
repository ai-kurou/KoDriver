package kurou.kodriver.data.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.data.registerReadoutItemKeys
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ManualReadoutSetPreferencesRepositoryFactoryTest {
    private val tempDir =
        Files
            .createTempDirectory("kodriver_manual_readout_set_preferences_repository_factory_test")
            .toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `デフォルト値は空リスト`() =
        runTest {
            val repository = createManualReadoutSetPreferencesRepository(tempDir.absolutePath, Simulator.LmuWindows)

            assertEquals(emptyList(), repository.observeSets().first())
        }

    @Test
    fun `保存したセットを読み出せる`() =
        runTest {
            val repository = createManualReadoutSetPreferencesRepository(tempDir.absolutePath, Simulator.LmuWindows)

            repository.addSet(ManualReadoutSet("set-1", listOf("SESSION", "SIMULATOR")))
            repository.addSet(ManualReadoutSet("set-2"))

            assertEquals(
                listOf(
                    ManualReadoutSet("set-1", listOf("SESSION", "SIMULATOR"), number = 1),
                    ManualReadoutSet("set-2", number = 2),
                ),
                repository.observeSets().first(),
            )
        }

    @Test
    fun `シミュレーターごとに独立してセットを保存する`() =
        runTest {
            val lmuRepository =
                createManualReadoutSetPreferencesRepository(tempDir.absolutePath, Simulator.LmuWindows)
            val aceRepository =
                createManualReadoutSetPreferencesRepository(tempDir.absolutePath, Simulator.AceWindows)

            val gt7Repository =
                createManualReadoutSetPreferencesRepository(tempDir.absolutePath, Simulator.Gt7Ps5)

            lmuRepository.addSet(ManualReadoutSet("set-1", listOf("SESSION", "SIMULATOR")))
            assertEquals(emptyList(), aceRepository.observeSets().first())

            aceRepository.addSet(ManualReadoutSet("set-1", listOf("BEST_LAP", "SIMULATOR")))
            assertEquals(emptyList(), gt7Repository.observeSets().first())
            gt7Repository.addSet(ManualReadoutSet("set-1", listOf("CURRENT_LAP", "SIMULATOR")))
            gt7Repository.addSet(ManualReadoutSet("set-2"))
            assertEquals(
                listOf(
                    ManualReadoutSet("set-1", listOf("CURRENT_LAP", "SIMULATOR"), number = 1),
                    ManualReadoutSet("set-2", number = 2),
                ),
                gt7Repository.observeSets().first(),
            )

            lmuRepository.addSet(ManualReadoutSet("set-2"))
            assertEquals(
                listOf(
                    ManualReadoutSet("set-1", listOf("SESSION", "SIMULATOR"), number = 1),
                    ManualReadoutSet("set-2", number = 2),
                ),
                lmuRepository.observeSets().first(),
            )
            assertEquals(
                listOf(ManualReadoutSet("set-1", listOf("BEST_LAP", "SIMULATOR"), number = 1)),
                aceRepository.observeSets().first(),
            )
        }

    @Test
    fun `登録済みの移行処理で旧クラス内ギャップ項目を新キーへ置き換えて読み出す`() =
        runTest {
            registerReadoutItemKeys()
            val repository = createManualReadoutSetPreferencesRepository(tempDir.absolutePath, Simulator.LmuWindows)
            repository.addSet(
                ManualReadoutSet(
                    "set-1",
                    listOf("lmu_windows_auto_class_car_gap_behind", "lmu_windows_auto_class_car_gap_ahead"),
                ),
            )

            assertEquals(
                listOf(ManualReadoutSet("set-1", listOf("lmu_windows_auto_class_car_gap"), number = 1)),
                repository.observeSets().first(),
            )
        }

    @Test
    fun `移行処理を持たない手動読み上げ対応のシミュレーターのセットはそのまま読み出す`() =
        runTest {
            registerReadoutItemKeys()
            val repository = createManualReadoutSetPreferencesRepository(tempDir.absolutePath, Simulator.AceWindows)
            val set = ManualReadoutSet("set-1", listOf("lmu_windows_auto_class_car_gap_ahead"), number = 1)
            repository.addSet(set)

            assertEquals(listOf(set), repository.observeSets().first())
        }
}
