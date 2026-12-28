package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneLabeledTextField
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.KoDriverCollapsibleVisibility
import kurou.kodriver.core.designsystem.KoDriverDestructiveConfirmDialog
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.rememberPendingText
import kurou.kodriver.core.designsystem.rememberTextInsertState
import kurou.kodriver.domain.manualreadout.util.isManualReadoutHotkeySupported
import kurou.kodriver.domain.model.ManualReadoutHotkeyModifiers
import kurou.kodriver.domain.model.ManualReadoutValueKind
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.Res
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_cancel
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_car_gap_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_car_gap_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_celsius_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_class_car_gap_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_class_car_gap_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_delete
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_delete_body
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_delete_confirm
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_delete_title
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_distance_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_distance_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_engine_warnings_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_engine_warnings_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_ffb_output_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_fuel_laps_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_kpa_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_laps_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_laptime_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_laptime_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_no_items
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_percent_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_percent_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_points_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_points_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_set_missing
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_set_title
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_text_blank
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_text_label
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_text_reset
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_text_unknown
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_title
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_tyre_wear_laps_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_virtual_energy_laps_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_wheel_celsius_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_wheel_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_wheel_kpa_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_wheel_percent_hint
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val SIMHUB_HOTKEY_SETUP_URL =
    "https://github.com/ai-kurou/KoDriver/blob/main/docs/simhub-hotkey-setup.md"

/** [simulatorId] は app:shared が domain に依存しないための文字列で、未知の値のときは何も表示しない。 */
@Composable
public fun ManualReadoutSetDetailContent(
    simulatorId: String,
    setId: String,
    onDeleted: () -> Unit,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showHotkey: Boolean = isManualReadoutHotkeySupported(),
) {
    val simulator = Simulator.fromId(simulatorId) ?: return
    ManualReadoutSetDetailContent(simulator, setId, onDeleted, canNavigateBack, onBack, modifier, showHotkey)
}

