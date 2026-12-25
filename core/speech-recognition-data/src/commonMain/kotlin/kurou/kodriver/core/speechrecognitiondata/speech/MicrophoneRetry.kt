package kurou.kodriver.core.speechrecognitiondata.speech

/** マイクの取得・読み取りに連続して失敗したとき、利用不可として完了するまでの回数。 */
internal const val VOSK_MAX_CONSECUTIVE_MICROPHONE_FAILURES = 10

/** この回数（100ミリ秒ずつで5秒分）続けて読み取れたら、マイクが正常に動いているとみなして連続失敗を数え直す。 */
internal const val VOSK_HEALTHY_READ_COUNT = 50

/** マイクの失敗後に再開するまでの待ち時間の初期値。失敗が続くたびに倍にする。 */
internal const val VOSK_RETRY_INITIAL_DELAY_MILLIS = 1_000L

/** マイクの失敗後に再開するまでの待ち時間の上限。 */
internal const val VOSK_RETRY_MAX_DELAY_MILLIS = 30_000L

/** [failures] 回続けて失敗したあと、再開するまでの待ち時間。 */
internal fun retryDelayMillis(failures: Int): Long {
    var delayMillis = VOSK_RETRY_INITIAL_DELAY_MILLIS
    repeat(failures - 1) { delayMillis = minOf(delayMillis * 2, VOSK_RETRY_MAX_DELAY_MILLIS) }
    return delayMillis
}
