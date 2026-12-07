package kurou.kodriver.domain.model

/**
 * KoDriver が扱う走行データ取得元。
 *
 * [id] は DataStore・WebSocket URL・読み上げ設定の永続化キーで共有する安定識別子。
 * 表示名ではないため、既存値を変更すると保存済み設定や外部連携 URL と互換性がなくなる。
 *
 * [requiresKoDriverServer] が true のシミュレーターは、Android 側から直接データを読めないため
 * Windows デスクトップアプリ内の KoDriver サーバー経由で購読する。
 *
 * [isPreRelease] が true のシミュレーターは、正式リリース前でバージョンの組み合わせによっては正しく動作しないため、各タブの最上部に案内を出す。
 */
public sealed class Simulator(
    public val id: String,
    public val requiresKoDriverServer: Boolean,
    public val isPreRelease: Boolean = false,
) {
    /** LMU の Windows 共有メモリを、Windows デスクトップアプリ経由で読むシミュレーター。 */
    public data object LmuWindows : Simulator(id = "lmu_windows", requiresKoDriverServer = true)

    /** GT7 の PS5 UDP テレメトリを、Android / Desktop から直接読むシミュレーター。 */
    public data object Gt7Ps5 : Simulator(id = "gt7_ps5", requiresKoDriverServer = false)

    /** Assetto Corsa EVO の Windows 共有メモリを、Windows デスクトップアプリ経由で読むシミュレーター。 */
    public data object AceWindows : Simulator(id = "ace_windows", requiresKoDriverServer = true, isPreRelease = true)

    /** Assetto Corsa Rally の Windows 共有メモリを、Windows デスクトップアプリ経由で読むシミュレーター。 */
    public data object AcrWindows : Simulator(id = "acr_windows", requiresKoDriverServer = true, isPreRelease = true)

    public companion object {
        /** 全シミュレーターの一覧。 */
        public val entries: List<Simulator> by lazy { listOf(LmuWindows, Gt7Ps5, AceWindows, AcrWindows) }

        /** 永続化された [id] からシミュレーターを復元する。不明な値は null を返すため、呼び出し側でデフォルト（[LmuWindows]）へフォールバックすること。 */
        public fun fromId(id: String): Simulator? = entries.find { it.id == id }
    }
}
