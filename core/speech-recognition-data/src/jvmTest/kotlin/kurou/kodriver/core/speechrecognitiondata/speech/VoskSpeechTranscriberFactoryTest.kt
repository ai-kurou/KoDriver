package kurou.kodriver.core.speechrecognitiondata.speech

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import io.mockk.verifyOrder
import org.vosk.Recognizer
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class VoskSpeechTranscriberFactoryTest {
    private val directory = Files.createTempDirectory("vosk-factory-test").toFile()
    private val model: VoskModelPort = mockk(relaxed = true)
    private val commandRecognizer: VoskRecognizerPort = mockk(relaxed = true)
    private val wakeWordRecognizer: VoskRecognizerPort = mockk(relaxed = true)
    private val failure = IllegalStateException("native failure")
    private var prepareCount = 0
    private val openedPaths = mutableListOf<String>()
    private val recognizer: Recognizer = mockk()

    @AfterTest
    fun tearDown() {
        directory.delete()
    }

    private fun factory(open: (String) -> VoskModelPort = { model }) =
        VoskSpeechTranscriberFactory(
            modelDirectory = directory,
            prepareNative = { prepareCount++ },
            openModel = {
                openedPaths += it
                open(it)
            },
        )

    private fun stubRecognizers() {
        every { model.createRecognizer(grammar = null) } returns commandRecognizer
        every { model.createRecognizer(grammar = wakeWordGrammar()) } returns wakeWordRecognizer
    }

    @Test
    fun `createはネイティブを準備しモデルパスで開き二つの認識器を作る`() {
        stubRecognizers()

        val transcriber = factory().create()

        assertIs<ModeSwitchingTranscriber>(transcriber)
        assertEquals(1, prepareCount)
        assertEquals(listOf(directory.absolutePath), openedPaths)
        verify(exactly = 1) { model.createRecognizer(grammar = null) }
        verify(exactly = 1) { model.createRecognizer(grammar = wakeWordGrammar()) }
        confirmVerified(model)
    }

    @Test
    fun `返されたトランスクライバーをcloseするとモデルも閉じられる`() {
        stubRecognizers()
        val transcriber = factory().create()

        transcriber.close()

        verify(exactly = 1) { model.close() }
        verify(exactly = 1) { model.createRecognizer(grammar = null) }
        verify(exactly = 1) { model.createRecognizer(grammar = wakeWordGrammar()) }
        confirmVerified(model)
    }

    @Test
    fun `モデルを開けなければ例外を再スローし認識器は作らない`() {
        val thrown = assertFailsWith<IllegalStateException> { factory { throw failure }.create() }

        assertEquals(failure, thrown)
        assertEquals(1, prepareCount)
        confirmVerified(model)
    }

    @Test
    fun `コマンド用の認識器の生成に失敗したらモデルを閉じて例外を再スローする`() {
        every { model.createRecognizer(grammar = null) } throws failure

        val thrown = assertFailsWith<IllegalStateException> { factory().create() }

        assertEquals(failure, thrown)
        verify(exactly = 1) { model.createRecognizer(grammar = null) }
        verify(exactly = 1) { model.close() }
        confirmVerified(model, commandRecognizer, wakeWordRecognizer)
    }

    @Test
    fun `ウェイクワード用の認識器の生成に失敗したらコマンド用の認識器とモデルを閉じて例外を再スローする`() {
        every { model.createRecognizer(grammar = null) } returns commandRecognizer
        every { model.createRecognizer(grammar = wakeWordGrammar()) } throws failure

        val thrown = assertFailsWith<IllegalStateException> { factory().create() }

        assertEquals(failure, thrown)
        verify(exactly = 1) { model.createRecognizer(grammar = null) }
        verify(exactly = 1) { model.createRecognizer(grammar = wakeWordGrammar()) }
        verify(exactly = 1) { commandRecognizer.close() }
        verify(exactly = 1) { model.close() }
        confirmVerified(model, commandRecognizer, wakeWordRecognizer)
    }

    @Test
    fun `両方の認識器を作った後の失敗では作成済みの認識器とモデルを順に閉じる`() {
        every { model.createRecognizer(grammar = null) } returns commandRecognizer
        every { model.createRecognizer(grammar = wakeWordGrammar()) } returns wakeWordRecognizer
        every { commandRecognizer.setMaxAlternatives(MAX_ALTERNATIVES) } throws failure

        assertFailsWith<IllegalStateException> { factory().create() }

        verifyOrder {
            wakeWordRecognizer.close()
            commandRecognizer.close()
            model.close()
        }
    }

    @Test
    fun `VoskRecognizerAdapterは各操作をRecognizerへ委譲する`() {
        val adapter = VoskRecognizerAdapter(recognizer)
        val pcm = byteArrayOf(1, 2, 3, 4)
        every { recognizer.setMaxAlternatives(3) } just runs
        every { recognizer.acceptWaveForm(pcm, 4) } returns true
        every { recognizer.result } returns """{"text":"結果"}"""
        every { recognizer.partialResult } returns """{"partial":"途中"}"""
        every { recognizer.reset() } just runs
        every { recognizer.close() } just runs

        adapter.setMaxAlternatives(3)
        assertTrue(adapter.acceptWaveForm(pcm, 4))
        assertEquals("""{"text":"結果"}""", adapter.result())
        assertEquals("""{"partial":"途中"}""", adapter.partialResult())
        adapter.reset()
        adapter.close()

        verify(exactly = 1) { recognizer.setMaxAlternatives(3) }
        verify(exactly = 1) { recognizer.acceptWaveForm(pcm, 4) }
        verify(exactly = 1) { recognizer.result }
        verify(exactly = 1) { recognizer.partialResult }
        verify(exactly = 1) { recognizer.reset() }
        verify(exactly = 1) { recognizer.close() }
        confirmVerified(recognizer)
    }
}
