package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsFlagSpeechEventTest {
    @Test
    fun `全フラッグの既定文言を判定用のルートキーで持つ`() {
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
        expected.forEach { (key, text) ->
            val event = IracingWindowsFlagSpeechEvent(key)
            assertEquals(text, event.narratedText, key.name)
            assertEquals(IracingWindowsReadoutItemKey.Flag.Root, event.readoutItemKey, key.name)
        }
    }
}
