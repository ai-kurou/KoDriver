package kurou.kodriver.feature.otherlist

/** ログ削除・設定初期化フローの表示状態。 */
public data class OtherListResetUiState(
    val status: ResetStatus = ResetStatus.Idle,
) {
    val showResetConfirmDialog: Boolean get() = status == ResetStatus.Confirming
    val isResetting: Boolean get() = status == ResetStatus.Resetting
}

/** 確認 → 実行 → 結果通知という初期化操作の進行状態。同時に成り立たない状態を排他的に表す。 */
public enum class ResetStatus {
    /** 操作をしていない。 */
    Idle,

    /** 確認ダイアログを表示している。 */
    Confirming,

    /** 実行中。 */
    Resetting,

    /** 成功した。結果は未通知。 */
    Succeeded,

    /** 失敗した。結果は未通知。 */
    Failed,
}
