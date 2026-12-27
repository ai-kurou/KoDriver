package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsEngineWarningSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** iRacing のエンジン警告の変化から、今回読み上げるべき音声イベントを決定する UseCase。 */
public class DetermineIracingWindowsEngineWarningReadoutUseCase {
    /**
     * [previous] から [current] で新しく立った警告だけを、[IracingWindowsEngineWarningType] の列挙順に読み上げる。
     * 初回（[previous] が null）・エンジン警告の項目全体が無効・個別の警告が無効な場合は読み上げない。
     */
    public fun determineEngineWarning(
        previous: IracingWindowsEngineWarningData?,
        current: IracingWindowsEngineWarningData,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): List<IracingWindowsEngineWarningSpeechEvent> {
        if (previous == null) return emptyList()
        if (!enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.EngineWarning.Root)) return emptyList()
        return IracingWindowsEngineWarningType.entries
            .filter { it in current.activeWarnings && it !in previous.activeWarnings }
            .filter { enabledStates.readoutEnabled(ITEM_KEYS.getValue(it)) }
            .map { IracingWindowsEngineWarningSpeechEvent(it) }
    }

    private companion object {
        val ITEM_KEYS: Map<IracingWindowsEngineWarningType, ReadoutItemKey> =
            mapOf(
                IracingWindowsEngineWarningType.WATER_TEMPERATURE to
                    IracingWindowsReadoutItemKey.EngineWarning.WaterTemperature,
                IracingWindowsEngineWarningType.FUEL_PRESSURE to
                    IracingWindowsReadoutItemKey.EngineWarning.FuelPressure,
                IracingWindowsEngineWarningType.OIL_PRESSURE to
                    IracingWindowsReadoutItemKey.EngineWarning.OilPressure,
                IracingWindowsEngineWarningType.OIL_TEMPERATURE to
                    IracingWindowsReadoutItemKey.EngineWarning.OilTemperature,
            )
    }
}
