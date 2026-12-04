package kurou.kodriver.feature.speechrecognition

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.repository.SpeechPlaybackStateRepository
import kurou.kodriver.domain.speechrecognition.engine.SpeechRecognitionChimePlayer
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionChime
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionEvent
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionMode
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionTranscript
import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionRepository
import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionTranscriptRepository

/** [SpeechRecognitionRepository.setMode] で渡されたモードを記録するフェイク。認識イベントは流さない。 */
internal class FakeSpeechRecognitionModeRepository : SpeechRecognitionRepository {
    val modes = mutableListOf<SpeechRecognitionMode>()

    /** [failingMode] を伝えるときに投げる例外。モードの切り替え失敗を再現する。 */
    var failure: Throwable = IllegalStateException("mode failed")

    /** この値のモードを伝えると [failure] を投げる。null なら失敗させない。 */
    var failingMode: SpeechRecognitionMode? = null

    override fun isAvailable(): Boolean = true

    override fun observeRecognition(): Flow<SpeechRecognitionEvent> = emptyFlow()

    override fun setMode(mode: SpeechRecognitionMode) {
        if (mode == failingMode) throw failure
        modes += mode
    }
}

/** 読み上げの再生状態をテストから切り替えられるフェイク。 */
internal class FakeSpeechPlaybackStateRepository : SpeechPlaybackStateRepository {
    private val active = MutableStateFlow(false)
    override val isActive: StateFlow<Boolean> = active

    override fun update(
        sourceId: String,
        active: Boolean,
    ) {
        this.active.value = active
    }
}

/** 鳴らした確認音を記録するフェイク。[failure] を設定すると再生時にその例外を投げる。 */
internal class FakeSpeechRecognitionChimePlayer : SpeechRecognitionChimePlayer {
    val played = mutableListOf<SpeechRecognitionChime>()
    val playCount: Int get() = played.size
    var failure: Exception? = null

    /** true の間は再生が終わらず、取り消されたときに [cancelledChimes] へ記録する。 */
    var holdPlayback = false
    val cancelledChimes = mutableListOf<SpeechRecognitionChime>()
    val cancelled: Boolean get() = cancelledChimes.isNotEmpty()

    override suspend fun play(chime: SpeechRecognitionChime) {
        played += chime
        failure?.let { throw it }
        if (holdPlayback) {
            try {
                awaitCancellation()
            } catch (e: CancellationException) {
                cancelledChimes += chime
                throw e
            }
        }
    }
}

/** 通知された聞き取り状況を保持するフェイク。通知の履歴は [history] に残す。 */
internal class FakeSpeechRecognitionTranscriptRepository : SpeechRecognitionTranscriptRepository {
    private val state = MutableStateFlow(SpeechRecognitionTranscript())
    override val transcript: StateFlow<SpeechRecognitionTranscript> = state
    val history = mutableListOf<SpeechRecognitionTranscript>()

    override fun update(transcript: SpeechRecognitionTranscript) {
        history += transcript
        state.value = transcript
    }
}
