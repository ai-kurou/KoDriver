package kurou.kodriver.feature.otherlist

internal data class OtherListAppUpdateUiState(
    val hasAppUpdate: Boolean = false,
    /** アプリ内更新が使えるプラットフォームか（Desktop・Android）。 */
    val inAppUpdateSupported: Boolean = false,
    val install: OtherListAppUpdateInstallState = OtherListAppUpdateInstallState.Idle,
)