@Composable
internal fun ManualReadoutSetDetailContent(
    simulator: Simulator,
    setId: String,
    onDeleted: () -> Unit,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showHotkey: Boolean = isManualReadoutHotkeySupported(),
    showSimHubGuideLink: Boolean = ReadoutItemKeyRegistry.showsManualReadoutSimHubGuideLink(simulator.id),
) {
    val viewModel: ManualReadoutSetDetailViewModel =
        koinViewModel(key = "${simulator.id}:$setId", parameters = { parametersOf(simulator.id, setId) })
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    val currentOnDeleted by rememberUpdatedState(onDeleted)
    SideEffect(uiState.deleted) {
        if (uiState.deleted) currentOnDeleted()
    }
    ManualReadoutSetDetailPane(
        uiState = uiState,
        onAssignHotkey = viewModel::assignHotkey,
        onSelectModifiers = viewModel::selectHotkeyModifiers,
        onClearHotkey = viewModel::clearHotkey,
        onRetryHotkeyRegistration = viewModel::onRetryHotkeyRegistration,
        showHotkey = showHotkey,
        showSimHubGuideLink = showSimHubGuideLink,
        onAddItem = viewModel::addItem,
        onRemoveItem = viewModel::removeItem,
        onMoveItem = viewModel::moveItem,
        onDelete = viewModel::deleteSet,
        onItemTextChanged = viewModel::updateItemText,
        onNameChanged = viewModel::updateName,
        onPreviewClick = viewModel::onPreviewClicked,
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
internal fun ManualReadoutSetDetailPane(
    uiState: ManualReadoutSetDetailUiState,
    onAddItem: (String) -> Unit,
    onDelete: () -> Unit,
    canNavigateBack: Boolean = true,
    onBack: () -> Unit = {},
    onRemoveItem: (String) -> Unit = {},
    onMoveItem: (Int, Int) -> Unit = { _, _ -> },
    onItemTextChanged: (String, String) -> Unit = { _, _ -> },
    onNameChanged: (String) -> Unit = {},
    onPreviewClick: () -> Unit = {},
    onAssignHotkey: (Int) -> Unit = {},
    onSelectModifiers: (ManualReadoutHotkeyModifiers) -> Unit = {},
    onClearHotkey: () -> Unit = {},
    onRetryHotkeyRegistration: () -> Unit = {},
    modifier: Modifier = Modifier,
    showHotkey: Boolean = isManualReadoutHotkeySupported(),
    showSimHubGuideLink: Boolean = true,
) {
    val uriHandler = LocalUriHandler.current
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    if (showDeleteDialog) {
        ManualReadoutSetDeleteConfirmDialog(
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
    val number = uiState.setNumber
    DetailPaneScaffold(
        title = manualReadoutSetDetailTitle(number, uiState.name),
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
        actions = {
            if (number != null) {
                ManualReadoutSetDeleteAction(onClick = { showDeleteDialog = true })
            }
        },
    ) {
        KoDriverScrollableColumn(
            contentPadding = PaddingValues(KoDriverSpacing.large),
            verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
        ) {
            if (number != null) {
                ManualReadoutSetNameRow(uiState.name, number, onNameChanged)
                Crossfade(
                    targetState = uiState.availableItemKeys.isEmpty(),
                    label = "manualReadoutItemsEmpty",
                ) { isEmpty ->
                    if (isEmpty) {
                        Text(stringResource(Res.string.manual_readout_no_items))
                    } else {
                        ManualReadoutItemsCard(
                            uiState,
                            onAddItem,
                            onRemoveItem,
                            onMoveItem,
                            onItemTextChanged,
                            onPreviewClick,
                        )
                    }
                }
                KoDriverCollapsibleVisibility(visible = showHotkey, expandFrom = Alignment.Bottom) {
                    ManualReadoutHotkeyCard(
                        uiState,
                        onAssignHotkey,
                        onClearHotkey,
                        onRetryHotkeyRegistration,
                        onSelectModifiers,
                        onOpenGuide = { uriHandler.openUri(SIMHUB_HOTKEY_SETUP_URL) },
                        showGuideLink = showSimHubGuideLink,
                    )
                }
            } else if (!uiState.isLoading) {
                Text(stringResource(Res.string.manual_readout_set_missing))
            }
        }
    }
}

@Composable
private fun manualReadoutSetDetailTitle(
    number: Int?,
    name: String,
): String =
    if (number != null) {
        name.ifBlank { stringResource(Res.string.manual_readout_set_title, number) }
    } else {
        stringResource(Res.string.manual_readout_title)
    }

@Composable
private fun ManualReadoutSetDeleteAction(onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    IconButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            onClick()
        },
    ) {
        KoDriverSymbol(
            icon = MaterialSymbols.DELETE,
            contentDescription = stringResource(Res.string.manual_readout_delete),
            style = KoDriverSymbolStyle.Outlined,
        )
    }
}

@Composable
internal fun ManualReadoutSetDeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    KoDriverDestructiveConfirmDialog(
        title = stringResource(Res.string.manual_readout_delete_title),
        body = stringResource(Res.string.manual_readout_delete_body),
        confirmLabel = stringResource(Res.string.manual_readout_delete_confirm),
        dismissLabel = stringResource(Res.string.manual_readout_cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

internal fun unknownPlaceholders(
    simulator: Simulator,
    itemKey: String,
    text: String,
): List<String> = manualReadoutItemDefinition(simulator, itemKey)?.findUnknownPlaceholders?.invoke(text).orEmpty()

internal fun insertPlaceholder(
    simulator: Simulator,
    itemKey: String,
): String = manualReadoutItemDefinition(simulator, itemKey)?.placeholder.orEmpty()

/** 項目の値の種類。定義がない項目は残量（%）として扱う。 */
private fun valueKindOf(
    simulator: Simulator,
    itemKey: String,
): ManualReadoutValueKind = manualReadoutItemDefinition(simulator, itemKey)?.valueKind ?: ManualReadoutValueKind.PERCENT

/** 輪名プレースホルダー（ACE のタイヤ・ブレーキ温度の定義と同じ文字列）。 */
private const val WHEEL_PLACEHOLDER = "{wheel}"

/** 輪名を読む種類（温度・摩耗・空気圧）。 */
private fun ManualReadoutValueKind.readsWheel(): Boolean =
    when (this) {
        ManualReadoutValueKind.WHEEL_PERCENT,
        ManualReadoutValueKind.WHEEL_CELSIUS,
        ManualReadoutValueKind.WHEEL_KPA,
        -> true

        ManualReadoutValueKind.PERCENT,
        ManualReadoutValueKind.LAP_TIME,
        ManualReadoutValueKind.LAPS_FUEL,
        ManualReadoutValueKind.LAPS_VIRTUAL_ENERGY,
        ManualReadoutValueKind.LAPS_TYRE_WEAR,
        ManualReadoutValueKind.CAR_GAP,
        ManualReadoutValueKind.CLASS_CAR_GAP,
        ManualReadoutValueKind.DISTANCE,
        ManualReadoutValueKind.FFB_OUTPUT,
        ManualReadoutValueKind.ENGINE_WARNINGS,
        ManualReadoutValueKind.INCIDENT_POINTS,
        -> false
    }

private fun ManualReadoutValueKind.insertLabelResource(): StringResource =
    when (this) {
        ManualReadoutValueKind.PERCENT,
        ManualReadoutValueKind.WHEEL_PERCENT,
        ManualReadoutValueKind.FFB_OUTPUT,
        -> Res.string.manual_readout_percent_insert

        ManualReadoutValueKind.WHEEL_CELSIUS -> Res.string.manual_readout_celsius_insert

        ManualReadoutValueKind.WHEEL_KPA -> Res.string.manual_readout_kpa_insert

        ManualReadoutValueKind.LAP_TIME -> Res.string.manual_readout_laptime_insert

        ManualReadoutValueKind.LAPS_FUEL,
        ManualReadoutValueKind.LAPS_VIRTUAL_ENERGY,
        ManualReadoutValueKind.LAPS_TYRE_WEAR,
        -> Res.string.manual_readout_laps_insert

        ManualReadoutValueKind.CAR_GAP -> Res.string.manual_readout_car_gap_insert

        ManualReadoutValueKind.CLASS_CAR_GAP -> Res.string.manual_readout_class_car_gap_insert

        ManualReadoutValueKind.DISTANCE -> Res.string.manual_readout_distance_insert

        ManualReadoutValueKind.ENGINE_WARNINGS -> Res.string.manual_readout_engine_warnings_insert

        ManualReadoutValueKind.INCIDENT_POINTS -> Res.string.manual_readout_points_insert
    }

@Suppress("CyclomaticComplexMethod")
private fun ManualReadoutValueKind.hintResource(): StringResource =
    when (this) {
        ManualReadoutValueKind.PERCENT -> Res.string.manual_readout_percent_hint
        ManualReadoutValueKind.WHEEL_PERCENT -> Res.string.manual_readout_wheel_percent_hint
        ManualReadoutValueKind.WHEEL_CELSIUS -> Res.string.manual_readout_wheel_celsius_hint
        ManualReadoutValueKind.WHEEL_KPA -> Res.string.manual_readout_wheel_kpa_hint
        ManualReadoutValueKind.LAP_TIME -> Res.string.manual_readout_laptime_hint
        ManualReadoutValueKind.LAPS_FUEL -> Res.string.manual_readout_fuel_laps_hint
        ManualReadoutValueKind.LAPS_VIRTUAL_ENERGY -> Res.string.manual_readout_virtual_energy_laps_hint
        ManualReadoutValueKind.LAPS_TYRE_WEAR -> Res.string.manual_readout_tyre_wear_laps_hint
        ManualReadoutValueKind.CAR_GAP -> Res.string.manual_readout_car_gap_hint
        ManualReadoutValueKind.CLASS_CAR_GAP -> Res.string.manual_readout_class_car_gap_hint
        ManualReadoutValueKind.DISTANCE -> Res.string.manual_readout_distance_hint
        ManualReadoutValueKind.FFB_OUTPUT -> Res.string.manual_readout_ffb_output_hint
        ManualReadoutValueKind.ENGINE_WARNINGS -> Res.string.manual_readout_engine_warnings_hint
        ManualReadoutValueKind.INCIDENT_POINTS -> Res.string.manual_readout_points_hint
    }

@Composable
internal fun ManualReadoutItemTextField(
    text: String,
    defaultText: String,
    onTextChanged: (String) -> Unit,
    itemKey: String,
    simulator: Simulator,
) {
    val haptic = LocalHapticFeedback.current
    val textState = rememberPendingText(text, READOUT_CUSTOM_TEXT_MAX_LENGTH)
    val currentText = textState.currentText
    val insertState = rememberTextInsertState()
    val changeText: (String) -> Unit = {
        textState.change(it)
        onTextChanged(it)
    }
    val valueKind = valueKindOf(simulator, itemKey)
    val unknown = unknownPlaceholders(simulator, itemKey, currentText).joinToString("、")
    Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
        DetailPaneLabeledTextField(
            label = stringResource(Res.string.manual_readout_text_label),
            value = currentText,
            insertState = insertState,
            defaultValue = defaultText,
            maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
            onValueChangeFinished = changeText,
            onPreviewClick = null,
            onResetToDefault = { changeText(defaultText) },
            resetContentDescription = stringResource(Res.string.manual_readout_text_reset),
            supportingText =
                when {
                    unknown.isNotEmpty() -> stringResource(Res.string.manual_readout_text_unknown, unknown)
                    currentText.isBlank() -> stringResource(Res.string.manual_readout_text_blank)
                    else -> null
                },
        )
        Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall)) {
            FlexBox(
                config =
                    FlexBoxConfig {
                        wrap(FlexWrap.Wrap)
                        gap(row = KoDriverSpacing.extraSmall, column = KoDriverSpacing.small)
                    },
            ) {
                if (valueKind.readsWheel()) {
                    AssistChip(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            insertState.insert(WHEEL_PLACEHOLDER)
                        },
                        label = { Text(stringResource(Res.string.manual_readout_wheel_insert)) },
                        modifier = Modifier.focusProperties { canFocus = false },
                    )
                }
                AssistChip(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        insertState.insert(insertPlaceholder(simulator, itemKey))
                    },
                    label = {
                        Text(
                            stringResource(valueKind.insertLabelResource()),
                        )
                    },
                    // 押下で入力欄のフォーカスが外れると選択範囲が解除されるため、チップはフォーカスを取らない。
                    modifier = Modifier.focusProperties { canFocus = false },
                )
            }
            Text(
                text =
                    stringResource(valueKind.hintResource()),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
