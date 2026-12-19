package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DebugStateCard
import kurou.kodriver.core.designsystem.DebugStateCardAccent
import kurou.kodriver.core.designsystem.DebugStateCardFrame
import kurou.kodriver.core.designsystem.DebugStateCardStyle
import kurou.kodriver.core.designsystem.DebugStateReorderableGrid
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.SimulatorInfoContent
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_brake_temperature_title
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_simulator_info_title
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_stage_progress_title
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_title
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_tyre_pressure_title
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_vehicle_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * ACR 専用のデバッグ状態画面を表示する Composable。
 */
@Composable
public fun AcrWindowsDebugStateDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: AcrWindowsDebugStateDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AcrWindowsDebugStateDetailPaneContent(
        uiState = uiState,
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        onMoveCard = viewModel::moveCard,
        modifier = modifier,
    )
}

@Composable
internal fun AcrWindowsDebugStateDetailPaneContent(
    uiState: AcrWindowsDebugStateDetailUiState,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    onMoveCard: (Int, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    DetailPaneScaffold(
        title = stringResource(Res.string.debug_state_title),
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    ) {
        DebugStateReorderableGrid(
            cardOrder = uiState.cardOrder,
            fixedCards = emptyList(),
            onMoveCard = onMoveCard,
            card = { cardKey, cardModifier ->
                DebugStateCard(
                    cardKey = cardKey,
                    uiState = uiState,
                    enabled = cardKey in uiState.enabledCardKeys,
                    titles = debugStateCardTitles,
                    contents = debugStateCardContents,
                    frame = { title, frameModifier, content ->
                        DebugStateCardFrame(
                            title = title,
                            style = debugStateCardStyles.getValue(cardKey),
                            modifier = frameModifier,
                            content = content,
                        )
                    },
                    modifier = cardModifier,
                )
            },
        )
    }
}

private val debugStateCardTitles: Map<AcrWindowsDebugStateCardKey, StringResource> =
    mapOf(
        AcrWindowsDebugStateCardKey.SIMULATOR to Res.string.debug_state_simulator_info_title,
        AcrWindowsDebugStateCardKey.VEHICLE to Res.string.debug_state_vehicle_title,
        AcrWindowsDebugStateCardKey.BRAKE_TEMPERATURE to Res.string.debug_state_brake_temperature_title,
        AcrWindowsDebugStateCardKey.TYRE_PRESSURE to Res.string.debug_state_tyre_pressure_title,
        AcrWindowsDebugStateCardKey.STAGE_PROGRESS to Res.string.debug_state_stage_progress_title,
    )

private val debugStateCardContents:
    Map<AcrWindowsDebugStateCardKey, @Composable (AcrWindowsDebugStateDetailUiState) -> Unit> =
    mapOf(
        AcrWindowsDebugStateCardKey.SIMULATOR to { SimulatorInfoContent(simulatorId = Simulator.AcrWindows.id) },
        AcrWindowsDebugStateCardKey.VEHICLE to { uiState -> VehicleContent(uiState.vehicle) },
        AcrWindowsDebugStateCardKey.BRAKE_TEMPERATURE to { uiState -> BrakeTemperatureContent(uiState.vehicle) },
        AcrWindowsDebugStateCardKey.TYRE_PRESSURE to { uiState -> TyrePressureContent(uiState.vehicle) },
        AcrWindowsDebugStateCardKey.STAGE_PROGRESS to { uiState -> StageProgressContent(uiState.stageProgress) },
    )

private val debugStateCardStyles =
    mapOf(
        AcrWindowsDebugStateCardKey.SIMULATOR to DebugStateCardStyle("🎮", DebugStateCardAccent.PRIMARY),
        AcrWindowsDebugStateCardKey.VEHICLE to DebugStateCardStyle("⌖", DebugStateCardAccent.PRIMARY),
        AcrWindowsDebugStateCardKey.BRAKE_TEMPERATURE to DebugStateCardStyle("♨", DebugStateCardAccent.TERTIARY),
        AcrWindowsDebugStateCardKey.TYRE_PRESSURE to DebugStateCardStyle("◎", DebugStateCardAccent.PRIMARY),
        AcrWindowsDebugStateCardKey.STAGE_PROGRESS to DebugStateCardStyle("⚑", DebugStateCardAccent.PRIMARY),
    )

@Preview(showBackground = true)
@Composable
private fun AcrWindowsDebugStateDetailPanePreview() {
    KoDriverTheme {
        AcrWindowsDebugStateDetailPaneContent(
            uiState = AcrWindowsDebugStateDetailUiState(),
            canNavigateBack = true,
            onBack = {},
        )
    }
}
