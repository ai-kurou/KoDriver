package kurou.kodriver.feature.otherlist

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.speechrecognition.usecase.ObserveWakeWordHotkeyRegistrationStateUseCase

/** ウェイクワードホットキーの登録に問題（競合・失敗）があるかを観測する冷たい Flow。 */
internal class OtherListWakeWordHotkeyFlow(
    observeRegistrationState: ObserveWakeWordHotkeyRegistrationStateUseCase,
) {
    val hasProblem: Flow<Boolean> = observeRegistrationState().map { it.isProblem }
}
