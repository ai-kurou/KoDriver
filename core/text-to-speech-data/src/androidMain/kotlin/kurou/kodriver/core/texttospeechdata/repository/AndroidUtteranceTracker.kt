package kurou.kodriver.core.texttospeechdata.repository

import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CompletableDeferred
import kotlin.time.Duration

/**
 * [AndroidTextToSpeechRepository] の発話（utterance）の登録・完了・停止判定を管理する。
 *
 * 内部の状態は [utteranceLock] で保護する。このクラスは `voiceLock` を取らないため、
 * `voiceLock` との排他（順序・区切り）は呼び出し側（[AndroidTextToSpeechRepository]）が担う。
 */
internal class AndroidUtteranceTracker {
    private val utteranceLock = Any()

    /**
     * エンジンが受け付けてまだ再生を終えていない発話の上限時間。呼び出し側がキャンセルしても
     * キューには残るため、[pendingUtterances] とは別に持つ。[utteranceLock] で保護する。
     */
    private val queuedTimeLimits = mutableMapOf<String, Duration>()
    private val pendingUtterances = mutableMapOf<String, PendingUtterance>()
    private var activeUtteranceId: String? = null

    /** 発話を未完了として登録する。 */
    fun register(
        utteranceId: String,
        pending: PendingUtterance,
    ) {
        synchronized(utteranceLock) { pendingUtterances[utteranceId] = pending }
    }

    /**
     * [utteranceId] の上限時間を待ち時間に加え、キュー中の全発話の上限時間の合計を返す。
     */
    fun addQueuedTimeLimit(
        utteranceId: String,
        timeLimit: Duration,
    ): Duration =
        synchronized(utteranceLock) {
            queuedTimeLimits[utteranceId] = timeLimit
            queuedTimeLimits.values.fold(Duration.ZERO, Duration::plus)
        }

    /** エンジンが要求を拒否した発話を、待ち時間と未完了の両方から削除する。 */
    fun removeRejected(utteranceId: String) {
        synchronized(utteranceLock) {
            pendingUtterances.remove(utteranceId)
            queuedTimeLimits.remove(utteranceId)
        }
    }

    /** 完了を待ち終えた発話を未完了から削除する。 */
    fun remove(utteranceId: String) {
        synchronized(utteranceLock) { pendingUtterances.remove(utteranceId) }
    }

    /** 解放したエンジンで再生中だった発話の記録を消す。 */
    fun clearActive() {
        synchronized(utteranceLock) { activeUtteranceId = null }
    }

    /**
     * [utteranceId] の発話が再生中、または他に未完了の発話が無い場合に `true` を返す。
     * `engine.stop()` はエンジン全体の発話を止めるため、他の発話を巻き添えにしない判定に使う。
     */
    fun isSafeToStop(utteranceId: String): Boolean =
        synchronized(utteranceLock) {
            activeUtteranceId == utteranceId || pendingUtterances.keys.all { it == utteranceId }
        }

    /** エンジンの発話を全て止めた後に、待ち時間の記録を消す。 */
    fun clearQueuedTimeLimits() {
        synchronized(utteranceLock) { queuedTimeLimits.clear() }
    }

    fun createUtteranceProgressListener(): UtteranceProgressListener =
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
     * [onDone] / [onError] / [onStop][UtteranceProgressListener.onStop] のコールバックスレッドから呼ばれ、
     * 対応する [AndroidTextToSpeechRepository.speak] 呼び出し側を再開させる。`stop()` や新しい発話要求（`QUEUE_FLUSH`）で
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
    fun completePendingUtterancesExcept(exceptUtteranceId: String?) {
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
}

/** 発話の完了を待つための記録。[timeLimit] は読み上げが正常なら超えない上限時間。 */
internal class PendingUtterance(
    val timeLimit: Duration,
) {
    val completed = CompletableDeferred<Unit>()
}
