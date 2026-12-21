package kurou.kodriver.feature.otherlist

/** OS起動時自動起動フローの表示状態。 */
internal data class OtherListStartupRegistrationUiState(
    val status: StartupStatus = StartupStatus.Disabled,
) {
    val startupEnabled: Boolean get() = status != StartupStatus.Disabled
    val startupDisabledByOs: Boolean get() = status == StartupStatus.BlockedByOs
}

/** OS起動時自動起動の状態。無効のときにOS側の状態は意味を持たないため、3状態で表す。 */
public enum class StartupStatus {
    /** アプリ側で自動起動を無効にしている。 */
    Disabled,

    /** 自動起動が有効で、OSも許可している。 */
    Enabled,

    /** 自動起動を有効にしたが、OS側の設定で無効になっている。 */
    BlockedByOs,
}
