package kurou.kodriver.feature.otherserveripdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kurou.kodriver.core.designsystem.KoDriverAlertDialog
import kurou.kodriver.core.designsystem.KoDriverDialogTextButton
import kurou.kodriver.core.designsystem.KoDriverRadioRow
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.serverconnection.model.DiscoveredServer
import kurou.kodriver.feature.otherserveripdetail.generated.resources.Res
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_discovery_dialog_cancel
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_discovery_dialog_confirm
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_discovery_dialog_title
import org.jetbrains.compose.resources.stringResource

// mDNSで発見されたLAN内サーバーの一覧(数件程度)のため、ImmutableList化のコストに見合わない。
@Suppress("UnstableCollections")
@Composable
internal fun OtherServerIpDiscoveryDialog(
    discoveredServers: List<DiscoveredServer>,
    selectedDiscoveredServer: DiscoveredServer?,
    onServerSelected: (DiscoveredServer) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KoDriverAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.server_ip_discovery_dialog_title)) },
        text = {
            // テーブルトップ姿勢などで高さが足りない場合も、すべての選択肢を選べるようにする
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Spacer(modifier = Modifier.height(KoDriverSpacing.extraSmall))
                discoveredServers.forEach { server ->
                    KoDriverRadioRow(
                        selected = selectedDiscoveredServer == server,
                        label = "${server.hostName} (${server.ipAddress})",
                        onClick = { onServerSelected(server) },
                    )
                }
            }
        },
        confirmButton = {
            KoDriverDialogTextButton(
                text = stringResource(Res.string.server_ip_discovery_dialog_confirm),
                onClick = onConfirm,
            )
        },
        dismissButton = {
            KoDriverDialogTextButton(
                text = stringResource(Res.string.server_ip_discovery_dialog_cancel),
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
private fun OtherServerIpDiscoveryDialogPreview() {
    KoDriverTheme {
        val servers =
            listOf(
                DiscoveredServer(hostName = "DESKTOP-ABC123", ipAddress = "192.168.1.10"),
                DiscoveredServer(hostName = "DESKTOP-XYZ999", ipAddress = "192.168.1.20"),
            )
        OtherServerIpDiscoveryDialog(
            discoveredServers = servers,
            selectedDiscoveredServer = servers.first(),
            onServerSelected = {},
            onConfirm = {},
            onDismiss = {},
        )
    }
}
