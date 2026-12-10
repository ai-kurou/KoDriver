package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository

/** ACR のコースを何等分した位置で読み上げるかを保存する。 */
public class SaveAcrWindowsStageProgressDivisionsUseCase(
    private val repository: AcrWindowsRemainingDistancePreferencesRepository,
) {
    public suspend operator fun invoke(divisions: Int): Unit = repository.saveProgressDivisions(divisions)
}
