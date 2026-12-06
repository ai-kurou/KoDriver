package kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail.generated.resources.Res
import kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_countermeasure_description
import kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_description
import kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_detection_description
import org.jetbrains.compose.resources.stringResource

/**
 * ACE の FFB クリッピングアナウンスの詳細ペイン。説明文のみを縦に並べて表示する。
 */
@Composable
public fun AceWindowsAutoReadoutFfbClippingDetailPane(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
    ) {
        DetailPaneDescription(text = stringResource(Res.string.ffb_clipping_description))
        DetailPaneDescription(text = stringResource(Res.string.ffb_clipping_detection_description))
        DetailPaneDescription(text = stringResource(Res.string.ffb_clipping_countermeasure_description))
    }
}

@Preview(showBackground = true)
@Composable
private fun AceWindowsAutoReadoutFfbClippingDetailPanePreview() {
    KoDriverTheme {
        AceWindowsAutoReadoutFfbClippingDetailPane()
    }
}
