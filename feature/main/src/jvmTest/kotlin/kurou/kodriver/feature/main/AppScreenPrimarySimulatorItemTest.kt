package kurou.kodriver.feature.main

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class AppScreenPrimarySimulatorItemTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `simulatorIdが指定されている場合アイコンが例外なく描画される`() {
        rule.setContent {
            AppScreenPrimarySimulatorIcon(simulatorId = "lmu_windows")
        }
    }

    @Test
    fun `アイコンには シミュレーターを選択 のcontentDescriptionが設定される`() {
        rule.setContent {
            AppScreenPrimarySimulatorIcon(simulatorId = "lmu_windows")
        }

        rule.onNode(hasContentDescription("シミュレーターを選択")).assertExists()
    }

    @Test
    fun `simulatorIdごとのラベルはLMU_GT7_ACEの表示名になる`() {
        val expectedBySimulatorId =
            mapOf(
                "lmu_windows" to "LMU (Win)",
                "gt7_ps5" to "GT7",
                "ace_windows" to "ACE (Win)",
            )
        val labels = mutableMapOf<String, String>()
        rule.setContent {
            expectedBySimulatorId.keys.forEach { simulatorId ->
                labels[simulatorId] = appScreenPrimarySimulatorLabel(simulatorId = simulatorId)
            }
        }

        expectedBySimulatorId.forEach { (simulatorId, expectedLabel) ->
            assertEquals(expectedLabel, labels[simulatorId], "simulatorId=$simulatorId")
        }
    }

    @Test
    fun `タグは括弧書きを除いたゲーム名で表示される`() {
        rule.setContent {
            AppScreenPrimarySimulatorTag(simulatorId = "lmu_windows")
        }

        rule.onNode(hasText("LMU")).assertExists()
        rule.onNode(hasText("LMU (Win)")).assertDoesNotExist()
    }
}
