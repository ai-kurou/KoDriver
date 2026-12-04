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
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagReadoutTextKey
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AceWindowsFlagReadoutTextPreferencesRepositoryImplTest {
    private val tempDir =
        Files.createTempDirectory("kodriver_ace_windows_flag_readout_text_preferences_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())
    private val dataStore =
        DataStoreFactory.create(
            serializer = AceWindowsFlagReadoutTextPreferencesSerializer,
            scope = dataStoreScope,
            produceFile = { tempDir.resolve("test.pb") },
        )
    private val repository = AceWindowsFlagReadoutTextPreferencesRepositoryImpl(dataStore)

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
                    AceWindowsFlagReadoutTextKey.CHECKERED to "チェッカーフラッグ",
                    AceWindowsFlagReadoutTextKey.WHITE to "ホワイトフラッグ",
                    AceWindowsFlagReadoutTextKey.GREEN to "グリーンフラッグ",
                    AceWindowsFlagReadoutTextKey.RED to "レッドフラッグ",
                    AceWindowsFlagReadoutTextKey.BLUE to "ブルーフラッグ",
                    AceWindowsFlagReadoutTextKey.YELLOW to "イエローフラッグ",
                    AceWindowsFlagReadoutTextKey.BLACK to "ブラックフラッグ",
                    AceWindowsFlagReadoutTextKey.BLACK_WHITE to "ブラック・ホワイトフラッグ",
                    AceWindowsFlagReadoutTextKey.ORANGE_CIRCLE to "オレンジボールフラッグ、車両に不具合があります",
                    AceWindowsFlagReadoutTextKey.RED_YELLOW_STRIPES to "レッド・イエローストライプフラッグ、路面が滑りやすいです",
                )

            assertEquals(AceWindowsFlagReadoutTextKey.entries.toSet(), expected.keys)
            expected.forEach { (key, text) ->
                assertEquals(text, repository.observeText(key).first())
            }
        }

    @Test
    fun `各フラッグの文言保存は他の保存済み文言を変更しない`() =
        runTest {
            AceWindowsFlagReadoutTextKey.entries.forEach { key ->
                repository.saveText(key, "保存文言$key")
            }

            AceWindowsFlagReadoutTextKey.entries.forEach { key ->
                assertEquals("保存文言$key", repository.observeText(key).first())
            }
        }

    @Test
    fun `既存データの文言と空文字を保持し追加2種は既定値で監視できる`() =
        runTest {
            tempDir.resolve("test.pb").writeBytes(byteArrayOf(0x0a, 1, 65, 0x42, 0))

            assertEquals("A", repository.observeText(AceWindowsFlagReadoutTextKey.CHECKERED).first())
            assertEquals("", repository.observeText(AceWindowsFlagReadoutTextKey.BLACK_WHITE).first())
            assertEquals(
                "オレンジボールフラッグ、車両に不具合があります",
                repository.observeText(AceWindowsFlagReadoutTextKey.ORANGE_CIRCLE).first(),
            )
            assertEquals(
                "レッド・イエローストライプフラッグ、路面が滑りやすいです",
                repository.observeText(AceWindowsFlagReadoutTextKey.RED_YELLOW_STRIPES).first(),
            )
        }

    @Test
    fun `全種類で空文字を保存できる`() =
        runTest {
            AceWindowsFlagReadoutTextKey.entries.forEach { key ->
                repository.saveText(key, "保存文言$key")
            }
            AceWindowsFlagReadoutTextKey.entries.forEach { key ->
                repository.saveText(key, "")
                assertEquals("", repository.observeText(key).first())
            }
        }

    @Test
    fun `既存形式の全フィールドを対応するキーで取得できる`() =
        runTest {
            val original =
                AceWindowsFlagReadoutTextPreferences(
                    checkeredFlagText = "チェッカー保存値",
                    whiteFlagText = "ホワイト保存値",
                    greenFlagText = "グリーン保存値",
                    redFlagText = "レッド保存値",
                    blueFlagText = "ブルー保存値",
                    yellowFlagText = "イエロー保存値",
                    blackFlagText = "ブラック保存値",
                    blackWhiteFlagText = "ブラックホワイト保存値",
                    orangeCircleFlagText = "オレンジ保存値",
                    redYellowStripesFlagText = "ストライプ保存値",
                )
            tempDir.resolve("test.pb").outputStream().use {
                AceWindowsFlagReadoutTextPreferencesSerializer.writeTo(original, it)
            }
            val expected =
                listOf(
                    "チェッカー保存値",
                    "ホワイト保存値",
                    "グリーン保存値",
                    "レッド保存値",
                    "ブルー保存値",
                    "イエロー保存値",
                    "ブラック保存値",
                    "ブラックホワイト保存値",
                    "オレンジ保存値",
                    "ストライプ保存値",
                )
            assertEquals(expected, AceWindowsFlagReadoutTextKey.entries.map { repository.observeText(it).first() })
        }

    @Test
    fun `保存した設定をすべて既定値に戻せる`() =
        runTest {
            val defaultValue0 = AceWindowsFlagReadoutTextKey.entries.map { repository.observeText(it).first() }

            AceWindowsFlagReadoutTextKey.entries.forEach { flagKey ->
                repository.saveText(flagKey, "変更した文言")
            }

            assertNotEquals(AceWindowsFlagReadoutTextPreferencesSerializer.defaultValue, dataStore.data.first())
            repository.resetToDefault()

            assertEquals(AceWindowsFlagReadoutTextPreferencesSerializer.defaultValue, dataStore.data.first())
            assertEquals(defaultValue0, AceWindowsFlagReadoutTextKey.entries.map { repository.observeText(it).first() })
        }
}
