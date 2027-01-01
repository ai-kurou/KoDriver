package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class LmuWindowsFlagReadoutTextPreferencesRepositoryImplTest {
    private val tempDir =
        Files.createTempDirectory("kodriver_lmu_windows_flag_readout_text_preferences_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = FlagReadoutTextPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("test.pb") },
        )
    private val repository = LmuWindowsFlagReadoutTextPreferencesRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `各フラッグの初期値は既定の文言`() =
        runTest {
            assertEquals("イエローフラッグ", repository.observeSectorYellowFlagText().first())
            assertEquals("ブルーフラッグ", repository.observeBlueFlagText().first())
            assertEquals("フルコースイエロー", repository.observeFullCourseYellowFlagText().first())
            assertEquals("レッドフラッグ", repository.observeRedFlagText().first())
            assertEquals("チェッカーフラッグ", repository.observeCheckeredFlagText().first())
        }

    @Test
    fun `各フラッグで保存した値と空文字を取得できる`() =
        runTest {
            listOf(
                Triple<suspend (String) -> Unit, () -> Flow<String>, String>(
                    repository::saveSectorYellowFlagText,
                    repository::observeSectorYellowFlagText,
                    "イエロー、注意",
                ),
                Triple(repository::saveBlueFlagText, repository::observeBlueFlagText, "ブルー、道を譲れ"),
                Triple(
                    repository::saveFullCourseYellowFlagText,
                    repository::observeFullCourseYellowFlagText,
                    "フルコースイエロー",
                ),
                Triple(repository::saveRedFlagText, repository::observeRedFlagText, "レッドフラッグ、セッション中断"),
                Triple(repository::saveCheckeredFlagText, repository::observeCheckeredFlagText, "チェッカー、完走"),
            ).forEach { (save, observe, text) ->
                save(text)
                assertEquals(text, observe().first())
                save("")
                assertEquals("", observe().first())
            }
        }

    @Test
    fun `保存した設定をすべて既定値に戻せる`() =
        runTest {
            val defaultSectorYellowFlagText = repository.observeSectorYellowFlagText().first()
            val defaultBlueFlagText = repository.observeBlueFlagText().first()
            val defaultFullCourseYellowFlagText = repository.observeFullCourseYellowFlagText().first()
            val defaultRedFlagText = repository.observeRedFlagText().first()
            val defaultCheckeredFlagText = repository.observeCheckeredFlagText().first()

            repository.saveSectorYellowFlagText("変更した文言")
            repository.saveBlueFlagText("変更した文言")
            repository.saveFullCourseYellowFlagText("変更した文言")
            repository.saveRedFlagText("変更した文言")
            repository.saveCheckeredFlagText("変更した文言")

            assertNotEquals(FlagReadoutTextPreferencesSerializer.defaultValue, dataStore.data.first())
            repository.resetToDefault()

            assertEquals(FlagReadoutTextPreferencesSerializer.defaultValue, dataStore.data.first())
            assertEquals(defaultSectorYellowFlagText, repository.observeSectorYellowFlagText().first())
            assertEquals(defaultBlueFlagText, repository.observeBlueFlagText().first())
            assertEquals(defaultFullCourseYellowFlagText, repository.observeFullCourseYellowFlagText().first())
            assertEquals(defaultRedFlagText, repository.observeRedFlagText().first())
            assertEquals(defaultCheckeredFlagText, repository.observeCheckeredFlagText().first())
        }
}
