package kurou.kodriver.feature.otherloglist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kurou.kodriver.core.designsystem.KoDriverHintRow
import kurou.kodriver.core.designsystem.KoDriverHintSheetRow
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.feature.otherloglist.generated.resources.Res
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_hint_help_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_hint_label
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_interrupted_hint_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_interrupted_title
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_queued_hint_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_queued_title
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_skipped_hint_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_skipped_title
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_spoken_hint_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_spoken_title
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_auto_hint_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_auto_title
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_manual_hint_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_manual_title
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_voice_hint_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_voice_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TelemetryLogNarrationOutcomeHintRow(modifier: Modifier = Modifier) {
    KoDriverHintRow(
        label = stringResource(Res.string.telemetry_log_narration_hint_label),
        helpContentDescription = stringResource(Res.string.telemetry_log_narration_hint_help_description),
        modifier = modifier,
    ) {
        TelemetryLogNarrationOutcomeHintSheetContent()
    }
}

@Composable
internal fun TelemetryLogNarrationOutcomeHintSheetContent(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KoDriverSpacing.large)
                .padding(bottom = KoDriverSpacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
    ) {
        KoDriverHintSheetRow(
            icon = narrationOutcomeIcon(NarrationOutcome.QUEUED),
            title = stringResource(Res.string.telemetry_log_narration_queued_title),
            description = stringResource(Res.string.telemetry_log_narration_queued_hint_description),
        )
        KoDriverHintSheetRow(
            icon = narrationOutcomeIcon(NarrationOutcome.SPOKEN),
            title = stringResource(Res.string.telemetry_log_narration_spoken_title),
            description = stringResource(Res.string.telemetry_log_narration_spoken_hint_description),
        )
        KoDriverHintSheetRow(
            icon = narrationOutcomeIcon(NarrationOutcome.INTERRUPTED),
            title = stringResource(Res.string.telemetry_log_narration_interrupted_title),
            description = stringResource(Res.string.telemetry_log_narration_interrupted_hint_description),
        )
        KoDriverHintSheetRow(
            icon = narrationOutcomeIcon(NarrationOutcome.SKIPPED),
            title = stringResource(Res.string.telemetry_log_narration_skipped_title),
            description = stringResource(Res.string.telemetry_log_narration_skipped_hint_description),
        )
        KoDriverHintSheetRow(
            icon = narrationSourceIcon(NarrationSource.AUTO),
            title = stringResource(Res.string.telemetry_log_source_auto_title),
            description = stringResource(Res.string.telemetry_log_source_auto_hint_description),
        )
        KoDriverHintSheetRow(
            icon = narrationSourceIcon(NarrationSource.MANUAL),
            title = stringResource(Res.string.telemetry_log_source_manual_title),
            description = stringResource(Res.string.telemetry_log_source_manual_hint_description),
        )
        KoDriverHintSheetRow(
            icon = narrationSourceIcon(NarrationSource.VOICE),
            title = stringResource(Res.string.telemetry_log_source_voice_title),
            description = stringResource(Res.string.telemetry_log_source_voice_hint_description),
        )
    }
}
