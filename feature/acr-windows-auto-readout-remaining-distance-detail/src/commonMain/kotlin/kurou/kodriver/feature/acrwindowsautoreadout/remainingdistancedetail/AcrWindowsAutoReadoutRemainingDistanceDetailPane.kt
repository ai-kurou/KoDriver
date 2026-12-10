package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_description
import org.jetbrains.compose.resources.stringResource

/**
 * ACR のステージ残り距離アナウンスの詳細ペイン。現在は説明文だけを表示する。
 */
@Composable
public fun AcrWindowsAutoReadoutRemainingDistanceDetailPane(modifier: Modifier = Modifier) {
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(text = stringResource(Res.string.remaining_distance_description))
    }
}

@Preview(showBackground = true)
@Composable
private fun AcrWindowsAutoReadoutRemainingDistanceDetailPanePreview() {
    KoDriverTheme {
        AcrWindowsAutoReadoutRemainingDistanceDetailPane()
    }
}
