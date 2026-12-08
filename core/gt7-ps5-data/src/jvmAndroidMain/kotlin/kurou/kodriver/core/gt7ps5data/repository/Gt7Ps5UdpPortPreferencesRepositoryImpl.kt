package kurou.kodriver.core.gt7ps5data.repository

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.gt7ps5data.model.Gt7Ps5UdpPortPreferences
import kurou.kodriver.core.gt7ps5data.preferences.fallbackOnReadError
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5UdpPortPreferencesRepository

internal class Gt7Ps5UdpPortPreferencesRepositoryImpl(
    private val dataStore: DataStore<Gt7Ps5UdpPortPreferences>,
) : Gt7Ps5UdpPortPreferencesRepository {
    /**
     * 値が1つも届かないと接続先ポートが決まらず UI が設定待ちのまま固まるため、
     * 読み取り失敗時はデフォルトポートで動作を継続し、回復後に保存値へ切り替える（[fallbackOnReadError]）。
     */
    override fun port(): Flow<Int> =
        dataStore.data
            .map { it.port }
            .fallbackOnReadError(Gt7Ps5UdpPortPreferences().port)

    override suspend fun savePort(port: Int) {
        dataStore.updateData { it.copy(port = port) }
    }
}
