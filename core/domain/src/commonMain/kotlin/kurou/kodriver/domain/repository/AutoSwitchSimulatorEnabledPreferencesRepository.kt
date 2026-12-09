package kurou.kodriver.domain.repository

import kotlinx.coroutines.flow.Flow

/** シミュレーターのプロセス起動を検出して自動で切り替える設定を保存・観測するRepository。 */
public interface AutoSwitchSimulatorEnabledPreferencesRepository {
    public fun observeAutoSwitchSimulatorEnabled(): Flow<Boolean>

    public suspend fun saveAutoSwitchSimulatorEnabled(enabled: Boolean)
}
