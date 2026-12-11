package kurou.kodriver.feature.speechrecognitionlist

import kurou.kodriver.domain.speechrecognition.model.SpeechCommandGuideGroup

/**
 * 音声タブの一覧の表示状態。選択中のシミュレーターの案内を、カテゴリごとにまとめて持つ。
 * [preReleaseSimulatorId] は正式リリース前のシミュレーターを選択中のとき、その案内を出すための `Simulator.id`。それ以外は null。[showsGt7Ps5PcAudioHint] はデスクトップ版で GT7 を選択している間 true。[highlight] は、直近に読み上げられた依頼の語句を強調するための指示。強調しない間は null。
 */
internal data class SpeechRecognitionListUiState(
    val groups: List<SpeechCommandGuideGroup> = emptyList(),
    val highlight: SpeechPhraseHighlight? = null,
    val preReleaseSimulatorId: String? = null,
    val showsGt7Ps5PcAudioHint: Boolean = false,
)

/**
 * 読み上げに至った依頼の、項目 [itemKey] と決め手になった語句 [phrase] を強調する指示。
 * 同じ語句を続けて言っても強調をやり直せるよう、読み上げのたびに [sequence] を増やす。
 */
internal data class SpeechPhraseHighlight(
    val itemKey: String,
    val phrase: String,
    val sequence: Int,
)
