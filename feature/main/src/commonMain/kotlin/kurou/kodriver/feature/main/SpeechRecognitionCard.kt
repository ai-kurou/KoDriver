package kurou.kodriver.feature.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.KoDriverCollapsibleVisibility
import kurou.kodriver.core.designsystem.KoDriverPhraseChip
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.domain.util.SPEECH_RECOGNITION_CORRECTIONS
import kurou.kodriver.feature.main.generated.resources.Res
import kurou.kodriver.feature.main.generated.resources.speech_recognition_corrections_info_description
import kurou.kodriver.feature.main.generated.resources.speech_recognition_level_description
import kurou.kodriver.feature.main.generated.resources.speech_recognition_start_hint
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_command_waiting
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_listening
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_microphone_unavailable
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_no_signal
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_permission_denied
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_recognition_failed
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_starting
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_stopped
import kurou.kodriver.feature.main.generated.resources.speech_recognition_status_unavailable
import kurou.kodriver.feature.main.generated.resources.speech_recognition_title
import kurou.kodriver.feature.main.generated.resources.speech_recognition_unknown_word
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** 認識途中の文字列と履歴を表示する領域の最大の高さ。超えた分はスクロールする。 */
private val HISTORY_MAX_HEIGHT = 120.dp

/** 認識履歴の新しい行の出現アニメーション時間(ミリ秒)。フェードと縦方向の展開で別々に指定する。 */
private const val RECOGNIZED_ROW_FADE_MILLIS = 180
private const val HISTORY_ENTER_MILLIS = 300
private const val HISTORY_EXIT_MILLIS = 200
private const val RECOGNIZED_ROW_EXPAND_MILLIS = 220

/** 入力音量ゲージの高さ。 */
private val LEVEL_GAUGE_HEIGHT = 12.dp

/** 入力音量ゲージの値変化を滑らかに見せるためのアニメーション時間(ミリ秒)。 */
private const val MIC_TINT_ANIMATION_MILLIS = 200
private const val LEVEL_ANIMATION_MILLIS = 100

/** 閾値の線の太さと、バーの上下へはみ出す長さ。 */
private val LEVEL_THRESHOLD_LINE_WIDTH = 2.dp
private val LEVEL_THRESHOLD_LINE_OVERHANG = 3.dp

/**
 * 音声タブの一覧に置く、音声認識の状態カード。聞き取りの状態・入力デバイス選択（デスクトップのみ）・入力音量・認識結果を並べる。
 * 有効/無効の切り替えは右下のチップ（[SpeechRecognitionChip]）のタップで行うため、このカードにはスイッチを置かない。
 * 停止中は、ヘッダーの状態の下に右下のチップで聞き取りを始める案内を出す。
 */
