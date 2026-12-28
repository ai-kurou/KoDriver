package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.core.designsystem.KoDriverModalBottomSheet
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.domain.model.LapEstimateNote
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.domain.model.ManualReadoutItemDefinition
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.Res
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_brake
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_distance
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_engine
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_force_feedback
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_fuel
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_incident
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_time
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_tyre
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_category_virtual_energy
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_lap_estimate_after_launch
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_lap_estimate_excluding_pit
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_picker_remaining
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_picker_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private fun ManualReadoutItemCategory.icon(): SymbolIcon =
    when (this) {
        ManualReadoutItemCategory.VIRTUAL_ENERGY -> MaterialSymbols.BOLT
        ManualReadoutItemCategory.FUEL -> MaterialSymbols.LOCAL_GAS_STATION
        ManualReadoutItemCategory.TYRE -> MaterialSymbols.DONUT_LARGE
        ManualReadoutItemCategory.BRAKE -> MaterialSymbols.ALBUM
        ManualReadoutItemCategory.TIME -> MaterialSymbols.TIMER
        ManualReadoutItemCategory.DISTANCE -> MaterialSymbols.STRAIGHTEN
        ManualReadoutItemCategory.FORCE_FEEDBACK -> MaterialSymbols.VIBRATION
        ManualReadoutItemCategory.ENGINE -> MaterialSymbols.CAR_REPAIR
        ManualReadoutItemCategory.INCIDENT -> MaterialSymbols.REPORT
    }

internal fun ManualReadoutItemCategory.label(): StringResource =
    when (this) {
        ManualReadoutItemCategory.VIRTUAL_ENERGY -> Res.string.manual_readout_category_virtual_energy
        ManualReadoutItemCategory.FUEL -> Res.string.manual_readout_category_fuel
        ManualReadoutItemCategory.TYRE -> Res.string.manual_readout_category_tyre
        ManualReadoutItemCategory.BRAKE -> Res.string.manual_readout_category_brake
        ManualReadoutItemCategory.TIME -> Res.string.manual_readout_category_time
        ManualReadoutItemCategory.DISTANCE -> Res.string.manual_readout_category_distance
        ManualReadoutItemCategory.FORCE_FEEDBACK -> Res.string.manual_readout_category_force_feedback
        ManualReadoutItemCategory.ENGINE -> Res.string.manual_readout_category_engine
        ManualReadoutItemCategory.INCIDENT -> Res.string.manual_readout_category_incident
    }

private fun manualReadoutItemDefinition(itemKey: String): ManualReadoutItemDefinition? =
    manualReadoutItemDefinitions.values.firstNotNullOfOrNull { it[itemKey] }

// 追加候補は1セット3件上限の項目一覧のため、ImmutableList化のコストに見合わない。
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("UnstableCollections")
@Composable
internal fun ManualReadoutItemPickerSheet(
    itemKeys: List<String>,
    selectedCount: Int,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    KoDriverModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState =
            rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            ),
        sheetMaxWidth = 560.dp,
    ) {
        ManualReadoutItemPickerSheetContent(itemKeys, selectedCount, onSelect)
    }
}

// 追加候補は1セット3件上限の項目一覧のため、ImmutableList化のコストに見合わない。
@Suppress("UnstableCollections")
@Composable
internal fun ManualReadoutItemPickerSheetContent(
    itemKeys: List<String>,
    selectedCount: Int,
    onSelect: (String) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = KoDriverSpacing.large),
    ) {
        ManualReadoutPickerHeader(selectedCount)
        val categories =
            itemKeys
                .mapNotNull { key ->
                    manualReadoutItemDefinition(key)?.let { it.category to Triple(key, it.name, it.lapEstimateNote) }
                }.groupBy({ it.first }, { it.second })
        categories.forEach { (category, items) ->
            Column(
                modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = KoDriverSpacing.medium),
                    horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                        KoDriverSymbol(
                            icon = category.icon(),
                            contentDescription = null,
                            tint = manualReadoutCategoryColor(category),
                            modifier = Modifier.padding(KoDriverSpacing.small),
                        )
                    }
                    Text(
                        stringResource(category.label()),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        items.size.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column {
                        items.forEachIndexed { index, (key, name, note) ->
                            if (index > 0) HorizontalDivider()
                            ListItem(
                                content = { Text(name) },
                                supportingContent =
                                    note?.let { lapNote ->
                                        {
                                            Text(
                                                lapEstimateNoteText(lapNote),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    },
                                modifier =
                                    Modifier.clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        onSelect(key)
                                    },
                                colors =
                                    ListItemDefaults.colors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    ),
                                trailingContent = {
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                        KoDriverSymbol(
                                            icon = MaterialSymbols.ADD,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(KoDriverSpacing.small),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun lapEstimateNoteText(note: LapEstimateNote): String {
    val afterLaunch = stringResource(Res.string.manual_readout_lap_estimate_after_launch)
    val excludingPit = stringResource(Res.string.manual_readout_lap_estimate_excluding_pit)
    return when (note) {
        LapEstimateNote.AFTER_LAUNCH -> afterLaunch
        LapEstimateNote.AFTER_LAUNCH_EXCLUDING_PIT -> afterLaunch + excludingPit
    }
}

@Composable
private fun ManualReadoutPickerHeader(selectedCount: Int) {
    Column(
        modifier = Modifier.padding(horizontal = KoDriverSpacing.large, vertical = KoDriverSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
    ) {
        Text(
            stringResource(Res.string.manual_readout_picker_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            stringResource(Res.string.manual_readout_picker_remaining, MANUAL_READOUT_SET_ITEM_MAX - selectedCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall)) {
            repeat(MANUAL_READOUT_SET_ITEM_MAX) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(KoDriverSpacing.extraSmall)
                        .background(
                            if (index < selectedCount) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            MaterialTheme.shapes.extraSmall,
                        ),
                )
            }
        }
    }
}
