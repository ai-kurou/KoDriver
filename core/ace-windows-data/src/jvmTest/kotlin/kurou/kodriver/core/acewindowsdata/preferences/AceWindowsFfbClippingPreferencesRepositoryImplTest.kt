package kurou.kodriver.core.acewindowsdata.preferences

import androidx.datastore.core.DataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AceWindowsFfbClippingPreferencesRepositoryImplTest {
    private val tempDir = Files.createTempDirectory("kodriver_ace_ffb_clipping_preferences_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = AceWindowsFfbClippingPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("ffb_clipping.pb") },
        )
    private val repository = AceWindowsFfbClippingPreferencesRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `文言の初期値はドメインの既定文言`() =
        runTest {
            assertEquals(ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT, AceWindowsFfbClippingPreferences().readoutText)
            assertEquals(ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT, repository.observeReadoutText().first())
        }

    @Test
    fun `保存した文言を取得でき既定値に戻せる`() =
        runTest {
            repository.saveReadoutText("ステアリング限界")
            assertEquals("ステアリング限界", repository.observeReadoutText().first())

            repository.resetToDefault()

            assertEquals(AceWindowsFfbClippingPreferencesSerializer.defaultValue, dataStore.data.first())
        }

    @Test
    fun `UseCase経由の保存は空白と最大文字数を正規化する`() =
        runTest {
            val save = SaveAceWindowsFfbClippingReadoutTextUseCase(repository)
            save("  ステアリング限界  ")
            assertEquals("ステアリング限界", repository.observeReadoutText().first())
            save(" \t\n ")
            assertEquals("", repository.observeReadoutText().first())
            save("  " + "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1) + "  ")
            assertEquals("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH), repository.observeReadoutText().first())
        }

    @Test
    fun `空文言もシリアライザで往復できる`() =
        runTest {
            val original = AceWindowsFfbClippingPreferences(readoutText = "")
            val output = ByteArrayOutputStream()
            AceWindowsFfbClippingPreferencesSerializer.writeTo(original, output)
            assertEquals(
                original,
                AceWindowsFfbClippingPreferencesSerializer.readFrom(ByteArrayInputStream(output.toByteArray())),
            )
        }

    @Test
    fun `ファクトリで作ったRepositoryは保存した文言を読み出せる`() =
        runTest {
            val factoryRepository =
                createAceWindowsFfbClippingPreferencesRepository(
                    tempDir.resolve("factory").apply { mkdirs() }.absolutePath,
                )
            assertEquals(ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT, factoryRepository.observeReadoutText().first())

            factoryRepository.saveReadoutText("ステアリング限界")

            assertEquals("ステアリング限界", factoryRepository.observeReadoutText().first())
        }
}
