package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class OtherListAppUpdateRowTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `更新の失敗理由ごとに対応する文言を表示する`() {
        val expected =
            mapOf(
                OtherListAppUpdateFailure.InstallerNotPublished to
                    "このリリースはアプリ内で更新できません。リリースページから更新してください",
                OtherListAppUpdateFailure.DownloadFailed to
                    "ダウンロードに失敗しました。再試行するか、リリースページから更新してください",
                OtherListAppUpdateFailure.HashMismatch to
                    "ダウンロードした内容を検証できませんでした。再試行するか、リリースページから更新してください",
                OtherListAppUpdateFailure.InstallFailed to
                    "インストールに失敗しました。再試行するか、リリースページから更新してください",
                OtherListAppUpdateFailure.InstallSignatureMismatch to
                    "署名が異なるなどの理由で更新できません。Android Studio などで入れたアプリは、アンインストールしてリリースページの APK を入れ直してください",
                OtherListAppUpdateFailure.InstallPermissionRequired to
                    "アプリのインストールが許可されていません。設定画面で許可してから「再試行」を押してください",
            )
        assertEquals(OtherListAppUpdateFailure.entries.toSet(), expected.keys)
        var reason by mutableStateOf(OtherListAppUpdateFailure.InstallerNotPublished)
        rule.setContent {
            KoDriverTheme {
                otherListAppUpdateSupportingContent(
                    OtherListUiState(
                        inAppUpdateSupported = true,
                        appUpdateInstall = OtherListAppUpdateInstallState.Failed(reason),
                    ),
                )?.invoke()
            }
        }

        expected.forEach { (failure, message) ->
            reason = failure

            rule.onNodeWithText(message).assertIsDisplayed()
        }
    }
}
