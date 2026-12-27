package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsEngineWarningSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsEngineWarningReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsEngineWarningReadoutUseCase()
    private val none = IracingWindowsEngineWarningData(emptySet())
    private val all = IracingWindowsEngineWarningData(IracingWindowsEngineWarningType.entries.reversed().toSet())

    // 既定はOFFのため、読み上げ対象の項目全体を明示的に有効にする。
    private val rootEnabled: Map<ReadoutItemKey, Boolean> =
        mapOf(IracingWindowsReadoutItemKey.EngineWarning.Root to true)

    @Test
    fun `新しく立った警告だけを列挙順に返し初回と継続中は返さない`() {
        assertEquals(
            IracingWindowsEngineWarningType.entries.map { IracingWindowsEngineWarningSpeechEvent(it) },
            useCase.determineEngineWarning(none, all, rootEnabled),
        )
        assertEquals(emptyList(), useCase.determineEngineWarning(null, all, emptyMap()))
        assertEquals(emptyList(), useCase.determineEngineWarning(all, all, emptyMap()))
        assertEquals(emptyList(), useCase.determineEngineWarning(all, none, emptyMap()))
    }

    @Test
    fun `項目全体や個別の警告が無効なら返さない`() {
        assertEquals(
            emptyList(),
            useCase.determineEngineWarning(
                none,
                all,
                mapOf(IracingWindowsReadoutItemKey.EngineWarning.Root to false),
            ),
        )
        val disabled: Map<ReadoutItemKey, Boolean> =
            rootEnabled +
                mapOf(
                    IracingWindowsReadoutItemKey.EngineWarning.WaterTemperature to false,
                    IracingWindowsReadoutItemKey.EngineWarning.OilTemperature to false,
                )
        assertEquals(
            listOf(IracingWindowsEngineWarningType.FUEL_PRESSURE, IracingWindowsEngineWarningType.OIL_PRESSURE),
            useCase.determineEngineWarning(none, all, disabled).map { it.warning },
        )
    }
}
