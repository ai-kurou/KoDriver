package kurou.kodriver.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign

/** 明示的な熱レベルで値を表示し、未取得時は中立色を使う。 */
@Composable
public fun DebugStateHeatTile(
    text: String,
    heatLevel: HeatLevel?,
    modifier: Modifier = Modifier,
) {
    val color = heatLevel?.let { heatColor(it) } ?: MaterialTheme.colorScheme.outlineVariant
    Text(
        text = text,
        modifier =
            modifier
                .background(color.copy(alpha = 0.22f), MaterialTheme.shapes.medium)
                .padding(KoDriverSpacing.small),
        style = koDriverNumericTextStyle(MaterialTheme.typography.titleLarge),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

/**
 * 1輪分の温度を熱レベル付きで表示する。未取得（[formattedCelsius] が null）の場合は "-" を表示し、中立色にする。
 *
 * @param text 表示する値（[formattedCelsius] または "-"）を受け取ってタイル全体の文言を作る。
 */
@Composable
public fun DebugStateWheelTemperatureTile(
    text: @Composable (value: String) -> String,
    formattedCelsius: String?,
    heatLevel: HeatLevel?,
    modifier: Modifier = Modifier,
) {
    DebugStateHeatTile(
        text = text(formattedCelsius ?: WHEEL_TEMPERATURE_UNAVAILABLE_TEXT),
        heatLevel = heatLevel,
        modifier = modifier,
    )
}

private const val WHEEL_TEMPERATURE_UNAVAILABLE_TEXT = "-"

/**
 * 4輪分のタイルを前輪が上段・左が先の2×2に並べる。各スロットには均等幅にするための [Modifier] が渡される。
 */
@Composable
public fun DebugStateWheelGrid(
    frontLeft: @Composable (Modifier) -> Unit,
    frontRight: @Composable (Modifier) -> Unit,
    rearLeft: @Composable (Modifier) -> Unit,
    rearRight: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
        Row(horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
            frontLeft(Modifier.weight(1f))
            frontRight(Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
            rearLeft(Modifier.weight(1f))
            rearRight(Modifier.weight(1f))
        }
    }
}

/** 状態をアクセント色のチップで表示する。 */
@Composable
public fun DebugStateStatusChip(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.tertiary,
) {
    Text(
        text = text,
        modifier =
            modifier
                .background(accent.copy(alpha = 0.16f), MaterialTheme.shapes.large)
                .padding(horizontal = KoDriverSpacing.medium, vertical = KoDriverSpacing.extraSmall),
        color = accent,
        style = MaterialTheme.typography.labelLarge,
    )
}
