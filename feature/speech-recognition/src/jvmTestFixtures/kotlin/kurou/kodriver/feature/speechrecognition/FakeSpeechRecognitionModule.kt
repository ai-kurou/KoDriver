package kurou.kodriver.feature.speechrecognition

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.speechrecognition.repository.WakeWordHotkeyRepository
import org.koin.dsl.module

/**
 * テスト用の Fake Koin モジュール（testFixtures）。:core:data の代わりに音声認識系 Repository の
 * Fake 実装をバインドする。WakeWordHotkeyRepository は、OS へのホットキー登録を避けるために用意している。
 */
val fakeSpeechRecognitionModule =
    module {
        single<WakeWordHotkeyRepository> { FakeSpeechRecognitionWakeWordHotkeyRepository() }
    }

class FakeSpeechRecognitionWakeWordHotkeyRepository : WakeWordHotkeyRepository {
    override fun pressStream(): Flow<Unit> = emptyFlow()

    override fun registrationStateStream(): Flow<HotkeyRegistrationState> = flowOf(HotkeyRegistrationState.Unsupported)

    override suspend fun retryRegistration() = Unit
}
