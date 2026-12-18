package kurou.kodriver.feature.main

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import kurou.kodriver.core.designsystem.SimulatorGameTag
import kurou.kodriver.core.designsystem.simulatorIcon
import kurou.kodriver.core.designsystem.simulatorShortName
import kurou.kodriver.feature.main.generated.resources.Res
import kurou.kodriver.feature.main.generated.resources.select_simulator_hint
import org.jetbrains.compose.resources.stringResource

/**
 * NavigationRail / NavigationBar の先頭項目に表示する、現在選択中のシミュレーターのアイコン。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun AppScreenPrimarySimulatorIcon(
    simulatorId: String,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = simulatorIcon(simulatorId),
        contentDescription = stringResource(Res.string.select_simulator_hint),
        modifier = modifier.clip(MaterialTheme.shapes.extraSmall),
    )
}

/**
 * NavigationRail / NavigationBar の先頭項目に表示する、現在選択中のシミュレーターの短縮名（"LMU (Win)"・"GT7"・"ACE (Win)"）。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun appScreenPrimarySimulatorLabel(simulatorId: String): String = simulatorShortName(simulatorId)

/**
 * NavigationRail / NavigationBar の先頭項目に表示する、現在選択中のシミュレーターのゲームタグ。
 * 幅が限られるため、「LMU (Win)」の括弧書きを除いたゲーム名（「LMU」）を表示する。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun AppScreenPrimarySimulatorTag(
    simulatorId: String,
    modifier: Modifier = Modifier,
) {
    SimulatorGameTag(
        simulatorId = simulatorId,
        isSelected = false,
        modifier = modifier,
        text = appScreenPrimarySimulatorLabel(simulatorId).substringBefore(" ("),
    )
}
