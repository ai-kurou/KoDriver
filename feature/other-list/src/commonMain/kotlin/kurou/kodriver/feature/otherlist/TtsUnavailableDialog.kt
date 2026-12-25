package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kurou.kodriver.core.designsystem.KoDriverAlertDialog
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.feature.otherlist.generated.resources.Res
import kurou.kodriver.feature.otherlist.generated.resources.tts_continue
import kurou.kodriver.feature.otherlist.generated.resources.tts_engine_action
import kurou.kodriver.feature.otherlist.generated.resources.tts_engine_body
import kurou.kodriver.feature.otherlist.generated.resources.tts_engine_title
import kurou.kodriver.feature.otherlist.generated.resources.tts_language_action
import kurou.kodriver.feature.otherlist.generated.resources.tts_language_body
import kurou.kodriver.feature.otherlist.generated.resources.tts_language_title
import kurou.kodriver.feature.otherlist.generated.resources.tts_windows_action
import kurou.kodriver.feature.otherlist.generated.resources.tts_windows_body
import kurou.kodriver.feature.otherlist.generated.resources.tts_windows_restart
import kurou.kodriver.feature.otherlist.generated.resources.tts_windows_title
import org.jetbrains.compose.resources.stringResource

/** TTSが利用できない理由と対処方法を案内する。 */
@Composable
public fun TtsUnavailableDialog(
    reason: TtsUnavailableGuidance,
    onPrimaryClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val (title, body, action) =
        when (reason) {
            TtsUnavailableGuidance.EngineMissing -> {
                Triple(Res.string.tts_engine_title, Res.string.tts_engine_body, Res.string.tts_engine_action)
            }

            TtsUnavailableGuidance.LanguageDataMissing -> {
                Triple(Res.string.tts_language_title, Res.string.tts_language_body, Res.string.tts_language_action)
            }

            TtsUnavailableGuidance.WindowsSpeechUnavailable -> {
                Triple(Res.string.tts_windows_title, Res.string.tts_windows_body, Res.string.tts_windows_action)
            }
        }
    KoDriverAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(title), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
            ) {
                Text(stringResource(body), style = MaterialTheme.typography.bodyMedium)
                if (reason == TtsUnavailableGuidance.WindowsSpeechUnavailable) {
                    Text(stringResource(Res.string.tts_windows_restart), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                onPrimaryClick()
            }) { Text(stringResource(action)) }
        },
        dismissButton = {
            TextButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                onDismiss()
            }) { Text(stringResource(Res.string.tts_continue)) }
        },
    )
}
