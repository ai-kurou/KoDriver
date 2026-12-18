package kurou.kodriver.feature.otherhelpdetail

import kurou.kodriver.feature.otherhelpdetail.generated.resources.Res
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_android_install_description
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_android_install_title
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_badge_android
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_badge_windows
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_group_connect
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_group_install
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_gt7_description
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_gt7_title
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_hotkey_description
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_hotkey_title
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_windows_install_description
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_windows_install_title
import org.jetbrains.compose.resources.StringResource

private const val DOCS_BASE_URL = "https://github.com/ai-kurou/KoDriver/blob/main/docs/"

internal data class HelpLinkSpec(
    val title: StringResource,
    val description: StringResource,
    val url: String,
    val badge: StringResource? = null,
    /** Windows デスクトップ版でのみ意味があるリンク。Android では表示しない。 */
    val desktopOnly: Boolean = false,
)

internal data class HelpGroupSpec(
    val title: StringResource,
    val links: List<HelpLinkSpec>,
)

private val ALL_GROUPS =
    listOf(
        HelpGroupSpec(
            title = Res.string.help_group_install,
            links =
                listOf(
                    HelpLinkSpec(
                        title = Res.string.help_windows_install_title,
                        description = Res.string.help_windows_install_description,
                        url = DOCS_BASE_URL + "windows-install.md",
                        badge = Res.string.help_badge_windows,
                        desktopOnly = true,
                    ),
                    HelpLinkSpec(
                        title = Res.string.help_android_install_title,
                        description = Res.string.help_android_install_description,
                        url = DOCS_BASE_URL + "android-install.md",
                        badge = Res.string.help_badge_android,
                    ),
                ),
        ),
        HelpGroupSpec(
            title = Res.string.help_group_connect,
            links =
                listOf(
                    HelpLinkSpec(
                        title = Res.string.help_gt7_title,
                        description = Res.string.help_gt7_description,
                        url = DOCS_BASE_URL + "gt7-ps5-connection-setup.md",
                    ),
                    HelpLinkSpec(
                        title = Res.string.help_hotkey_title,
                        description = Res.string.help_hotkey_description,
                        url = DOCS_BASE_URL + "simhub-hotkey-setup.md",
                        badge = Res.string.help_badge_windows,
                        desktopOnly = true,
                    ),
                ),
        ),
    )

/** [isDesktop] が false のとき、デスクトップ専用のリンクを除いたグループ一覧を返す。 */
internal fun helpGroups(isDesktop: Boolean): List<HelpGroupSpec> =
    ALL_GROUPS
        .map { group -> group.copy(links = group.links.filter { isDesktop || !it.desktopOnly }) }
        .filter { it.links.isNotEmpty() }
