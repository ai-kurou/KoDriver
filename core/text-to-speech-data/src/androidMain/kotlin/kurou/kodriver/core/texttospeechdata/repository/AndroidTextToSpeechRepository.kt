package kurou.kodriver.core.texttospeechdata.repository

import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import io.sentry.Sentry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kurou.kodriver.domain.model.ANDROID_AUDIO_USAGE_DEFAULT
import kurou.kodriver.domain.model.AndroidAudioUsage
import kurou.kodriver.domain.model.SpeechOptions
import kurou.kodriver.domain.model.TextToSpeechUnavailableReason
import kurou.kodriver.domain.model.VOICE_PITCH_MAX
import kurou.kodriver.domain.model.VOICE_PITCH_MIN
import kurou.kodriver.domain.model.VOICE_SPEED_MAX
import kurou.kodriver.domain.model.VOICE_SPEED_MIN
import kurou.kodriver.domain.repository.TextToSpeechRepository
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal fun androidAudioUsageToPlatformUsage(usage: AndroidAudioUsage): Int =
    when (usage) {
        AndroidAudioUsage.MEDIA -> AudioAttributes.USAGE_MEDIA
        AndroidAudioUsage.COMMUNICATION -> AudioAttributes.USAGE_VOICE_COMMUNICATION
        AndroidAudioUsage.RINGTONE -> AudioAttributes.USAGE_NOTIFICATION_RINGTONE
        AndroidAudioUsage.NOTIFICATION -> AudioAttributes.USAGE_NOTIFICATION
        AndroidAudioUsage.ALARM -> AudioAttributes.USAGE_ALARM
        AndroidAudioUsage.ASSISTANT -> AudioAttributes.USAGE_ASSISTANT
    }

private fun createAudioAttributes(usage: AndroidAudioUsage): AudioAttributes =
    AudioAttributes
        .Builder()
        .setUsage(
            androidAudioUsageToPlatformUsage(usage),
        ).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

private val UTTERANCE_BASE_TIME_LIMIT = 15.seconds
private val UTTERANCE_TIME_LIMIT_PER_CHAR = 1.seconds

/** 読み上げが正常なら超えないよう、文字数と速度から余裕を持って見積もった上限時間。 */
private fun utteranceTimeLimit(
    text: String,
    speed: Float,
): Duration = UTTERANCE_BASE_TIME_LIMIT + UTTERANCE_TIME_LIMIT_PER_CHAR * (text.length / speed.toDouble())

