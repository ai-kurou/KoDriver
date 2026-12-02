package kurou.kodriver.core.speechrecognitiondata.speech

import kurou.kodriver.domain.microphone.model.MICROPHONE_SAMPLE_RATE_HZ
import org.vosk.LibVosk
import org.vosk.LogLevel
import org.vosk.Model
import org.vosk.Recognizer
import java.io.File

/**
 * Vosk（オフライン音声認識）で [SpeechTranscriber] を作る。日本語モデルは [modelDirectory] に展開しておく。
 *
 * ネイティブライブラリの準備とモデルの読み込みは、テストでネイティブを使わずに済むよう
 * [prepareNative]・[openModel] として差し替えられる。
 */
internal class VoskSpeechTranscriberFactory(
    private val modelDirectory: File,
    private val prepareNative: () -> Unit = ::prepareVosk,
    private val openModel: (String) -> VoskModelPort = ::VoskModelAdapter,
    private val loadCommandGrammar: () -> String? = { loadCommandGrammar(modelDirectory) },
) : SpeechTranscriberFactory {
    override fun isAvailable(): Boolean = modelDirectory.isDirectory

    override fun create(): SpeechTranscriber {
        prepareNative()
        val model = openModel(modelDirectory.absolutePath)
        var commandRecognizer: VoskRecognizerPort? = null
        var wakeWordRecognizer: VoskRecognizerPort? = null
        return try {
            commandRecognizer = model.createRecognizer(grammar = loadCommandGrammar())
            wakeWordRecognizer = model.createRecognizer(grammar = wakeWordGrammar())
            ModeSwitchingTranscriber(commandRecognizer, wakeWordRecognizer, model::close)
        } catch (e: Exception) {
            // 呼び出し側は閉じる対象を受け取れないため、作成済みのネイティブ資源はここで解放する
            wakeWordRecognizer?.close()
            commandRecognizer?.close()
            model.close()
            throw e
        }
    }
}

/** [modelDirectory] の語彙ファイルからコマンド待ちの文法を作る。語彙ファイルが無い・絞れる語句が無いときは null。 */
internal fun loadCommandGrammar(modelDirectory: File): String? =
    File(modelDirectory, VOSK_WORDS_FILE_PATH).takeIf { it.isFile }?.useLines(Charsets.UTF_8) { commandGrammarJson(it) }

/** Vosk の [Model] を [VoskModelPort] として扱う。認識器は [grammar] があれば限定文法で作る。 */
internal interface VoskModelPort : AutoCloseable {
    fun createRecognizer(grammar: String?): VoskRecognizerPort
}

/** Vosk の [Model] を読み込む本番用の [VoskModelPort]。ネイティブを呼ぶため単体テストの対象外。 */
internal class VoskModelAdapter(
    path: String,
) : VoskModelPort {
    private val model = Model(path)

    override fun createRecognizer(grammar: String?): VoskRecognizerPort {
        val rate = MICROPHONE_SAMPLE_RATE_HZ.toFloat()
        return VoskRecognizerAdapter(
            if (grammar == null) Recognizer(model, rate) else Recognizer(model, rate, grammar),
        )
    }

    override fun close() = model.close()
}

/** Voskのネイティブライブラリを使う前の準備（文字コードとログレベル）。 */
internal fun prepareVosk() {
    useUtf8ForVoskStrings()
    LibVosk.setLogLevel(LogLevel.WARNINGS)
}

/** JNAが文字列の変換に使う文字コードを指定するシステムプロパティ名。 */
internal const val JNA_ENCODING_PROPERTY = "jna.encoding"

/**
 * Voskは認識結果のJSONをUTF-8で返すが、JNAは既定でOSの文字コード（Windowsの日本語環境ではMS932）で読むため、
 * 日本語が文字化けして語句に一致しなくなる。Voskのライブラリを読み込む前にUTF-8を指定する。
 */
internal fun useUtf8ForVoskStrings() {
    System.setProperty(JNA_ENCODING_PROPERTY, "UTF-8")
}

/** Vosk の [Recognizer] を [VoskRecognizerPort] として扱う薄いアダプター。 */
internal class VoskRecognizerAdapter(
    private val recognizer: Recognizer,
) : VoskRecognizerPort {
    override fun setMaxAlternatives(count: Int) = recognizer.setMaxAlternatives(count)

    override fun acceptWaveForm(
        pcm: ByteArray,
        size: Int,
    ): Boolean = recognizer.acceptWaveForm(pcm, size)

    override fun result(): String = recognizer.result

    override fun partialResult(): String = recognizer.partialResult

    override fun reset() = recognizer.reset()

    override fun close() = recognizer.close()
}
