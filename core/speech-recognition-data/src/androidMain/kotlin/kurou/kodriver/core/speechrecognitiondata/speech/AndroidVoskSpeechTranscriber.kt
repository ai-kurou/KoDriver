package kurou.kodriver.core.speechrecognitiondata.speech

import android.content.Context
import android.content.res.AssetManager
import kurou.kodriver.domain.microphone.model.MICROPHONE_SAMPLE_RATE_HZ
import org.vosk.LibVosk
import org.vosk.LogLevel
import org.vosk.Model
import org.vosk.Recognizer
import java.io.File

/** アプリに同梱した日本語モデルの assets 内のディレクトリ名。 */
internal const val VOSK_MODEL_ASSET_DIRECTORY = "vosk-model-ja"

/** Vosk の `Model` を閉じる窓口。 */
internal interface VoskModelPort : AutoCloseable

/** Vosk のネイティブ呼び出し（`LibVosk`・`Model`・`Recognizer`）を包む窓口。ホストJVMではネイティブを読めないため、フェイクに差し替えて検証する。 */
internal interface VoskEngine {
    /** [path] のモデルを開く。 */
    fun openModel(path: String): VoskModelPort

    /** [model] から認識器を作る。[grammar] が null のときは語彙を絞らない。 */
    fun createRecognizer(
        model: VoskModelPort,
        grammar: String?,
    ): VoskRecognizerPort
}

private class NativeVoskModel(
    val model: Model,
) : VoskModelPort {
    override fun close() = model.close()
}

/** ネイティブの Vosk を呼ぶだけの薄いアダプターのため、ユニットテストの対象にしない。 */
internal class NativeVoskEngine : VoskEngine {
    override fun openModel(path: String): VoskModelPort {
        LibVosk.setLogLevel(LogLevel.WARNINGS)
        return NativeVoskModel(Model(path))
    }

    override fun createRecognizer(
        model: VoskModelPort,
        grammar: String?,
    ): VoskRecognizerPort {
        val native = (model as NativeVoskModel).model
        val sampleRate = MICROPHONE_SAMPLE_RATE_HZ.toFloat()
        return VoskRecognizerAdapter(
            if (grammar == null) Recognizer(native, sampleRate) else Recognizer(native, sampleRate, grammar),
        )
    }
}

/**
 * assets に同梱した日本語モデルから [SpeechTranscriber] を作る。モデルが同梱されていないビルドでは利用不可になる。
 * Vosk の `Model` は assets を直接読めずディレクトリのパスを要求するため、初回とアプリの更新後に端末の内部ストレージへ展開する
 * （[VoskModelInstaller]。同梱モデルの差し替えが古いモデルのまま残らないよう、アプリの最終更新時刻を version にする）。
 * ネイティブ呼び出しは [VoskEngine] に閉じ込めている。
 */
internal class AndroidVoskSpeechTranscriberFactory(
    private val context: Context,
    private val engine: VoskEngine = NativeVoskEngine(),
) : SpeechTranscriberFactory {
    override fun isAvailable(): Boolean =
        context.assets
            .list(VOSK_MODEL_ASSET_DIRECTORY)
            .orEmpty()
            .isNotEmpty()

    override fun create(): SpeechTranscriber {
        val directory = installModel()
        val model = engine.openModel(directory.absolutePath)
        var commandRecognizer: VoskRecognizerPort? = null
        var wakeWordRecognizer: VoskRecognizerPort? = null
        return try {
            commandRecognizer = engine.createRecognizer(model, loadCommandGrammar(directory))
            wakeWordRecognizer = engine.createRecognizer(model, wakeWordGrammar())
            ModeSwitchingTranscriber(commandRecognizer, wakeWordRecognizer, model::close)
        } catch (e: Exception) {
            // 呼び出し側は閉じる対象を受け取れないため、作成済みのネイティブ資源はここで解放する
            wakeWordRecognizer?.close()
            commandRecognizer?.close()
            model.close()
            throw e
        }
    }

    private fun installModel(): File {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        return VoskModelInstaller(
            target = File(context.filesDir, VOSK_MODEL_ASSET_DIRECTORY),
            version = packageInfo.lastUpdateTime.toString(),
            copyModel = { copyAsset(context.assets, VOSK_MODEL_ASSET_DIRECTORY, it) },
        ).install()
    }
}

/** assets の [path] 以下を [target] へ再帰的にコピーする。子が無ければファイルとして扱う。 */
internal fun copyAsset(
    assets: AssetManager,
    path: String,
    target: File,
) {
    val children = assets.list(path).orEmpty()
    if (children.isEmpty()) {
        assets.open(path).use { input -> target.outputStream().use { output -> input.copyTo(output) } }
    } else {
        target.mkdirs()
        children.forEach { copyAsset(assets, "$path/$it", File(target, it)) }
    }
}

/** [modelDirectory] の語彙ファイルからコマンド待ちの文法を作る。語彙ファイルが無い・絞れる語句が無いときは null。 */
internal fun loadCommandGrammar(modelDirectory: File): String? =
    File(modelDirectory, VOSK_WORDS_FILE_PATH).takeIf { it.isFile }?.useLines(Charsets.UTF_8) { commandGrammarJson(it) }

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
