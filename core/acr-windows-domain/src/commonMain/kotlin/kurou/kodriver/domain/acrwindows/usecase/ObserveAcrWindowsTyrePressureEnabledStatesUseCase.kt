package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

// 設定画面と読み上げ判定が同じデフォルト値を参照できるよう、この一箇所にのみ定義する。
private val tyrePressureEnabledStateDefaults: Map<ReadoutItemKey, Boolean> =
    mapOf(
        AcrWindowsReadoutItemKey.TyrePressure.LowWarning to true,
        AcrWindowsReadoutItemKey.TyrePressure.HighWarning to true,
    )

/** ACR のタイヤ空気圧警告の有効状態を、デフォルト値を補って監視する。 */
public class ObserveAcrWindowsTyrePressureEnabledStatesUseCase(
    private val repository: AcrWindowsTyrePressurePreferencesRepository,
) {
    public operator fun invoke(): Flow<Map<ReadoutItemKey, Boolean>> =
        repository.observeEnabledStates().map { persisted -> tyrePressureEnabledStateDefaults + persisted }
}
