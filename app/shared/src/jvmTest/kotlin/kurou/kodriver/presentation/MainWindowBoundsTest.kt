package kurou.kodriver.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kurou.kodriver.feature.main.FakeMainWindowBounds
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MainWindowBoundsTest {
    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `保存値をMainWindowSavedBoundsの各フィールドへ詰め替え、saverは同じ順で保存する`() {
        val fake = FakeMainWindowBounds(x = 10, y = 20, width = 300, height = 100)
        startKoin { modules(fake.module) }

        runComposeUiTest {
            var bounds: MainWindowSavedBounds? = null
            var saver: ((Int, Int, Int, Int) -> Unit)? = null
            setContent {
                bounds = rememberMainWindowBounds()
                saver = rememberMainWindowBoundsSaver()
            }
            waitForIdle()

            assertEquals(MainWindowSavedBounds(x = 10, y = 20, width = 300, height = 100), bounds)

            runOnIdle { saver!!.invoke(1, 2, 400, 150) }
            waitForIdle()

            assertEquals(listOf(1, 2, 400, 150), fake.saved)
        }
    }
}
