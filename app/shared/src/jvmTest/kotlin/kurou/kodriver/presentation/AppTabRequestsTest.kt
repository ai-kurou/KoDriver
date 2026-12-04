package kurou.kodriver.presentation

import androidx.compose.runtime.saveable.SaverScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class AppTabRequestsTest {
    @Test
    fun `各要求メソッドは対応するカウンターだけを1増やす`() {
        val requests = AppTabRequests()

        requests.requestManualReadoutTabReselect()
        requests.requestAutoReadoutScrollToTop()
        requests.requestAutoReadoutScrollToTop()
        requests.requestOtherListScrollToTop()
        requests.requestOtherListScrollToTop()
        requests.requestOtherListScrollToTop()
        requests.requestSpeechRecognitionScrollToTop()
        requests.requestSpeechRecognitionScrollToTop()
        requests.requestSpeechRecognitionScrollToTop()
        requests.requestSpeechRecognitionScrollToTop()

        assertEquals(1, requests.manualReadoutTabReselect)
        assertEquals(2, requests.autoReadoutListScrollToTop)
        assertEquals(3, requests.otherListScrollToTop)
        assertEquals(4, requests.speechRecognitionScrollToTop)
    }

    @Test
    fun `Saverは保存したカウンターを復元できる`() {
        val original = AppTabRequests(1, 2, 3, 4)

        val saved = with(AppTabRequests.Saver) { SaverScope { true }.save(original) }
        val restored = AppTabRequests.Saver.restore(assertNotNull(saved))

        assertEquals(1, restored?.manualReadoutTabReselect)
        assertEquals(2, restored?.autoReadoutListScrollToTop)
        assertEquals(3, restored?.otherListScrollToTop)
        assertEquals(4, restored?.speechRecognitionScrollToTop)
    }
}
