package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kurou.kodriver.core.designsystem.generated.resources.Res
import kurou.kodriver.core.designsystem.generated.resources.gt7_ps5_pc_audio_hint
import kurou.kodriver.core.designsystem.generated.resources.gt7_ps5_pc_microphone_hint
import org.jetbrains.compose.resources.stringResource

/**
 * [Gt7Ps5PcAudioHint] を表示するかどうか。デスクトップ版で GT7 を選択しているときだけ true。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値。
 */
public fun shouldShowGt7Ps5PcAudioHint(simulatorId: String): Boolean =
    simulatorId == SimulatorUiId.Gt7Ps5.id && isDesktopPlatform()

/**
 * GT7 の読み上げ音声が PS5 ではなく PC から再生されることを伝える案内。自動・手動・音声の各タブの最上部に置く。
 * [showsMicrophoneNote] が true のときは、呼びかけを PC のマイクで認識することも添える（音声タブ用）。
 */
@Composable
public fun Gt7Ps5PcAudioHint(
    modifier: Modifier = Modifier,
    showsMicrophoneNote: Boolean = false,
) {
    Column(modifier = modifier.padding(bottom = KoDriverSpacing.medium)) {
        Text(
            text = stringResource(Res.string.gt7_ps5_pc_audio_hint),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.error,
        )
        if (showsMicrophoneNote) {
            Text(
                text = stringResource(Res.string.gt7_ps5_pc_microphone_hint),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
