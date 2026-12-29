package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DebugReadoutRequestCard
import kurou.kodriver.core.designsystem.DebugStateCard
import kurou.kodriver.core.designsystem.DebugStateCardAccent
import kurou.kodriver.core.designsystem.DebugStateCardFrame
import kurou.kodriver.core.designsystem.DebugStateCardStyle
import kurou.kodriver.core.designsystem.DebugStateFixedCard
import kurou.kodriver.core.designsystem.DebugStateReorderableGrid
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.SimulatorInfoContent
import kurou.kodriver.domain.model.IRACING_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_connection_session_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_engine_warning_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_ffb_clipping_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_fuel_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_incident_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_lap_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_simulator_info_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_track_state_title
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_vehicle_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * iRacing 専用のデバッグ状態画面を表示する Composable。
 */
@Composable
public fun IracingWindowsDebugStateDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: IracingWindowsDebugStateDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    IracingWindowsDebugStateDetailPaneContent(
        uiState = uiState,
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        onMoveCard = viewModel::moveCard,
        onReadoutItemSelected = viewModel::selectReadoutItem,
        onDebugReadoutTextChange = viewModel::updateDebugReadoutText,
        onRequestReadout = viewModel::requestReadout,
        modifier = modifier,
    )
}

@Composable
internal fun IracingWindowsDebugStateDetailPaneContent(
    uiState: IracingWindowsDebugStateDetailUiState,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    onMoveCard: (Int, Int) -> Unit = { _, _ -> },
    onReadoutItemSelected: (String) -> Unit = {},
    onDebugReadoutTextChange: (String) -> Unit = {},
    onRequestReadout: () -> Unit = {},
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
            fixedCards =
                listOf(
                    DebugStateFixedCard(DEBUG_READOUT_REQUEST_ITEM_KEY) { cardModifier ->
                        DebugReadoutRequestCard(
                            readoutItemKeyValues =
                                IRACING_WINDOWS_READOUT_ITEM_KEYS
                                    .filterIsInstance<ReadoutItemKey.TopLevel>()
                                    .map { it.value },
                            selectedReadoutItemKeyValue = uiState.selectedReadoutItemKey.value,
                            text = uiState.debugReadoutText,
                            onReadoutItemSelected = onReadoutItemSelected,
                            onTextChange = onDebugReadoutTextChange,
                            onReadout = onRequestReadout,
                            modifier = cardModifier,
                        )
                    },
                ),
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

private const val DEBUG_READOUT_REQUEST_ITEM_KEY = "debugReadoutRequest"

private val debugStateCardTitles: Map<IracingWindowsDebugStateCardKey, StringResource> =
    mapOf(
        IracingWindowsDebugStateCardKey.SIMULATOR to Res.string.debug_state_simulator_info_title,
        IracingWindowsDebugStateCardKey.CONNECTION_SESSION to Res.string.debug_state_connection_session_title,
        IracingWindowsDebugStateCardKey.FLAG to Res.string.debug_state_flag_title,
        IracingWindowsDebugStateCardKey.VEHICLE to Res.string.debug_state_vehicle_title,
        IracingWindowsDebugStateCardKey.LAP to Res.string.debug_state_lap_title,
        IracingWindowsDebugStateCardKey.FUEL to Res.string.debug_state_fuel_title,
        IracingWindowsDebugStateCardKey.TRACK_STATE to Res.string.debug_state_track_state_title,
        IracingWindowsDebugStateCardKey.CAR_LEFT_RIGHT to Res.string.debug_state_car_left_right_title,
        IracingWindowsDebugStateCardKey.ENGINE_WARNING to Res.string.debug_state_engine_warning_title,
        IracingWindowsDebugStateCardKey.INCIDENT to Res.string.debug_state_incident_title,
        IracingWindowsDebugStateCardKey.FFB_CLIPPING to Res.string.debug_state_ffb_clipping_title,
    )

private val debugStateCardContents:
    Map<IracingWindowsDebugStateCardKey, @Composable (IracingWindowsDebugStateDetailUiState) -> Unit> =
    mapOf(
        IracingWindowsDebugStateCardKey.SIMULATOR to {
            SimulatorInfoContent(
                simulatorId = Simulator.IracingWindows.id,
            )
        },
        IracingWindowsDebugStateCardKey.CONNECTION_SESSION to { uiState -> ConnectionSessionContent(uiState.status) },
        IracingWindowsDebugStateCardKey.FLAG to { uiState -> FlagContent(uiState.flag) },
        IracingWindowsDebugStateCardKey.VEHICLE to { uiState -> VehicleContent(uiState.telemetry) },
        IracingWindowsDebugStateCardKey.LAP to { uiState -> LapContent(uiState.telemetry) },
        IracingWindowsDebugStateCardKey.FUEL to
            { uiState -> FuelContent(uiState.telemetry, uiState.fuelConsumptionLiters) },
        IracingWindowsDebugStateCardKey.TRACK_STATE to { uiState -> TrackStateContent(uiState.status) },
        IracingWindowsDebugStateCardKey.CAR_LEFT_RIGHT to { uiState -> CarLeftRightContent(uiState.status) },
        IracingWindowsDebugStateCardKey.ENGINE_WARNING to { uiState -> EngineWarningContent(uiState.engineWarning) },
        IracingWindowsDebugStateCardKey.INCIDENT to { uiState -> IncidentContent(uiState.status) },
        IracingWindowsDebugStateCardKey.FFB_CLIPPING to { uiState -> FfbClippingContent(uiState.telemetry) },
    )

private val debugStateCardStyles =
    mapOf(
        IracingWindowsDebugStateCardKey.SIMULATOR to DebugStateCardStyle("🎮", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.CONNECTION_SESSION to DebugStateCardStyle("⇄", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.FLAG to DebugStateCardStyle("⚐", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.VEHICLE to DebugStateCardStyle("⌖", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.LAP to DebugStateCardStyle("⚑", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.FUEL to DebugStateCardStyle("⛽", DebugStateCardAccent.TERTIARY),
        IracingWindowsDebugStateCardKey.TRACK_STATE to DebugStateCardStyle("◎", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.CAR_LEFT_RIGHT to DebugStateCardStyle("⇆", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.ENGINE_WARNING to DebugStateCardStyle("⚠", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.INCIDENT to DebugStateCardStyle("✕", DebugStateCardAccent.PRIMARY),
        IracingWindowsDebugStateCardKey.FFB_CLIPPING to DebugStateCardStyle("〰", DebugStateCardAccent.WARNING),
    )

@Preview(showBackground = true)
@Composable
private fun IracingWindowsDebugStateDetailPanePreview() {
    KoDriverTheme {
        IracingWindowsDebugStateDetailPaneContent(
            uiState = IracingWindowsDebugStateDetailUiState(),
            canNavigateBack = true,
            onBack = {},
        )
    }
}
