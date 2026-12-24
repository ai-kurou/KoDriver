package kurou.kodriver.core.speechrecognitiondata.speech

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.ManualReadoutSimulatorSpec
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.SimulatorReadoutSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CommandGrammarTest {
    private val vocabulary = setOf("タイヤ", "残り", "周回", "残", "燃料", "ガソリン")

    private fun register(
        simulator: Simulator,
        phrases: Map<String, List<String>>,
    ) = ReadoutItemKeyRegistry.register(
        SimulatorReadoutSpec(
            simulator,
            emptyList(),
            emptyList(),
            ManualReadoutSimulatorSpec(emptyMap(), itemPhrases = phrases),
        ),
    )

    @Test
    fun `語彙の語の最少個数に分けて空白で区切る`() {
        assertEquals("タイヤ 残り 周回", segmentIntoVocabulary("タイヤ残り周回", vocabulary))
        assertEquals("残り", segmentIntoVocabulary("残り", vocabulary))
    }

    @Test
    fun `語彙の語に分けられなければnullを返す`() {
        assertNull(segmentIntoVocabulary("タイヤ温度", vocabulary))
    }

    @Test
    fun `語彙で表せる語句は分けて未知語とともに文法にし表せない語句は外して返す`() {
        val grammar =
            commandGrammar(
                phrases = listOf("タイヤ 残り", "ガソリン", "ブレーキ温度", "ガソリン", " "),
                wordsFileLines = sequenceOf("タイヤ 10", "残り 11", "ガソリン 12", "無関係 13", "燃料 14"),
            )

        assertEquals("""["タイヤ 残り","ガソリン","[unk]"]""", grammar.json)
        assertEquals(listOf("ブレーキ温度"), grammar.skippedPhrases)
    }

    @Test
    fun `表せる語句が1つも無ければ文法はnullになる`() {
        val grammar = commandGrammar(listOf("ブレーキ温度"), sequenceOf("タイヤ 10"))

        assertNull(grammar.json)
        assertEquals(listOf("ブレーキ温度"), grammar.skippedPhrases)
    }

    @Test
    fun `語句が無ければ文法はnullで外した語句も無い`() {
        val grammar = commandGrammar(emptyList(), sequenceOf("タイヤ 10"))

        assertNull(grammar.json)
        assertEquals(emptyList(), grammar.skippedPhrases)
    }

    @Test
    fun `登録済みの全シミュレーターの語句を重複なしで返す`() {
        Simulator.entries.forEach { register(it, emptyMap()) }
        register(Simulator.LmuWindows, mapOf("a" to listOf("燃料", "ガソリン"), "b" to listOf("燃料")))
        register(Simulator.Gt7Ps5, mapOf("c" to listOf("タイヤ")))

        assertEquals(listOf("燃料", "ガソリン", "タイヤ"), registeredCommandPhrases())
    }

    @Test
    fun `登録済みの語句から文法のJSONを作り一部だけ表せない項目では記録しない`() {
        Simulator.entries.forEach { register(it, emptyMap()) }
        register(Simulator.LmuWindows, mapOf("a" to listOf("燃料", "ブレーキ温度"), "b" to listOf(" ")))
        val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
        val captured = slot<Throwable>()
        mockkStatic(errorCapture)
        every { captureError(capture(captured)) } returns Unit
        try {
            assertEquals("""["燃料","[unk]"]""", commandGrammarJson(sequenceOf("燃料 1")))

            verify(exactly = 0) { captureError(any()) }
            confirmVerified(errorCapture)
        } finally {
            unmockkStatic(errorCapture)
        }
    }

    @Test
    fun `語句がすべて表せない項目が1つでもあれば項目と語句を含めて1回記録する`() {
        Simulator.entries.forEach { register(it, emptyMap()) }
        register(Simulator.LmuWindows, mapOf("a" to listOf("燃料"), "b" to listOf("ブレーキ温度", " ")))
        register(Simulator.Gt7Ps5, mapOf("c" to listOf("ペダル圧")))
        val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
        val captured = slot<Throwable>()
        mockkStatic(errorCapture)
        every { captureError(capture(captured)) } returns Unit
        try {
            commandGrammarJson(sequenceOf("燃料 1"))

            verify(exactly = 1) { captureError(captured.captured) }
            confirmVerified(errorCapture)
            assertEquals(
                "音声で呼べない手動読み上げ項目があります（語句がすべてモデルの語彙で表せず文法から外れました）: " +
                    "${Simulator.LmuWindows.id} b（語句: ブレーキ温度）、${Simulator.Gt7Ps5.id} c（語句: ペダル圧）",
                captured.captured.message,
            )
        } finally {
            unmockkStatic(errorCapture)
        }
    }

    @Test
    fun `登録済みの語句が表せなければ文法のJSONはnullになる`() {
        Simulator.entries.forEach { register(it, emptyMap()) }

        assertNull(commandGrammarJson(sequenceOf("燃料 1")))
    }
}
