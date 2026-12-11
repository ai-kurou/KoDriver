package kurou.kodriver.feature.speechrecognitionlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kurou.kodriver.core.designsystem.shouldShowGt7Ps5PcAudioHint
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutItemSpokenUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.speechrecognition.usecase.ObserveSpeechCommandGuideUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase

private const val STOP_TIMEOUT_MS = 5_000L

/** 強調の指示を出してから取り下げるまでの時間。点滅（3回で約1.8秒）が終わるのに十分な長さにする。 */
internal const val HIGHLIGHT_DURATION_MS = 2_000L

/**
 * 選択中のシミュレーターの「読み上げ項目と語句」の案内を観測し、一覧の表示状態にする。
 * 音声認識の語句で依頼され、実際に読み上げられた項目があれば、その語句の強調を指示する。
 * 一覧を表示していない間は購読しないため、別の画面を表示している間の読み上げでは何も起きない。
 * 指示は点滅が終わる頃に取り下げ、カードをスクロールで出し入れしたり、タブへ素早く戻ったりしても点滅とスクロールが再発しないようにする。
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class SpeechRecognitionListViewModel(
    observeSpeechCommandGuide: ObserveSpeechCommandGuideUseCase,
    observeItemSpoken: ObserveManualReadoutItemSpokenUseCase,
    observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
) : ViewModel() {
    private val highlights =
        observeItemSpoken()
            .filter { it.matchedPhrase != null }
            .scan<_, SpeechPhraseHighlight?>(null) { previous, request ->
                SpeechPhraseHighlight(
                    itemKey = request.itemKey,
                    phrase = requireNotNull(request.matchedPhrase),
                    sequence = (previous?.sequence ?: 0) + 1,
                )
            }.transformLatest { highlight ->
                emit(highlight)
                if (highlight != null) {
                    delay(HIGHLIGHT_DURATION_MS)
                    emit(null)
                }
            }

    val uiState =
        combine(observeSpeechCommandGuide(), highlights, observeSelectedSimulator()) { groups, highlight, simulator ->
            SpeechRecognitionListUiState(
                groups = groups,
                highlight = highlight,
                preReleaseSimulatorId = simulator.takeIf { it.isPreRelease }?.id,
                showsGt7Ps5PcAudioHint = shouldShowGt7Ps5PcAudioHint(simulator.id),
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS, replayExpirationMillis = 0),
            SpeechRecognitionListUiState(),
        )
}
