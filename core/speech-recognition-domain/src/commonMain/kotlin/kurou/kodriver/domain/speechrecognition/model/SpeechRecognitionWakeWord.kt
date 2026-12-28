package kurou.kodriver.domain.speechrecognition.model

/**
 * ウェイクワード。「ドライバー」単独では会話中の語（クラブのドライバーなど）でも反応するため、「コ」「この」が付いた
 * 「コドライバー」「このドライバー」だけを検出する。認識モデル(vosk-model-small-ja)の語彙にはこれらが1語として無く、
 * 空白は認識結果の側で除去されるので、空白を除いた形で持つ。「ドライバー」の表記ゆれ(「ドライバ」「ドライヴァー」)も含める。
 */
internal val SPEECH_RECOGNITION_WAKE_WORDS: List<String> =
    listOf("コ", "この").flatMap { prefix ->
        listOf("ドライバー", "ドライバ", "ドライヴァー").map { prefix + it }
    }

/**
 * ウェイクワード待ちの文法に渡す、語彙の語を空白で区切った句。「コドライバー」「このドライバー」はモデルの語彙に
 * 1語として無いため、語彙にある「コ」「この」と「ドライバー」（の表記ゆれ）に分けて渡す。単独の「ドライバー」は渡さない。
 */
public val SPEECH_RECOGNITION_WAKE_WORD_GRAMMAR_PHRASES: List<String> =
    listOf("コ", "この").flatMap { prefix ->
        listOf("ドライバー", "ドライバ", "ドライヴァー").map { "$prefix $it" }
    }

/** 認識結果の候補のどれかにウェイクワードが含まれるか。 */
public fun containsSpeechRecognitionWakeWord(candidates: List<String>): Boolean =
    candidates.any { candidate -> SPEECH_RECOGNITION_WAKE_WORDS.any { candidate.contains(it) } }
