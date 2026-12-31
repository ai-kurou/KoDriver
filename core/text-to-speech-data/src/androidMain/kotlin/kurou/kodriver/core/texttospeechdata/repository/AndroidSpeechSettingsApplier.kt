package kurou.kodriver.core.texttospeechdata.repository

import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import kurou.kodriver.domain.model.AndroidAudioUsage
import java.util.Locale

/**
 * [TextToSpeech] エンジンへ声・速度・高さ・音声用途を適用する際に、適用済みの値を覚えて変更時のみ設定する。
 *
 * 自分ではロックを持たない。呼び出し側（[AndroidTextToSpeechRepository]）が `voiceLock` を保持してから
 * [applyVoice] / [applySpeed] / [applyPitch] / [applyAudioUsage] / [reset] を呼ぶこと。
 *
 * @param locale 指定された声が見つからない場合に設定する言語。
 */
internal class AndroidSpeechSettingsApplier(
    private val locale: Locale,
) {
    private var appliedVoiceId: String? = null
    private var appliedSpeed: Float? = null
    private var appliedPitch: Float? = null
    private var appliedAudioUsage: AndroidAudioUsage? = null

    /**
     * setVoiceはエンジン全体に残る設定のため最後に適用したIDを覚えて変更時のみ呼ぶ。
     * QUEUE_ADDで待機中の発話にも新しい声が適用される可能性があるが、設定変更は稀なので許容する。
     * 適用値とエンジンへの設定を排他し、発話完了を待つsuspendポイントではロックを保持しない。
     */
    fun applyVoice(
        engine: TextToSpeech,
        voiceId: String,
    ) {
        if (appliedVoiceId == voiceId) return
        if (voiceId.isNotEmpty()) {
            val voice =
                try {
                    engine.voices?.firstOrNull { it.name == voiceId }
                } catch (_: Exception) {
                    null
                }
            if (voice == null || engine.setVoice(voice) != TextToSpeech.SUCCESS) {
                // 後から音声が導入された場合に適用できるよう、フォールバックした要求は適用済みとして覚えない。
                appliedVoiceId = null
                engine.setLanguage(locale)
                return
            }
        } else if (appliedVoiceId != null) {
            engine.setLanguage(locale)
        }
        appliedVoiceId = voiceId
    }

    /** 速度は成功した値だけを保持し、変更時または失敗後に再適用する。 */
    fun applySpeed(
        engine: TextToSpeech,
        speed: Float,
    ) {
        if (appliedSpeed == speed) return
        if (engine.setSpeechRate(speed) == TextToSpeech.SUCCESS) {
            appliedSpeed = speed
        }
    }

    /** 高さは成功した値だけを保持し、変更時または失敗後に再適用する。 */
    fun applyPitch(
        engine: TextToSpeech,
        pitch: Float,
    ) {
        if (appliedPitch == pitch) return
        if (engine.setPitch(pitch) == TextToSpeech.SUCCESS) {
            appliedPitch = pitch
        }
    }

    fun applyAudioUsage(
        engine: TextToSpeech,
        usage: AndroidAudioUsage,
        attributes: AudioAttributes,
    ) {
        if (appliedAudioUsage == usage) return
        if (engine.setAudioAttributes(attributes) == TextToSpeech.SUCCESS) appliedAudioUsage = usage
    }

    /** 再初期化したエンジンには前の声・速度・高さが引き継がれないため、適用済みの値を破棄する。 */
    fun reset() {
        appliedVoiceId = null
        appliedSpeed = null
        appliedPitch = null
        appliedAudioUsage = null
    }
}
