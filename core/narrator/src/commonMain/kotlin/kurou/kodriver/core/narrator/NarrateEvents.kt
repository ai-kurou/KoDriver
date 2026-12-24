package kurou.kodriver.core.narrator

/**
 * 読み上げイベントを順に、本文の確定・再生・ログ保存まで処理する共通ループ。
 *
 * [resolveText] が失敗した、または本文が空のイベントは [speak] を呼ばず [skipped] として扱う。
 * どのイベントもログは保存し、保存の失敗では後続の処理を止めない（[runCatchingTelemetryLogSave]）。
 * ログの組み立て（[buildLog]）の例外は捕捉しない。
 * `:core:narrator` は `:core:domain` に依存しないため、イベント・結果・ログの型は呼び出し側から受け取る。
 *
 * @return 本文を確定できたのに [speak] が [skipped] を返したイベントが1件でもあれば true。
 *   本文がなくスキップしたイベントは含めない。
 */
@Suppress("LongParameterList")
public suspend fun <EVENT, OUTCOME, LOG> narrateEvents(
    events: List<EVENT>,
    resolveText: suspend (EVENT) -> String?,
    speak: (event: EVENT, text: String) -> OUTCOME,
    skipped: OUTCOME,
    buildLog: (event: EVENT, text: String, outcome: OUTCOME) -> LOG,
    saveLog: suspend (LOG) -> Unit,
    onOutcome: (OUTCOME) -> Unit = {},
): Boolean {
    var droppedByPriority = false
    events.forEach { event ->
        val text = runCatchingNarratorError { resolveText(event) }?.takeIf { it.isNotBlank() }
        val outcome = if (text == null) skipped else speak(event, text)
        val log = buildLog(event, text.orEmpty(), outcome)
        runCatchingTelemetryLogSave { saveLog(log) }
        onOutcome(outcome)
        if (text != null && outcome == skipped) droppedByPriority = true
    }
    return droppedByPriority
}
