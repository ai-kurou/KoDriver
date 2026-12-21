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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutHotkeyModifiers
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.isLmuWindowsManualReadoutClassCarGapItem
import kurou.kodriver.domain.model.isLmuWindowsManualReadoutTemperatureItem
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.Res
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_cancel
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_car_gap_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_car_gap_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_celsius_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_celsius_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_class_car_gap_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_class_car_gap_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_delete
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_delete_body
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_delete_confirm
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_delete_title
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_fuel_laps_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_kpa_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_laps_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_laps_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_laptime_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_laptime_insert
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_no_items
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_percent_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_percent_insert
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
    var showDeleteDialog by remember { mutableStateOf(false) }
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

private fun isLmuWindowsManualReadoutLapsItem(itemKey: String): Boolean =
    itemKey == LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value ||
        itemKey == LmuWindowsReadoutItemKey.PitTiming.TyreWear.value ||
        itemKey == LmuWindowsReadoutItemKey.RemainingFuel.Laps.value

internal fun insertPlaceholder(
    simulator: Simulator,
    itemKey: String,
): String = manualReadoutItemDefinition(simulator, itemKey)?.placeholder.orEmpty()

/** 手動読み上げの周回数項目に対応するヒント文言のリソースを返す。 */
private fun lapsHintResource(itemKey: String): StringResource =
    when (itemKey) {
        LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value -> Res.string.manual_readout_virtual_energy_laps_hint
        LmuWindowsReadoutItemKey.RemainingFuel.Laps.value -> Res.string.manual_readout_fuel_laps_hint
        LmuWindowsReadoutItemKey.PitTiming.TyreWear.value -> Res.string.manual_readout_tyre_wear_laps_hint
        else -> Res.string.manual_readout_laps_hint
    }

private fun isManualReadoutLapTimeItem(itemKey: String): Boolean =
    itemKey == LmuWindowsReadoutItemKey.MyBestLap.Root.value ||
        itemKey == Gt7Ps5ReadoutItemKey.MyBestLap.Root.value ||
        itemKey == AceWindowsReadoutItemKey.MyBestLap.Root.value

private fun isManualReadoutLapsItem(itemKey: String): Boolean =
    itemKey == Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value ||
        itemKey == AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value ||
        isLmuWindowsManualReadoutLapsItem(itemKey)

private fun isManualReadoutTemperatureItem(itemKey: String): Boolean =
    itemKey == AceWindowsReadoutItemKey.TyreTemperature.Root.value ||
        itemKey == AceWindowsReadoutItemKey.BrakeTemperature.Root.value ||
        itemKey == AcrWindowsReadoutItemKey.BrakeTemperature.Root.value ||
        itemKey == Gt7Ps5ReadoutItemKey.TyreTemperature.Root.value ||
        isLmuWindowsManualReadoutTemperatureItem(itemKey)

/** 輪名プレースホルダー（ACE のタイヤ・ブレーキ温度の定義と同じ文字列）。 */
private const val WHEEL_PLACEHOLDER = "{wheel}"

/** 最も摩耗した輪名と残量を読む LMU の項目（タイヤ摩耗・ブレーキ残量）。 */
private fun isManualReadoutWheelWearItem(itemKey: String): Boolean =
    itemKey == LmuWindowsReadoutItemKey.TyreWear.Root.value ||
        itemKey == LmuWindowsReadoutItemKey.BrakeWear.Root.value

/** 輪名を読む項目（ACE・ACR のブレーキ温度、ACE・GT7・LMU のタイヤ温度、LMU のブレーキ温度・タイヤ摩耗・ブレーキ残量、ACR のタイヤ空気圧）。 */
private fun isManualReadoutWheelItem(itemKey: String): Boolean =
    itemKey == Gt7Ps5ReadoutItemKey.TyreTemperature.Root.value ||
        itemKey == LmuWindowsReadoutItemKey.TyreTemperature.Root.value ||
        itemKey == LmuWindowsReadoutItemKey.BrakeTemperature.Root.value ||
        itemKey == LmuWindowsReadoutItemKey.TyreWear.Root.value ||
        itemKey == LmuWindowsReadoutItemKey.BrakeWear.Root.value ||
        itemKey == AceWindowsReadoutItemKey.TyreTemperature.Root.value ||
        itemKey == AceWindowsReadoutItemKey.BrakeTemperature.Root.value ||
        itemKey == AcrWindowsReadoutItemKey.BrakeTemperature.Root.value ||
        itemKey == AcrWindowsReadoutItemKey.TyrePressure.Root.value

private fun isManualReadoutPressureItem(itemKey: String): Boolean =
    itemKey == AcrWindowsReadoutItemKey.TyrePressure.Root.value

private fun insertLabelResource(itemKey: String): StringResource =
    when {
        isManualReadoutPressureItem(itemKey) -> Res.string.manual_readout_kpa_insert
        itemKey == AceWindowsReadoutItemKey.CarGap.Root.value -> Res.string.manual_readout_car_gap_insert
        isLmuWindowsManualReadoutClassCarGapItem(itemKey) -> Res.string.manual_readout_class_car_gap_insert
        isManualReadoutLapTimeItem(itemKey) -> Res.string.manual_readout_laptime_insert
        isManualReadoutLapsItem(itemKey) -> Res.string.manual_readout_laps_insert
        isManualReadoutTemperatureItem(itemKey) -> Res.string.manual_readout_celsius_insert
        else -> Res.string.manual_readout_percent_insert
    }

private fun hintResource(itemKey: String): StringResource =
    when {
        isManualReadoutPressureItem(itemKey) -> Res.string.manual_readout_wheel_kpa_hint
        itemKey == AceWindowsReadoutItemKey.CarGap.Root.value -> Res.string.manual_readout_car_gap_hint
        isLmuWindowsManualReadoutClassCarGapItem(itemKey) -> Res.string.manual_readout_class_car_gap_hint
        isManualReadoutLapTimeItem(itemKey) -> Res.string.manual_readout_laptime_hint
        isManualReadoutLapsItem(itemKey) -> lapsHintResource(itemKey)
        isManualReadoutWheelWearItem(itemKey) -> Res.string.manual_readout_wheel_percent_hint
        isManualReadoutWheelItem(itemKey) -> Res.string.manual_readout_wheel_celsius_hint
        isManualReadoutTemperatureItem(itemKey) -> Res.string.manual_readout_celsius_hint
        else -> Res.string.manual_readout_percent_hint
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
                if (isManualReadoutWheelItem(itemKey)) {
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
                            stringResource(insertLabelResource(itemKey)),
                        )
                    },
                    // 押下で入力欄のフォーカスが外れると選択範囲が解除されるため、チップはフォーカスを取らない。
                    modifier = Modifier.focusProperties { canFocus = false },
                )
            }
            Text(
                text =
                    stringResource(hintResource(itemKey)),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
