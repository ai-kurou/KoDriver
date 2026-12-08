package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class KoDriverVerticalScrollbarTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `一覧と重ねてもスクロールバーが一覧の表示を妨げない`() {
        rule.setContent {
            KoDriverTheme {
                val listState = rememberLazyListState()
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                        items(List(100) { "項目$it" }) { Text(it) }
                    }
                    KoDriverVerticalScrollbar(
                        listState = listState,
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    )
                }
            }
        }

        rule.onNodeWithText("項目0").assertIsDisplayed()
    }

    @Test
    fun `縦スクロールする列にスクロールバーを重ねても内容が表示される`() {
        rule.setContent {
            KoDriverTheme {
                KoDriverScrollableColumn(
                    contentPadding = PaddingValues(KoDriverSpacing.large),
                    verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
                ) {
                    repeat(100) { Text("項目$it") }
                }
            }
        }

        rule.onNodeWithText("項目0").assertIsDisplayed()
    }
}
