@file:Suppress("FunctionNaming")

package kurou.kodriver.core.speechrecognitiondata.speech

import android.content.Context
import android.content.res.AssetManager
import androidx.test.core.app.ApplicationProvider
import io.mockk.every
import io.mockk.mockk
import kurou.kodriver.domain.model.ManualReadoutSimulatorSpec
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.SimulatorReadoutSpec
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class AndroidVoskSpeechTranscriberFactoryCreateTest {
    private val appContext = ApplicationProvider.getApplicationContext<Context>()
    private val assets: AssetManager = mockk()
    private val filesDir = Files.createTempDirectory("vosk-factory").toFile()
    private val context: Context = mockk()
    private val engine = FakeVoskEngine()

    @Before
    fun setUp() {
        every { context.packageManager } returns appContext.packageManager
        every { context.packageName } returns appContext.packageName
        every { context.filesDir } returns filesDir
        every { context.assets } returns assets
    }

    @After
    fun tearDown() {
        filesDir.deleteRecursively()
    }

    @Test
    fun `未展開なら同梱モデルを展開し語彙ファイルが無ければ文法を絞らないコマンド認識器を作る`() {
        every { assets.list(VOSK_MODEL_ASSET_DIRECTORY) } returns arrayOf("am", "words.txt")
        every { assets.list("$VOSK_MODEL_ASSET_DIRECTORY/am") } returns emptyArray()
        every { assets.list("$VOSK_MODEL_ASSET_DIRECTORY/words.txt") } returns emptyArray()
        every { assets.open("$VOSK_MODEL_ASSET_DIRECTORY/am") } answers { ByteArrayInputStream(byteArrayOf(1, 2)) }
        every { assets.open("$VOSK_MODEL_ASSET_DIRECTORY/words.txt") } answers { ByteArrayInputStream(byteArrayOf(3)) }

        val transcriber = AndroidVoskSpeechTranscriberFactory(context, engine).create()

        assertIs<ModeSwitchingTranscriber>(transcriber)
        val installed = File(filesDir, VOSK_MODEL_ASSET_DIRECTORY)
        assertEquals(listOf(1, 2), File(installed, "am").readBytes().map { it.toInt() })
        assertEquals(installed.absolutePath, engine.openedPath)
        assertEquals(listOf<String?>(null, wakeWordGrammar()), engine.grammars)
    }

    @Test
    fun `展開済みで語彙ファイルがあればコマンド認識器は語彙から作った文法で絞る`() {
        ReadoutItemKeyRegistry.register(
            SimulatorReadoutSpec(
                Simulator.LmuWindows,
                emptyList(),
                emptyList(),
                ManualReadoutSimulatorSpec(emptyMap(), itemPhrases = mapOf("fuel" to listOf("燃料 残量"))),
            ),
        )
        val installed = File(filesDir, VOSK_MODEL_ASSET_DIRECTORY)
        File(installed, "graph").mkdirs()
        File(installed, VOSK_WORDS_FILE_PATH).writeText("燃料 1\n残量 2\n")
        markInstalled(installed)

        AndroidVoskSpeechTranscriberFactory(context, engine).create()

        assertEquals(listOf<String?>("""["燃料 残量","[unk]"]""", wakeWordGrammar()), engine.grammars)
    }

    @Test
    fun `認識器の作成に失敗したら作成済みの認識器とモデルを閉じて例外を投げ直す`() {
        val installed = File(filesDir, VOSK_MODEL_ASSET_DIRECTORY)
        installed.mkdirs()
        markInstalled(installed)

        // 1つ目で失敗（閉じる認識器はまだ無い）と、2つ目で失敗（1つ目を閉じる）の両方
        listOf(1, 2).forEach { failingCall ->
            val failing = FakeVoskEngine(failOnCall = failingCall)

            assertFailsWith<IllegalStateException> { AndroidVoskSpeechTranscriberFactory(context, failing).create() }

            assertTrue(failing.model.closed)
            assertEquals(failingCall - 1, failing.recognizers.count { it.closed })
        }
    }

    @Test
    fun `認識器の設定に失敗したら作成済みの認識器とモデルを閉じて例外を投げ直す`() {
        val installed = File(filesDir, VOSK_MODEL_ASSET_DIRECTORY)
        installed.mkdirs()
        markInstalled(installed)
        // 2つ目の認識器（ウェイクワード用）の設定で失敗すると、1つ目（コマンド用）も作成済みの状態で閉じられる
        val failing = FakeVoskEngine(failAlternativesOnCall = 2)

        assertFailsWith<IllegalStateException> { AndroidVoskSpeechTranscriberFactory(context, failing).create() }

        assertTrue(failing.model.closed)
        assertEquals(2, failing.recognizers.count { it.closed })
    }

    private fun markInstalled(installed: File) {
        val packageInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
        File(installed, MODEL_READY_MARKER).writeText(packageInfo.lastUpdateTime.toString())
    }

    private class FakeVoskEngine(
        private val failOnCall: Int = 0,
        private val failAlternativesOnCall: Int = 0,
    ) : VoskEngine {
        val model = FakeModel()
        val recognizers = mutableListOf<FakeRecognizer>()
        val grammars = mutableListOf<String?>()
        var openedPath: String? = null

        override fun openModel(path: String): VoskModelPort {
            openedPath = path
            return model
        }

        override fun createRecognizer(
            model: VoskModelPort,
            grammar: String?,
        ): VoskRecognizerPort {
            grammars += grammar
            check(grammars.size != failOnCall) { "fail" }
            return FakeRecognizer(failAlternatives = grammars.size == failAlternativesOnCall).also { recognizers += it }
        }
    }

    private class FakeModel : VoskModelPort {
        var closed = false

        override fun close() {
            closed = true
        }
    }

    private class FakeRecognizer(
        private val failAlternatives: Boolean = false,
    ) : VoskRecognizerPort {
        var closed = false

        override fun setMaxAlternatives(count: Int) {
            check(!failAlternatives) { "fail" }
        }

        override fun acceptWaveForm(
            pcm: ByteArray,
            size: Int,
        ): Boolean = false

        override fun result(): String = ""

        override fun partialResult(): String = ""

        override fun reset() = Unit

        override fun close() {
            closed = true
        }
    }
}
