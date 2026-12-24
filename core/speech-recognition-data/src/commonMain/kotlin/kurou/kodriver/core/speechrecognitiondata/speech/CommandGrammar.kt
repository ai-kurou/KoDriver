package kurou.kodriver.core.speechrecognitiondata.speech

import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry

/** モデルの語彙ファイル（`graph/words.txt`）のモデルディレクトリからの相対パス。各行は「語 ID」。 */
internal const val VOSK_WORDS_FILE_PATH = "graph/words.txt"

/**
 * コマンド待ちの認識器に渡す文法の構築結果。
 * [json] は語彙を語句に絞るVoskの文法で、語彙で表せる語句が1つも無いときは null（語彙を絞らない）。
 * [skippedPhrases] はモデルの語彙で表せず、文法から外した語句。
 */
internal data class CommandGrammar(
    val json: String?,
    val skippedPhrases: List<String>,
)

/** 登録済みの全シミュレーターの手動読み上げの語句（重複なし）。音声認識の照合と同じ定義。 */
internal fun registeredCommandPhrases(): List<String> =
    ReadoutItemKeyRegistry.manualReadoutSpecs
        .flatMap { (_, spec) -> spec.itemPhrases.values.flatten() }
        .distinct()

/**
 * コマンド待ちの認識器に渡す文法のJSONを、登録済みの語句と [wordsFileLines] から作る。
 * 手動読み上げの項目（[ReadoutItemKeyRegistry.manualReadoutSpecs] の各 `itemPhrases` のエントリ）のうち、語句がすべて文法から外れて音声で呼べなくなったものがあれば、その項目を1回の呼び出しで [captureError] に記録する。一部の語句だけ外れた項目（カタカナ等の別の言い方が残る項目）は記録しない。
 * 絞れる語句が無いときは null（語彙を絞らない）。
 */
internal fun commandGrammarJson(wordsFileLines: Sequence<String>): String? {
    val grammar = commandGrammar(registeredCommandPhrases(), wordsFileLines)
    val unreachable = unreachableManualReadoutItems(grammar.skippedPhrases.toSet())
    if (unreachable.isNotEmpty()) {
        val message = "音声で呼べない手動読み上げ項目があります（語句がすべてモデルの語彙で表せず文法から外れました）: ${unreachable.joinToString("、")}"
        captureError(IllegalStateException(message))
    }
    return grammar.json
}

/**
 * [skippedPhrases]（文法から外れた語句。空白除去済み）によって語句がすべて外れた手動読み上げの項目を、
 * 「シミュレーターID 項目キー（語句: ...）」の説明の一覧で返す。空の語句は無視し、語句が1つも無い項目は対象外にする。
 */
private fun unreachableManualReadoutItems(skippedPhrases: Set<String>): List<String> =
    ReadoutItemKeyRegistry.manualReadoutSpecs.flatMap { (simulatorId, spec) ->
        spec.itemPhrases.mapNotNull { (itemKey, phrases) ->
            val compacted = phrases.map { phrase -> phrase.filterNot { it.isWhitespace() } }.filter { it.isNotEmpty() }
            if (compacted.isNotEmpty() && compacted.all { it in skippedPhrases }) {
                "$simulatorId $itemKey（語句: ${compacted.joinToString("、")}）"
            } else {
                null
            }
        }
    }

/**
 * [phrases] を、[wordsFileLines]（`graph/words.txt` の各行）の語彙の語へ分け、語彙を絞る文法にする。
 * 語彙に無い語はVoskに無視され、その語句が認識されなくなるため、語彙の語に分けられない語句は文法から外して [CommandGrammar.skippedPhrases] に返す。
 */
internal fun commandGrammar(
    phrases: List<String>,
    wordsFileLines: Sequence<String>,
): CommandGrammar {
    val compacted = phrases.map { phrase -> phrase.filterNot { it.isWhitespace() } }.filter { it.isNotEmpty() }
    val candidates = compacted.flatMapTo(mutableSetOf()) { it.substrings() }
    val vocabulary =
        wordsFileLines
            .map { it.substringBefore(' ') }
            .filterTo(mutableSetOf()) { it in candidates }
    val segmented = compacted.distinct().associateWith { segmentIntoVocabulary(it, vocabulary) }
    val entries = segmented.values.filterNotNull().distinct()
    val json =
        if (entries.isEmpty()) {
            null
        } else {
            (entries + VOSK_UNKNOWN_WORD).joinToString(separator = ",", prefix = "[", postfix = "]") { "\"$it\"" }
        }
    return CommandGrammar(json, segmented.filterValues { it == null }.keys.toList())
}

/** [phrase] を [vocabulary] の語の最少個数に分け、空白で区切って返す。分けられなければ null。 */
internal fun segmentIntoVocabulary(
    phrase: String,
    vocabulary: Set<String>,
): String? {
    val counts = IntArray(phrase.length + 1) { UNREACHABLE }
    val starts = IntArray(phrase.length + 1)
    counts[0] = 0
    for (end in 1..phrase.length) {
        for (start in 0 until end) {
            val reachable = counts[start] != UNREACHABLE && counts[start] + 1 < counts[end]
            if (reachable && phrase.substring(start, end) in vocabulary) {
                counts[end] = counts[start] + 1
                starts[end] = start
            }
        }
    }
    if (counts[phrase.length] == UNREACHABLE) return null
    val words = ArrayDeque<String>()
    var end = phrase.length
    while (end > 0) {
        words.addFirst(phrase.substring(starts[end], end))
        end = starts[end]
    }
    return words.joinToString(" ")
}

private fun String.substrings(): List<String> =
    indices.flatMap { start -> (start + 1..length).map { end -> substring(start, end) } }

private const val UNREACHABLE = Int.MAX_VALUE
