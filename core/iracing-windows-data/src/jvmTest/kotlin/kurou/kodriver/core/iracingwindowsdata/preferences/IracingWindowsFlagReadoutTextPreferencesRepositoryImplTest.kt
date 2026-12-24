package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsFlagReadoutTextPreferencesRepositoryImplTest {
    private val tempDir = Files.createTempDirectory("kodriver_iracing_flag_text_prefs_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = IracingWindowsFlagReadoutTextPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("test.pb") },
        )
    private val repository = IracingWindowsFlagReadoutTextPreferencesRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `各フラッグの初期値は既定の文言`() =
        runTest {
            val expected =
                mapOf(
                    IracingWindowsFlagReadoutTextKey.CHECKERED to "チェッカーフラッグ",
                    IracingWindowsFlagReadoutTextKey.WHITE to "ホワイトフラッグ",
                    IracingWindowsFlagReadoutTextKey.GREEN to "グリーンフラッグ",
                    IracingWindowsFlagReadoutTextKey.YELLOW to "イエローフラッグ",
                    IracingWindowsFlagReadoutTextKey.RED to "レッドフラッグ",
                    IracingWindowsFlagReadoutTextKey.BLUE to "ブルーフラッグ",
                    IracingWindowsFlagReadoutTextKey.DEBRIS to "デブリフラッグ、路面に落下物があります",
                    IracingWindowsFlagReadoutTextKey.CAUTION to "コーション",
                    IracingWindowsFlagReadoutTextKey.BLACK to "ブラックフラッグ",
                    IracingWindowsFlagReadoutTextKey.DISQUALIFY to "失格フラッグ",
                    IracingWindowsFlagReadoutTextKey.REPAIR to "リペアフラッグ、ピットで修理してください",
                )

            assertEquals(IracingWindowsFlagReadoutTextKey.entries.toSet(), expected.keys)
            expected.forEach { (key, text) -> assertEquals(text, repository.observeText(key).first()) }
        }

    @Test
    fun `各フラッグの文言保存は他の文言を変更せず既定値へ戻せる`() =
        runTest {
            IracingWindowsFlagReadoutTextKey.entries.forEach { key -> repository.saveText(key, "保存文言$key") }
            IracingWindowsFlagReadoutTextKey.entries.forEach { key ->
                assertEquals("保存文言$key", repository.observeText(key).first())
            }
            repository.saveText(IracingWindowsFlagReadoutTextKey.BLUE, "")
            assertEquals("", repository.observeText(IracingWindowsFlagReadoutTextKey.BLUE).first())
            assertEquals("保存文言WHITE", repository.observeText(IracingWindowsFlagReadoutTextKey.WHITE).first())

            repository.resetToDefault()

            assertEquals(IracingWindowsFlagReadoutTextPreferencesSerializer.defaultValue, dataStore.data.first())
            assertNotEquals("", repository.observeText(IracingWindowsFlagReadoutTextKey.BLUE).first())
        }

    @Test
    fun `全フラッグのカスタム文言と空文字はシリアライズの往復後も保持する`() {
        listOf(
            IracingWindowsFlagReadoutTextPreferences(
                checkeredFlagText = "チェッカー",
                whiteFlagText = "ホワイト",
                greenFlagText = "グリーン",
                yellowFlagText = "イエロー",
                redFlagText = "レッド",
                blueFlagText = "ブルー",
                debrisFlagText = "デブリ",
                cautionFlagText = "コーション",
                blackFlagText = "ブラック",
                disqualifyFlagText = "失格",
                repairFlagText = "リペア",
            ),
            IracingWindowsFlagReadoutTextPreferences(
                checkeredFlagText = "",
                whiteFlagText = "",
                greenFlagText = "",
                yellowFlagText = "",
                redFlagText = "",
                blueFlagText = "",
                debrisFlagText = "",
                cautionFlagText = "",
                blackFlagText = "",
                disqualifyFlagText = "",
                repairFlagText = "",
            ),
        ).forEach { original ->
            val output = ByteArrayOutputStream()
            runBlocking { IracingWindowsFlagReadoutTextPreferencesSerializer.writeTo(original, output) }
            val restored =
                runBlocking {
                    IracingWindowsFlagReadoutTextPreferencesSerializer.readFrom(
                        ByteArrayInputStream(output.toByteArray()),
                    )
                }
            assertEquals(original, restored)
        }
    }
}
