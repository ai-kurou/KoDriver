package kurou.kodriver.domain.model

public sealed interface HotkeyRegistrationState {
    /** 他アプリとの競合または登録失敗で、ホットキーが使えない状態か。 */
    public val isProblem: Boolean
        get() = this is Conflict || this is Failed

    public data object Unsupported : HotkeyRegistrationState

    public data object Registering : HotkeyRegistrationState

    public data object Registered : HotkeyRegistrationState

    public data object Conflict : HotkeyRegistrationState

    public data class Failed(
        val errorCode: Int,
    ) : HotkeyRegistrationState
}
