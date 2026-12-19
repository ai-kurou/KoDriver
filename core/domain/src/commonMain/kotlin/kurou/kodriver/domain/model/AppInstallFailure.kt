package kurou.kodriver.domain.model

/** インストーラーの起動後に、OS 側のインストールが失敗した理由。 */
public enum class AppInstallFailure {
    /** インストール済みのアプリと署名が異なるため、上書きできなかった（Android Studio 等で入れたアプリなど）。 */
    SignatureMismatch,

    /** 上記以外の理由で、インストールが失敗または中断された。 */
    Other,
}
