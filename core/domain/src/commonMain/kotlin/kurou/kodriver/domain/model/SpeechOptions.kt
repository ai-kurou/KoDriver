package kurou.kodriver.domain.model

/**
 * 読み上げ1回分の声の設定。
 *
 * @param volume 読み上げ音量（0〜100）。アプリの読み上げ音量設定に合わせる。0なら発話しない。
 * @param voiceId Windowsは音声名、Androidは Voice.name。空ならシステム既定、
 *   見つからなければ日本語音声へフォールバックする。
 * @param speed 読み上げ速度。1.0が標準、0.5〜2.0。範囲外は実装側でcoerceInする。
 * @param pitch 声の高さ。1.0が標準、0.5〜2.0。範囲外は実装側でcoerceInする。
 * @param audioUsage Androidの音声用途。nullなら保存済み設定を使う。Android以外では無視する。
 */
public data class SpeechOptions(
    val volume: Int = 100,
    val voiceId: String = VOICE_ID_UNSPECIFIED,
    val speed: Float = VOICE_SPEED_DEFAULT,
    val pitch: Float = VOICE_PITCH_DEFAULT,
    val audioUsage: AndroidAudioUsage? = null,
)
