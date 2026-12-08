package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

// 設定画面や読み上げ判定を実装するときに同じデフォルト値を参照できるよう、この一箇所にのみ定義する。
private val brakeTemperatureEnabledStateDefaults: Map<ReadoutItemKey, Boolean> =
    mapOf(
        AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning to true,
    )

public class ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase(
    private val repository: AcrWindowsBrakeTemperaturePreferencesRepository,
) {
    public operator fun invoke(): Flow<Map<ReadoutItemKey, Boolean>> =
        repository.observeEnabledStates().map { persisted -> brakeTemperatureEnabledStateDefaults + persisted }
}
