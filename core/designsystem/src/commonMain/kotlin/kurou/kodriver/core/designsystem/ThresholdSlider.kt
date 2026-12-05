package kurou.kodriver.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * ThresholdSlider を提供する公開関数。
 */
@Composable
public fun ThresholdSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    labelFormatter: (Float) -> String,
    onValueChangeFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = (((valueRange.endInclusive - valueRange.start) / 0.1f).roundToInt() - 1).coerceAtLeast(0),
    defaultValue: Float? = null,
    onResetToDefault: (() -> Unit)? = null,
    resetContentDescription: String? = null,
    onValueChange: (Float) -> Unit = {},
) {
    val haptic = LocalHapticFeedback.current
    val sliderState =
        remember(valueRange, steps) {
            SliderState(value = value, steps = steps, trackRange = valueRange)
        }
    // 呼び出し元が value を更新しても SliderState は作り直さない（ドラッグ中の作り直しでジェスチャーが途切れるため）
    LaunchedEffect(value) { sliderState.value = value }
    val sliderValue = sliderState.value
    val isDifferentFromDefault = defaultValue != null && abs(sliderValue - defaultValue) > 0.001f
    val resetButtonAlpha by animateFloatAsState(targetValue = if (isDifferentFromDefault) 1f else 0f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = labelFormatter(sliderValue),
                modifier = Modifier.weight(1f),
            )
            if (onResetToDefault != null) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onResetToDefault()
                    },
                    enabled = isDifferentFromDefault,
                    modifier = Modifier.size(32.dp).graphicsLayer { alpha = resetButtonAlpha },
                ) {
                    KoDriverSymbol(
                        icon = MaterialSymbols.RESTART_ALT,
                        contentDescription = resetContentDescription,
                        style = KoDriverSymbolStyle.Outlined,
                        size = 18.dp,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        Slider(
            state = sliderState,
            onValueChange = {
                // onValueChange を渡すと SliderState は自動更新されないため、ここで反映する
                sliderState.value = it
                onValueChange(it)
            },
            onValueChangeFinished = { onValueChangeFinished(sliderState.value) },
        )
    }
}