private fun readDefaultVoiceId(engine: TextToSpeech): String? =
    try {
        engine.voice?.name
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

/**
 * Androidの [TextToSpeech] でテキストを読み上げる [TextToSpeechRepository]。
 *
 * [TextToSpeech] の初期化は非同期（`OnInitListener`）で完了するため、最初の読み上げ要求時に
 * 初期化の完了を待ち合わせてからエンジンを使う。初期化に失敗した場合・読み上げ言語が
 * 利用できない場合・発話完了通知の登録に失敗した場合は、以降の読み上げを行わず
 * `isAvailable()` も `false` を返す。
 *
 * 一度使えたエンジンは、エンジンアプリの更新・強制停止などで接続が切れることがある。[speak] の要求が
 * 拒否された場合はエンジンを作り直して1回だけ再試行し、完了通知が上限時間内に届かない場合も
 * エンジンを解放して、次の読み上げで作り直す。
 *
 * [speak] は [UtteranceProgressListener] で発話の完了（エラー・打ち切りを含む）通知を待ち合わせるため、
 * 実際に読み上げが終わるまで（あるいはコルーチンのキャンセルで打ち切られるまで）
 * suspendする。`:core:narrator` の `NarratorEngine` は「開始音のWAV再生と同じコルーチン上で
 * 完了・割り込みを扱える」ことを前提に `customSpeak` フックへこのRepositoryを渡しているため、
 * ここが即座に返ってしまうと発話中に次のイベントの音声が重なってしまう。
 *
 * このRepositoryはKoinで `single` 登録されアプリ全体で共有されるため、コルーチンのキャンセルで
 * [TextToSpeech.stop] （エンジン全体の発話を止める）を呼ぶのは、キャンセルされた呼び出しが
 * 実際にエンジン上で再生中（[UtteranceProgressListener.onStart] 済み）である場合に限る。
 * まだ再生開始前（＝他の発話の後ろにキューイングされているだけ）の呼び出しがキャンセルされても、
 * 現在再生中の無関係な発話を巻き添えで止めない。
 *
 * @param textToSpeechFactory `OnInitListener` を受け取って [TextToSpeech] を生成する。
 *   `Context` への依存をKoinモジュール側に閉じ込め、テストではFakeを渡せるようにするためラムダで受ける。
 * @param locale 読み上げに使う言語。読み上げ文言は日本語のため既定は [Locale.JAPANESE]。
 * @param volumeParamsFactory 音量（0.0〜1.0）を [TextToSpeech.speak] のparamsへ変換する。
 *   `Bundle` はJVMホストテストでは動作しないため、テストではFakeを渡せるようにしている。
 * @param audioUsageProvider 保存済みの音声用途を取得する。
 * @param audioAttributesFactory 音声用途から [AudioAttributes] を生成する。ホストテストではFakeを渡す。
 * @param failureReporter エンジンを作り直しても読み上げられない場合や、完了通知が届かない場合に記録する。
 */
internal class AndroidTextToSpeechRepository(
    private val textToSpeechFactory: (TextToSpeech.OnInitListener) -> TextToSpeech,
    private val locale: Locale = Locale.JAPANESE,
    private val volumeParamsFactory: (Float) -> Bundle = { volume ->
        Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume) }
    },
    private val audioUsageProvider: suspend () -> AndroidAudioUsage = { ANDROID_AUDIO_USAGE_DEFAULT },
    private val audioAttributesFactory: (AndroidAudioUsage) -> AudioAttributes = ::createAudioAttributes,
    private val failureReporter: (String) -> Unit = { message -> Sentry.captureMessage(message) },
) : TextToSpeechRepository {
    private val mutex = Mutex()
    private val voiceLock = Any()
    private var appliedVoiceId: String? = null
    private var appliedSpeed: Float? = null
    private var appliedPitch: Float? = null
    private var appliedAudioUsage: AndroidAudioUsage? = null
    private var defaultVoiceIdValue: String? = null

    /** 日本語の初期化で選ばれた音声ID。試聴や個別の音声指定では変えない。 */
    internal val defaultVoiceId: String?
        get() = synchronized(voiceLock) { defaultVoiceIdValue }

    private var initialized = false

    /** 一度でも使えたエンジンがあるか。ある場合は、失ったエンジンを次の要求で作り直す。 */
    private var hadEngine = false

    /** [mutex] で更新し、[voiceLock] 内では作り直し前の古いエンジンを見分けるために読む。 */
    @Volatile
    private var textToSpeech: TextToSpeech? = null

    /** 作り直しても読み上げを拒否され、まだ一度も受け付けられていないか。 */
    @Volatile
    private var speechRejected = false

    /**
     * エンジンが受け付けてまだ再生を終えていない発話の上限時間。呼び出し側がキャンセルしても
     * キューには残るため、[pendingUtterances] とは別に持つ。[utteranceLock] で保護する。
     */
    private val queuedTimeLimits = mutableMapOf<String, Duration>()
    private var unavailableReason: TextToSpeechUnavailableReason? = null
    private val utteranceLock = Any()
    private val pendingUtterances = mutableMapOf<String, PendingUtterance>()
    private val utteranceIdSequence = AtomicLong()
    private var activeUtteranceId: String? = null

    override suspend fun isAvailable(): Boolean = ensureInitialized() != null

    /**
     * 利用できない理由を返す。[ensureInitialized] が設定する [unavailableReason] を返すため、
     * 未初期化なら先に初期化を待ち合わせる。
     *
     * 前回の初期化が失敗している場合は、ユーザーがエンジンや日本語データを導入した可能性があるため
     * 再初期化を試みる。一度も使えていない間は、読み上げ（[speak]）のたびにエンジンを生成し直さないよう、
     * 再試行はここでのみ行う。初期化できても読み上げを拒否され続けている場合は
     * [TextToSpeechUnavailableReason.EngineMissing] を返す。
     */
    override suspend fun unavailableReason(): TextToSpeechUnavailableReason? {
        ensureInitialized(retryIfUnavailable = true)
        return unavailableReason ?: TextToSpeechUnavailableReason.EngineMissing.takeIf { speechRejected }
    }

    /**
     * 一覧取得と読み上げで同じエンジンを共有する。初期化に失敗した場合は `null` を返す。
     *
     * [retryIfUnavailable] が `true` の場合、前回の初期化が失敗していれば再初期化を試みる。
     * 音声一覧の再読み込みで、後から導入した日本語データを反映するために使う。
     */
    internal suspend fun engineOrNull(retryIfUnavailable: Boolean = false): TextToSpeech? =
        ensureInitialized(retryIfUnavailable = retryIfUnavailable)

    /** [voiceId] に対応する音声を使い、未指定・見つからない場合は既定の日本語音声を使う。 */
    override suspend fun speak(
        text: String,
        queue: Boolean,
        options: SpeechOptions,
    ) {
        if (text.isBlank()) return
        val engine = ensureInitialized() ?: return
        // 用途の解決はDataStoreを読むsuspendポイントのため、発話の登録（pendingUtterances）や
        // 既存発話の完了処理より前に行い、ここでキャンセルされても中途半端な状態を残さない。
        val resolvedAudioUsage = options.audioUsage ?: resolveAudioUsageOrDefault()
        val request =
            SpeechRequest(text, queue, options, resolvedAudioUsage, audioAttributesFactory(resolvedAudioUsage))
        if (trySpeak(engine, request)) return
        discardEngine(engine)
        val recreated = ensureInitialized()
        if (recreated != null && trySpeak(recreated, request)) return
        recreated?.let {
            speechRejected = true
            discardEngine(it)
        }
        failureReporter("TextToSpeech failed to speak after recreating the engine")
    }

    /**
     * [engine] へ読み上げを要求し、完了まで待つ。要求が拒否された場合は `false` を返す。
     *
     * 接続が切れると完了通知が届かないため、上限時間を過ぎた場合はエンジンを解放する。
     * 途中まで読み上げた可能性があるので、同じ文言は読み直さない。
     */
    private suspend fun trySpeak(
        engine: TextToSpeech,
        request: SpeechRequest,
    ): Boolean {
        val options = request.options
        val speed = options.speed.coerceIn(VOICE_SPEED_MIN, VOICE_SPEED_MAX)
        val utteranceId = "kodriver_tts_${utteranceIdSequence.incrementAndGet()}"
        val pending = PendingUtterance(utteranceTimeLimit(request.text, speed))
        var timeLimit = pending.timeLimit
        val result =
            synchronized(voiceLock) {
                // 古いエンジンへの設定を適用済みと記録すると、作り直したエンジンに反映されなくなる。
                if (textToSpeech !== engine) return false
                // 停止判定がエンジンへ未投入の要求を pending と誤認しないよう、登録から
                // engine.speak() の結果確定までをキャンセル時の停止判定と同じロックで保護する。
                synchronized(utteranceLock) { pendingUtterances[utteranceId] = pending }
                if (!request.queue) {
                    // QUEUE_FLUSHは現在再生中・キュー中の発話をすべて打ち切るため、それらに対応する
                    // speak()呼び出しがonStop通知を待ち続けないよう、ここで明示的に完了させる。
                    completePendingUtterancesExcept(utteranceId)
                }
                // QUEUE_ADDは前の発話の後に再生されるため、待ち時間として前の発話の上限も加える。
                synchronized(utteranceLock) {
                    queuedTimeLimits[utteranceId] = pending.timeLimit
                    timeLimit = queuedTimeLimits.values.fold(Duration.ZERO, Duration::plus)
                }
                applyVoice(engine, options.voiceId)
                applySpeed(engine, speed)
                applyPitch(engine, options.pitch.coerceIn(VOICE_PITCH_MIN, VOICE_PITCH_MAX))
                applyAudioUsage(engine, request.audioUsage, request.audioAttributes)
                val speakResult =
                    engine.speak(
                        request.text,
                        if (request.queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH,
                        volumeParamsFactory(options.volume.coerceIn(0, 100) / VOLUME_SCALE),
                        utteranceId,
                    )
                if (speakResult != TextToSpeech.SUCCESS) {
                    // 失敗した要求をpendingに残すと、別の発話の停止判定を誤らせる。
                    synchronized(utteranceLock) {
                        pendingUtterances.remove(utteranceId)
                        queuedTimeLimits.remove(utteranceId)
                    }
                }
                speakResult
            }
        // 発話要求自体が失敗した場合、onDone/onError/onStopのいずれも呼ばれないため待たない。
        if (result != TextToSpeech.SUCCESS) return false
        speechRejected = false
        try {
            if (withTimeoutOrNull(timeLimit) { pending.completed.await() } == null) {
                failureReporter("TextToSpeech utterance did not complete in time")
                discardEngine(engine)
            }
        } catch (e: CancellationException) {
            stopEngineIfNoOtherUtterance(engine, utteranceId)
            throw e
        } finally {
            synchronized(utteranceLock) { pendingUtterances.remove(utteranceId) }
        }
        return true
    }

    /**
     * 使えなくなった [broken] を解放し、次の [ensureInitialized] で作り直せるようにする。
     * 別の呼び出しがすでに作り直していた場合は何もしない。
     */
    private suspend fun discardEngine(broken: TextToSpeech) {
        mutex.withLock {
            if (textToSpeech !== broken) return@withLock
            textToSpeech = null
            synchronized(voiceLock) {
                completePendingUtterancesExcept(null)
                synchronized(utteranceLock) { activeUtteranceId = null }
                broken.shutdown()
            }
        }
    }

    /** 用途の取得に失敗した場合は既定の用途へフォールバックする。キャンセルは握りつぶさず再送出する。 */
    private suspend fun resolveAudioUsageOrDefault(): AndroidAudioUsage =
        try {
            audioUsageProvider()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ANDROID_AUDIO_USAGE_DEFAULT
        }

    /**
     * engine.stop()は全発話を止めるため、他の発話がpendingなら巻き添えにしない。
     * voiceLockでspeak()と直列化し、停止判定後に別の発話がエンジンへ追加される競合も防ぐ。
     */
    private fun stopEngineIfNoOtherUtterance(
        engine: TextToSpeech,
        utteranceId: String,
    ) {
        synchronized(voiceLock) {
            val shouldStop =
                synchronized(utteranceLock) {
                    activeUtteranceId == utteranceId || pendingUtterances.keys.all { it == utteranceId }
                }
            if (shouldStop) {
                engine.stop()
                synchronized(utteranceLock) { queuedTimeLimits.clear() }
            }
        }
    }

    /**
     * setVoiceはエンジン全体に残る設定のため最後に適用したIDを覚えて変更時のみ呼ぶ。
     * QUEUE_ADDで待機中の発話にも新しい声が適用される可能性があるが、設定変更は稀なので許容する。
     * 適用値とエンジンへの設定を排他し、発話完了を待つsuspendポイントではロックを保持しない。
     */
    private fun applyVoice(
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
    private fun applySpeed(
        engine: TextToSpeech,
        speed: Float,
    ) {
        if (appliedSpeed == speed) return
        if (engine.setSpeechRate(speed) == TextToSpeech.SUCCESS) {
            appliedSpeed = speed
        }
    }

    /** 高さは成功した値だけを保持し、変更時または失敗後に再適用する。 */
    private fun applyPitch(
        engine: TextToSpeech,
        pitch: Float,
    ) {
        if (appliedPitch == pitch) return
        if (engine.setPitch(pitch) == TextToSpeech.SUCCESS) {
            appliedPitch = pitch
        }
    }

    private fun applyAudioUsage(
        engine: TextToSpeech,
        usage: AndroidAudioUsage,
        attributes: AudioAttributes,
    ) {
        if (appliedAudioUsage == usage) return
        if (engine.setAudioAttributes(attributes) == TextToSpeech.SUCCESS) appliedAudioUsage = usage
    }

    /** 再初期化したエンジンには前の声・速度・高さが引き継がれないため、適用済みの値を破棄する。 */
    private fun resetAppliedState() {
        synchronized(voiceLock) {
            appliedVoiceId = null
            appliedSpeed = null
            appliedPitch = null
            appliedAudioUsage = null
            defaultVoiceIdValue = null
        }
    }

    private fun createUtteranceProgressListener(): UtteranceProgressListener =
        object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                synchronized(utteranceLock) { activeUtteranceId = utteranceId }
            }

            override fun onDone(utteranceId: String?) = completeUtterance(utteranceId)

            override fun onStop(
                utteranceId: String?,
                interrupted: Boolean,
            ) = completeUtterance(utteranceId)

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = completeUtterance(utteranceId)
        }

    /**
     * 初回呼び出し時のみ [TextToSpeech] を生成し、初期化完了を待つ。
     * 利用できない場合は `null` を返し、[unavailableReason] にその理由を記録する。一度も使えていなければ、
     * 以降の [speak] / [isAvailable] では再初期化せず、[unavailableReason] の呼び出し時のみ再初期化する。
     * 一度使えた後にエンジンを失った場合は、どの呼び出しでも再初期化する。
     * 初期化待機中にキャンセルされた場合はエンジンを解放し、次回呼び出しで再初期化する。
     *
     * 理由の切り分けは、[TextToSpeech.OnInitListener] の結果と [TextToSpeech.setLanguage] の結果の
     * どちらで失敗したかで行う。エンジンサービス自体が端末に存在しない・バインドに失敗した場合は
     * 初期化そのものが `SUCCESS` 以外で完了するため [TextToSpeechUnavailableReason.EngineMissing] とし、
     * 初期化自体は成功したが言語データ（日本語）が無い場合は [TextToSpeechUnavailableReason.LanguageDataMissing] とする。
     * 発話完了通知の登録失敗はエンジン自体の異常とみなし [TextToSpeechUnavailableReason.EngineMissing] 扱いにする。
     */
    private suspend fun ensureInitialized(retryIfUnavailable: Boolean = false): TextToSpeech? =
        mutex.withLock {
            val needsRetry = textToSpeech == null && (retryIfUnavailable || hadEngine)
            if (initialized && !needsRetry) return@withLock textToSpeech
            initialized = true
            unavailableReason = null
            val initStatus = CompletableDeferred<Int>()
            val engine = textToSpeechFactory { status -> initStatus.complete(status) }
            resetAppliedState()
            val status = awaitInitStatus(initStatus, engine)
            textToSpeech = prepareEngine(engine, status)
            if (textToSpeech != null) hadEngine = true
            textToSpeech
        }

    /** 初期化完了を待つ。待機中にキャンセルされた場合はエンジンを解放し、次回呼び出しで再初期化できるようにする。 */
    private suspend fun awaitInitStatus(
        initStatus: CompletableDeferred<Int>,
        engine: TextToSpeech,
    ): Int =
        try {
            initStatus.await()
        } catch (e: CancellationException) {
            engine.shutdown()
            initialized = false
            throw e
        }

    /**
     * 初期化結果に応じてエンジンを使える状態にして返す。失敗した場合は [unavailableReason] を記録し、エンジンを解放して `null` を返す。
     */
    private fun prepareEngine(
        engine: TextToSpeech,
        status: Int,
    ): TextToSpeech? {
        val failure =
            when {
                status != TextToSpeech.SUCCESS -> {
                    TextToSpeechUnavailableReason.EngineMissing
                }

                engine.setLanguage(locale) < TextToSpeech.LANG_AVAILABLE -> {
                    TextToSpeechUnavailableReason.LanguageDataMissing
                }

                else -> {
                    synchronized(voiceLock) { defaultVoiceIdValue = readDefaultVoiceId(engine) }
                    val listenerRegistered =
                        engine.setOnUtteranceProgressListener(createUtteranceProgressListener()) ==
                            TextToSpeech.SUCCESS
                    if (listenerRegistered) null else TextToSpeechUnavailableReason.EngineMissing
                }
            }
        if (failure == null) return engine
        unavailableReason = failure
        engine.shutdown()
        return null
    }

    /**
     * [onDone] / [onError] / [onStop][UtteranceProgressListener.onStop] のコールバックスレッドから呼ばれ、
     * 対応する [speak] 呼び出し側を再開させる。`stop()` や新しい発話要求（`QUEUE_FLUSH`）で
     * 打ち切られた場合は `onDone`/`onError` ではなく `onStop` が呼ばれるため、これも完了扱いにしないと
     * 打ち切られた側の `speak()` が再開しないまま残ってしまう。
     */
    private fun completeUtterance(utteranceId: String?) {
        utteranceId?.let { id ->
            synchronized(utteranceLock) {
                queuedTimeLimits.remove(id)
                pendingUtterances.remove(id)
            }?.completed?.complete(Unit)
        }
    }

    /**
     * [exceptUtteranceId] 以外の残っているpendingな発話をすべて即座に完了させる。
     * `QUEUE_FLUSH`（新しい発話要求）は、Androidが実際に `onStop` を
     * 通知するかどうかに関わらず対象の発話をすべて打ち切るため、コールバックを待たずここで解決する。
     */
    private fun completePendingUtterancesExcept(exceptUtteranceId: String?) {
        val completed =
            synchronized(utteranceLock) {
                // エンジンのキューも空になるため、待ち時間に数えていた分を捨てる。
                queuedTimeLimits.clear()
                pendingUtterances.keys
                    .filter { it != exceptUtteranceId }
                    .mapNotNull { id -> pendingUtterances.remove(id) }
            }
        completed.forEach { it.completed.complete(Unit) }
    }

    private class PendingUtterance(
        val timeLimit: Duration,
    ) {
        val completed = CompletableDeferred<Unit>()
    }

    private class SpeechRequest(
        val text: String,
        val queue: Boolean,
        val options: SpeechOptions,
        val audioUsage: AndroidAudioUsage,
        val audioAttributes: AudioAttributes,
    )

    private companion object {
        const val VOLUME_SCALE = 100f
    }
}
