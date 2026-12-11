package kurou.kodriver.feature.otherloglist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

/** 読み上げ経路ごとのバッジとヘルプを検証する。 */
class TelemetryLogNarrationSourceTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `読み上げ経路ごとに対応するバッジだけを表示する（選択中の読み上げなしログを含む）`() {
        data class Case(
            val source: NarrationSource,
            val expectedDescription: String,
            val isSelected: Boolean = false,
            val outcome: NarrationOutcome = NarrationOutcome.SPOKEN,
        )

        val cases =
            listOf(
                Case(NarrationSource.AUTO, "自動読み上げ"),
                Case(NarrationSource.MANUAL, "手動読み上げ"),
                Case(NarrationSource.VOICE, "音声認識読み上げ"),
                Case(NarrationSource.AUTO, "自動読み上げ", isSelected = true, outcome = NarrationOutcome.SKIPPED),
                Case(NarrationSource.MANUAL, "手動読み上げ", isSelected = true, outcome = NarrationOutcome.SKIPPED),
                Case(NarrationSource.VOICE, "音声認識読み上げ", isSelected = true, outcome = NarrationOutcome.SKIPPED),
            )
        var current by mutableStateOf(cases.first())
        rule.setContent {
            KoDriverTheme {
                TelemetryLogListPane(
                    uiState =
                        TelemetryLogListUiState(
                            logs =
                                listOf(
                                    createTelemetryLog(
                                        id = 1,
                                        narrationOutcome = current.outcome,
                                        narrationSource = current.source,
                                    ),
                                ),
                            selectedLogId = if (current.isSelected) 1L else null,
                        ),
                )
            }
        }
        cases.forEach { case ->
            rule.runOnIdle { current = case }

            withCaseName(case.toString()) {
                rule.onNodeWithContentDescription(case.expectedDescription).assertIsDisplayed()
                listOf("自動読み上げ", "手動読み上げ", "音声認識読み上げ")
                    .filterNot { it == case.expectedDescription }
                    .forEach { rule.onNodeWithContentDescription(it).assertDoesNotExist() }
            }
        }
    }

    @Test
    fun `narrationSourceIconは3種の経路に対応するアイコンを返す`() {
        assertEquals(MaterialSymbols.HEADSET_MIC, narrationSourceIcon(NarrationSource.AUTO))
        assertEquals(MaterialSymbols.TOUCH_APP, narrationSourceIcon(NarrationSource.MANUAL))
        assertEquals(MaterialSymbols.MIC, narrationSourceIcon(NarrationSource.VOICE))
    }

    @Test
    fun `読み上げ結果ヘルプから経路ごとの説明を確認できる`() {
        rule.setContent {
            KoDriverTheme {
                TelemetryLogListPane(uiState = TelemetryLogListUiState(logs = listOf(createTelemetryLog(id = 1))))
            }
        }

        rule.onNodeWithContentDescription("読み上げ結果の見方を表示").performClick()
        rule.onNodeWithText("自動読み上げ").performScrollTo().assertIsDisplayed()
        rule
            .onNodeWithText("走行状況に応じて自動で判定され、読み上げが要求されました。")
            .performScrollTo()
            .assertIsDisplayed()
        rule.onNodeWithText("手動読み上げ").performScrollTo().assertIsDisplayed()
        rule
            .onNodeWithText("手動読み上げタブの操作やホットキーで、読み上げが要求されました。")
            .performScrollTo()
            .assertIsDisplayed()
        // ボトムシートは半開きで表示されるため、末尾の行は画面内に入らない。内容の存在だけを検証する
        rule.onNodeWithText("音声認識読み上げ").assertExists()
        rule.onNodeWithText("「コドライバー」と呼びかけて語句を言うことで、読み上げが要求されました。").assertExists()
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
