package kurou.kodriver.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import org.junit.Test

private const val SIMULATOR_ID_ACR = "acr_windows"

/** 状態の組み合わせを持つ小さな部品を、ライト（左）・ダーク（右）のテーマで並べて撮る。 */
@Composable
private fun LightAndDark(content: @Composable () -> Unit) {
    Box(modifier = Modifier.requiredSize(480.dp, 320.dp)) {
        Row {
            listOf(false, true).forEach { dark ->
                KoDriverTheme(darkTheme = dark) {
                    Surface(modifier = Modifier.requiredSize(240.dp, 320.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) { content() }
                    }
                }
            }
        }
    }
}

class KoDriverSmallPartsScreenshotTest {
    @Test
    fun `スイッチ_オン_オフ`() =
        composeScreenshotTest {
            setContent {
                LightAndDark {
                    KoDriverSwitch(checked = true, onCheckedChange = {})
                    KoDriverSwitch(checked = false, onCheckedChange = {})
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `ラジオ行_選択_未選択`() =
        composeScreenshotTest {
            setContent {
                LightAndDark {
                    KoDriverRadioRow(selected = true, label = "選択中", onClick = {})
                    KoDriverRadioRow(selected = false, label = "未選択", onClick = {})
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `熱レベルの色`() =
        composeScreenshotTest {
            setContent {
                LightAndDark {
                    HeatLevel.entries.forEach { level ->
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .size(48.dp)
                                    .background(heatColor(level)),
                        ) {
                            Text(level.name, color = MaterialTheme.colorScheme.surface)
                        }
                    }
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `ヒント行_末尾テキストと末尾コンテンツ`() =
        composeScreenshotTest {
            setContent {
                LightAndDark {
                    KoDriverHintRow(label = "見出し", helpContentDescription = "ヘルプ", sheetContent = {})
                    KoDriverHintRow(
                        label = "見出し",
                        helpContentDescription = "ヘルプ",
                        trailingText = "補足",
                        sheetContent = {},
                    )
                    KoDriverHintRow(
                        label = "見出し",
                        helpContentDescription = "ヘルプ",
                        trailingContent = { Text("末尾") },
                        sheetContent = {},
                    )
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `案内文_正式リリース前とGT7のPC音声`() =
        composeScreenshotTest {
            setContent {
                LightAndDark {
                    PreReleaseNotice(simulatorId = SIMULATOR_ID_ACR)
                    Gt7Ps5PcAudioHint()
                    Gt7Ps5PcAudioHint(showsMicrophoneNote = true)
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `Kofi支援ボタン`() =
        composeScreenshotTest {
            setContent {
                LightAndDark { KofiSupportButton(modifier = Modifier.size(200.dp, 48.dp)) }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `ホットキーカード_通常_エラーと再試行`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface(modifier = Modifier.requiredSize(960.dp, 800.dp)) {
                        Row {
                            HotkeyCardSample(errorText = null, registration = null, clearEnabled = false)
                            HotkeyCardSample(
                                errorText = "このキーは使えません",
                                registration = KoDriverHotkeyRegistration("登録に失敗しました", canRetry = true),
                                clearEnabled = true,
                            )
                        }
                    }
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }
}

@Composable
private fun HotkeyCardSample(
    errorText: String?,
    registration: KoDriverHotkeyRegistration?,
    clearEnabled: Boolean,
) {
    KoDriverHotkeyCard(
        texts =
            KoDriverHotkeyCardTexts(
                title = "ホットキー",
                clear = "クリア",
                retry = "再試行",
                hint = "キーを押して割り当てます",
                guideLink = "ガイドを開く",
            ),
        modifierOptions = listOf("Ctrl", "Alt"),
        selectedModifier = "Ctrl",
        modifierLabel = { it },
        onSelectModifier = {},
        keyText = "F5",
        onAssign = {},
        clearEnabled = clearEnabled,
        onClear = {},
        errorText = errorText,
        registration = registration,
        onRetry = {},
        onOpenGuide = {},
        testTagPrefix = "sample",
        modifier = Modifier.requiredSize(480.dp, 800.dp),
    )
}
