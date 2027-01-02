package kurou.kodriver.domain.preview

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/**
 * 解決済みの自由文言を、項目の開始音の後に試聴する。
 * 利用可否は所有者の [scope] で一度取得し、購読の有無にかかわらず保持する。
 * [onPreviewClicked] は所有者のスコープで試聴を開始し、再押しで停止する。
 * [preview] は呼び出し元のコルーチンで実行し、キャンセルと例外をそのまま伝播する。
 */
public class ReadoutTextPreviewHelper(
    private val scope: CoroutineScope,
    checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    observeSoundVolume: ObserveSoundVolumeUseCase,
    private val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    private val speakText: SpeakTextUseCase,
) {
    private val guard = ReadoutPreviewGuard(scope, checkTextToSpeechAvailable, observeSoundVolume)
    public val textToSpeechAvailable: StateFlow<Boolean> = guard.textToSpeechAvailable
    private val previewController = PreviewJobController(scope, idle = false)
    public val isPreviewing: StateFlow<Boolean> = previewController.state

    /** 再生中または開始待ちの試聴を止める。 */
    public fun stop() {
        previewController.stop()
    }

    /** 試聴中に呼ぶと停止し、停止中に呼ぶと開始音の後に [text] を読み上げる。 */
    public fun onPreviewClicked(
        text: String,
        key: ReadoutItemKey,
    ) {
        previewController.toggle(active = true) { activate ->
            val volume = guard.volumeForPreview(text) ?: return@toggle
            activate()
            playStartSoundForKey(key)
            speakText(text, volume = volume)
        }
    }

    /** 空白文言・TTS利用不可・音量0以下では開始音も本文も再生しない。 */
    public suspend fun preview(
        text: String,
        key: ReadoutItemKey,
    ) {
        val volume = guard.volumeForPreview(text) ?: return
        playStartSoundForKey(key)
        speakText(text, volume = volume)
    }
}
