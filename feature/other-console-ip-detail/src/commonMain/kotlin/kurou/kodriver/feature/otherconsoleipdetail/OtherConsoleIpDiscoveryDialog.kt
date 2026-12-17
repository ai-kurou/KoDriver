package kurou.kodriver.feature.otherconsoleipdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kurou.kodriver.core.designsystem.KoDriverAlertDialog
import kurou.kodriver.core.designsystem.KoDriverDialogTextButton
import kurou.kodriver.core.designsystem.KoDriverRadioRow
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.Res
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_dialog_cancel
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_dialog_confirm
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_dialog_title
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_gt7_running
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_status_ready
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_status_standby
import org.jetbrains.compose.resources.stringResource

// LAN 内で見つかった PS5 の一覧(数台程度)のため、ImmutableList化のコストに見合わない。
@Suppress("UnstableCollections")
@Composable
internal fun OtherConsoleIpDiscoveryDialog(
    discoveredConsoles: List<DiscoveredConsole>,
    selectedDiscoveredConsole: DiscoveredConsole?,
    onConsoleSelected: (DiscoveredConsole) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val readyLabel = stringResource(Res.string.console_ip_discovery_status_ready)
    val standbyLabel = stringResource(Res.string.console_ip_discovery_status_standby)
    val gt7RunningLabel = stringResource(Res.string.console_ip_discovery_gt7_running)
    KoDriverAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.console_ip_discovery_dialog_title)) },
        text = {
            Column {
                Spacer(modifier = Modifier.height(KoDriverSpacing.extraSmall))
                discoveredConsoles.forEach { console ->
                    val status =
                        when {
                            console.status != DiscoveredConsoleStatus.Ready -> standbyLabel
                            console.isGt7Running -> "$readyLabel · $gt7RunningLabel"
                            else -> readyLabel
                        }
                    KoDriverRadioRow(
                        selected = selectedDiscoveredConsole?.ipAddress == console.ipAddress,
                        label = "${console.hostName} (${console.ipAddress}) · $status",
                        onClick = { onConsoleSelected(console) },
                    )
                }
            }
        },
        confirmButton = {
            KoDriverDialogTextButton(
                text = stringResource(Res.string.console_ip_discovery_dialog_confirm),
                onClick = onConfirm,
            )
        },
        dismissButton = {
            KoDriverDialogTextButton(
                text = stringResource(Res.string.console_ip_discovery_dialog_cancel),
                onClick = onDismiss,
            )
        },
        modifier = modifier,
    )
}

// AlertDialog はポップアップウィンドウとして別の描画ルートで描画されるため、
// Compose Multiplatform の Res リソース配列の初期化が引き継がれずプレビューが動作しない。
@Preview(showBackground = true)
@Composable
private fun OtherConsoleIpDiscoveryDialogPreview() {
    KoDriverTheme {
        val consoles =
            listOf(
                DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready, isGt7Running = true),
                DiscoveredConsole("PS5-002", "192.168.1.21", DiscoveredConsoleStatus.Standby),
            )
        OtherConsoleIpDiscoveryDialog(
            discoveredConsoles = consoles,
            selectedDiscoveredConsole = consoles.first(),
            onConsoleSelected = {},
            onConfirm = {},
            onDismiss = {},
        )
    }
}