@Composable
internal fun SpeechRecognitionCard(
    uiState: SpeechRecognitionUiState,
    onDeviceMenuOpen: () -> Unit,
    onDeviceSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    corrections: List<Pair<String, String>> = SPEECH_RECOGNITION_CORRECTIONS,
) {
    val levelDescription = stringResource(Res.string.speech_recognition_level_description)
    var showCorrections by rememberSaveable { mutableStateOf(false) }
    if (showCorrections) {
        SpeechRecognitionCorrectionsDialog(corrections = corrections, onDismiss = { showCorrections = false })
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        SpeechRecognitionCardContent(
            uiState = uiState,
            levelDescription = levelDescription,
            onDeviceMenuOpen = onDeviceMenuOpen,
            onDeviceSelected = onDeviceSelected,
            onInfoClick = { showCorrections = true },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeechRecognitionCardContent(
    uiState: SpeechRecognitionUiState,
    levelDescription: String,
    onDeviceMenuOpen: () -> Unit,
    onDeviceSelected: (String) -> Unit,
    onInfoClick: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(KoDriverSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
    ) {
        SpeechRecognitionCardHeader(uiState, onInfoClick)
        // 入力デバイスを選べるのはデスクトップだけ。Android では一覧が空のままなので表示しない
        val showDevices = uiState.devices.isNotEmpty() && uiState.deviceName != null
        var lastDevices by remember { mutableStateOf(uiState.devices) }
        var lastDeviceName by remember { mutableStateOf(uiState.deviceName) }
        if (showDevices) {
            lastDevices = uiState.devices
            lastDeviceName = uiState.deviceName
        }
        KoDriverCollapsibleVisibility(visible = showDevices) {
            lastDeviceName?.let { deviceName ->
                AudioInputDeviceDropdown(
                    devices = lastDevices,
                    selected = deviceName,
                    onMenuOpen = onDeviceMenuOpen,
                    onSelected = onDeviceSelected,
                )
            }
        }
        // 退場アニメーション中もゲージが消えないよう、最後の音量を保持する
        var lastLevel by remember { mutableStateOf(uiState.level) }
        if (uiState.level != null) {
            lastLevel = uiState.level
        }
        KoDriverCollapsibleVisibility(visible = uiState.level != null) {
            lastLevel?.let { level ->
                val animatedLevel by animateFloatAsState(
                    targetValue = level,
                    animationSpec = tween(durationMillis = LEVEL_ANIMATION_MILLIS),
                )
                LevelGauge(
                    level = animatedLevel,
                    cutThreshold = uiState.effectiveCutThreshold,
                    modifier = Modifier.semantics { contentDescription = levelDescription },
                )
            }
        }
        val hasHistory = uiState.partialText.isNotEmpty() || uiState.recognized.isNotEmpty()
        // 退場アニメーション中も中身が空にならないよう、消える直前の内容のまま表示する
        CapturedAnimatedVisibility(
            visible = hasHistory,
            enter = fadeIn(tween(HISTORY_ENTER_MILLIS)) + expandVertically(tween(HISTORY_ENTER_MILLIS)),
            exit = fadeOut(tween(HISTORY_EXIT_MILLIS)) + shrinkVertically(tween(HISTORY_EXIT_MILLIS)),
        ) {
            SpeechRecognitionHistory(partialText = uiState.partialText, recognized = uiState.recognized)
        }
    }
}

/** カードの先頭行。マイク・タイトル・状態に加え、右端に補正の説明を開く小さな ⓘ を置く。 */
@Composable
private fun SpeechRecognitionCardHeader(
    uiState: SpeechRecognitionUiState,
    onInfoClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
    ) {
        val micTint by animateColorAsState(
            targetValue =
                if (uiState.enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            label = "speechRecognitionMicTint",
            animationSpec = tween(durationMillis = MIC_TINT_ANIMATION_MILLIS),
        )
        Icon(imageVector = Icons.Filled.Mic, contentDescription = null, tint = micTint)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.speech_recognition_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(uiState.status.label()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (uiState.status == SpeechRecognitionStatus.Stopped) {
                Text(
                    text = stringResource(Res.string.speech_recognition_start_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                onInfoClick()
            },
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = stringResource(Res.string.speech_recognition_corrections_info_description),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SpeechRecognitionHistory(
    partialText: String,
    recognized: List<List<String>>,
) {
    // 行の同一性は内容ではなく参照で判定する。同じ内容の発話が続いても別の行として扱う。
    val rowKeys = remember { RecognizedRowKeys(recognized) }
    val keys = rowKeys.update(recognized)
    // 履歴が長くなっても下のセット一覧の領域を奪わないよう、高さを抑えてスクロールさせる。
    Column(
        modifier =
            Modifier
                .heightIn(max = HISTORY_MAX_HEIGHT)
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
    ) {
        val unknownWord = stringResource(Res.string.speech_recognition_unknown_word)
        if (partialText.isNotEmpty()) {
            Text(
                text = partialText.replace(VOSK_UNKNOWN_WORD, unknownWord),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        recognized.forEachIndexed { index, candidates ->
            val rowKey = keys[index]
            key(rowKey) {
                RecognizedRowEntry(animate = rowKey !in rowKeys.initialKeys) {
                    // 1行が1回の発話。候補はチップで並べ、幅を超える分は折り返す
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
                        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
                    ) {
                        candidates.forEach {
                            KoDriverPhraseChip(
                                text = it.replace(VOSK_UNKNOWN_WORD, unknownWord),
                                muted = it.contains(VOSK_UNKNOWN_WORD),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 履歴の1行(1回の発話)。履歴欄が表示された時点で既にあった行は動かさず、後から追加された行だけフェードしながら縦に展開する。
 * [animate] が false の行は最初から表示する。
 */
@Composable
private fun RecognizedRowEntry(
    animate: Boolean,
    content: @Composable () -> Unit,
) {
    val visibleState = remember { MutableTransitionState(!animate).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = visibleState,
        enter =
            fadeIn(tween(RECOGNIZED_ROW_FADE_MILLIS)) +
                expandVertically(tween(RECOGNIZED_ROW_EXPAND_MILLIS), expandFrom = Alignment.Top),
    ) {
        content()
    }
}

/**
 * 認識履歴の行に安定したキーを割り当てる。ViewModel は既存の行の要素を参照のまま並べ替えずに足し引きするため、
 * 同じ参照の行は前回と同じキーを引き継ぎ、新しい参照の行だけ新しいキーを得る。同じ参照が複数あっても出現ごとに別のキーにする。
 */
private class RecognizedRowKeys(
    initial: List<List<String>>,
) {
    private var rows: List<Pair<Long, List<String>>> =
        initial.mapIndexed { index, candidates -> index.toLong() to candidates }
    private var nextKey = initial.size.toLong()

    /** 履歴欄の初回表示時点で既にあった行のキー。ここに無いキーの行は後から追加されたものとしてアニメーションする。 */
    val initialKeys: Set<Long> = rows.map { it.first }.toSet()

    /** [recognized] の各行に対応するキーを返し、次回の照合に備えて保持する。 */
    fun update(recognized: List<List<String>>): List<Long> {
        val unused = rows.toMutableList()
        val keys =
            recognized.map { candidates ->
                val index = unused.indexOfFirst { it.second === candidates }
                if (index >= 0) unused.removeAt(index).first else nextKey++
            }
        rows = keys.zip(recognized)
        return keys
    }
}

/** Voskが語彙に無い音を表す記号。そのまま見せると分かりにくいため、表示時に置き換える。 */
private const val VOSK_UNKNOWN_WORD = "[unk]"

internal fun SpeechRecognitionStatus.label(): StringResource =
    when (this) {
        SpeechRecognitionStatus.Stopped -> Res.string.speech_recognition_status_stopped
        SpeechRecognitionStatus.Starting -> Res.string.speech_recognition_status_starting
        SpeechRecognitionStatus.Listening -> Res.string.speech_recognition_status_listening
        SpeechRecognitionStatus.CommandWaiting -> Res.string.speech_recognition_status_command_waiting
        SpeechRecognitionStatus.PermissionDenied -> Res.string.speech_recognition_status_permission_denied
        SpeechRecognitionStatus.Unavailable -> Res.string.speech_recognition_status_unavailable
        SpeechRecognitionStatus.MicrophoneUnavailable -> Res.string.speech_recognition_status_microphone_unavailable
        SpeechRecognitionStatus.NoSignal -> Res.string.speech_recognition_status_no_signal
        SpeechRecognitionStatus.RecognitionFailed -> Res.string.speech_recognition_status_recognition_failed
    }

/** 音量が「小さい音をカット」の閾値以上で、認識に使われるか。閾値が 0 のときは常に使われる。 */
internal fun isLevelUsed(
    level: Float,
    cutThreshold: Float,
): Boolean = level >= cutThreshold

/**
 * 入力音量のバー。閾値以上は主色（認識に使われる）、閾値未満は控えめな色（カットされる）で描き、閾値の位置に縦線を引く。
 * 閾値が 0 のときは線を引かない。
 */
@Composable
private fun LevelGauge(
    level: Float,
    cutThreshold: Float,
    modifier: Modifier = Modifier,
) {
    val barColor =
        if (isLevelUsed(level, cutThreshold)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val lineColor = MaterialTheme.colorScheme.onSurface
    Box(modifier = modifier.fillMaxWidth().height(LEVEL_GAUGE_HEIGHT)) {
        LinearProgressIndicator(progress = { level }, modifier = Modifier.fillMaxSize(), color = barColor)
        if (cutThreshold > 0f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = size.width * cutThreshold.coerceIn(0f, 1f)
                drawLine(
                    color = lineColor,
                    start = Offset(x, -LEVEL_THRESHOLD_LINE_OVERHANG.toPx()),
                    end = Offset(x, size.height + LEVEL_THRESHOLD_LINE_OVERHANG.toPx()),
                    strokeWidth = LEVEL_THRESHOLD_LINE_WIDTH.toPx(),
                )
            }
        }
    }
}
