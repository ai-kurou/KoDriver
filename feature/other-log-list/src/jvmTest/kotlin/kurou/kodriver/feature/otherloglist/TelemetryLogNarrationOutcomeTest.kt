package kurou.kodriver.feature.otherloglist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

/** 読み上げ結果（[NarrationOutcome]）ごとの一覧行の表示を検証する。 */
class TelemetryLogNarrationOutcomeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `読み上げ結果ごとに対応するアイコンだけを表示する`() {
        val cases =
            listOf(
                NarrationOutcome.QUEUED to "キュー経由で再生",
                NarrationOutcome.SPOKEN to "通常再生",
                NarrationOutcome.INTERRUPTED to "割り込み再生",
                NarrationOutcome.SKIPPED to "読み上げなし",
            )
        var outcome by mutableStateOf(NarrationOutcome.QUEUED)
        rule.setContent {
            TelemetryLogListPane(
                uiState =
                    TelemetryLogListUiState(
                        logs = listOf(createTelemetryLog(id = 1, narrationOutcome = outcome)),
                    ),
            )
        }
        cases.forEach { (narrationOutcome, expectedDescription) ->
            rule.runOnIdle { outcome = narrationOutcome }

            withCaseName(expectedDescription) {
                rule.onNodeWithContentDescription(expectedDescription).assertExists()
                cases
                    .map { it.second }
                    .filterNot { it == expectedDescription }
                    .forEach { rule.onNodeWithContentDescription(it).assertDoesNotExist() }
            }
        }
    }

    @Test
    fun `narrationOutcomeIconは4種の結果に対応するアイコンを返す`() {
        assertEquals(MaterialSymbols.PLAYLIST_ADD, narrationOutcomeIcon(NarrationOutcome.QUEUED))
        assertEquals(MaterialSymbols.VOLUME_UP, narrationOutcomeIcon(NarrationOutcome.SPOKEN))
        assertEquals(MaterialSymbols.PLAYLIST_REMOVE, narrationOutcomeIcon(NarrationOutcome.INTERRUPTED))
        assertEquals(MaterialSymbols.VOLUME_OFF, narrationOutcomeIcon(NarrationOutcome.SKIPPED))
    }

    @Test
    fun `applySkippedAlphaはSKIPPEDのときに前景色を減光する`() {
        assertEquals(
            Color.Red.copy(alpha = SKIPPED_CONTENT_ALPHA),
            Color.Red.applySkippedAlpha(NarrationOutcome.SKIPPED),
        )
    }

    @Test
    fun `applySkippedAlphaはSKIPPED以外のときに前景色を変えない`() {
        listOf(NarrationOutcome.QUEUED, NarrationOutcome.INTERRUPTED, NarrationOutcome.SPOKEN).forEach {
            assertEquals(Color.Red, Color.Red.applySkippedAlpha(it))
        }
    }
}

/** Compose の assert はメッセージを渡せないため、失敗時にどのケースか分かるようケース名を付けて投げ直す */
private inline fun withCaseName(
    name: String,
    block: () -> Unit,
) {
    try {
        block()
    } catch (e: AssertionError) {
        throw AssertionError("ケース $name: ${e.message}", e)
    }
}
