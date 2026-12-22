package kurou.kodriver.feature.otherlist

/** ログ削除・設定初期化フローの表示状態。 */
public data class OtherListResetUiState(
    val status: ResetStatus = ResetStatus.Idle,
) {
    val showResetConfirmDialog: Boolean get() = status == ResetStatus.Confirming
    val isResetting: Boolean get() = status == ResetStatus.Resetting
}

/** 確認 → 実行 → 結果通知という初期化操作の進行状態。同時に成り立たない状態を排他的に表す。 */
public sealed interface ResetStatus {
    /** 操作をしていない。 */
    public data object Idle : ResetStatus

    /** 確認ダイアログを表示している。 */
    public data object Confirming : ResetStatus

    /** 実行中。 */
    public data object Resetting : ResetStatus

    /** 成功した。結果は未通知。 */
    public data object Succeeded : ResetStatus

    /** 失敗した。結果は未通知。 */
    public data object Failed : ResetStatus
}
