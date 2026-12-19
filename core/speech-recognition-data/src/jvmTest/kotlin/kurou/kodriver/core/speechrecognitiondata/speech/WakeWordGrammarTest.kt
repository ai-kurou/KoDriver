package kurou.kodriver.core.speechrecognitiondata.speech

import kotlin.test.Test
import kotlin.test.assertEquals

class WakeWordGrammarTest {
    @Test
    fun `指定した語と未知語をJSONの文字列配列にする`() {
        assertEquals("""["どらいばー","ドライバー","[unk]"]""", wakeWordGrammar(listOf("どらいばー", "ドライバー")))
    }

    @Test
    fun `既定では「コ」「この」付きの空白区切りの句と未知語だけを含み単独のドライバーは含まない`() {
        assertEquals(
            """["コ ドライバー","コ ドライバ","コ ドライヴァー","この ドライバー","この ドライバ","この ドライヴァー","[unk]"]""",
            wakeWordGrammar(),
        )
    }
}
