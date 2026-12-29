package kurou.kodriver.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.delay
import kurou.kodriver.feature.main.SimulatorSelectionScreen

private const val SIMULATOR_SELECTION_ENTER_MS = 300
private const val SIMULATOR_SELECTION_EXIT_MS = 200

/** 選択画面の登場・退場で上下にずらす量（画面の高さに対する割合の逆数）。 */
private const val SIMULATOR_SELECTION_SLIDE_DIVISOR = 8

private const val SIMULATOR_SELECTION_ABSORB_MS = 450
private const val SIMULATOR_SELECTION_ABSORB_FADE_MS = 180
private const val SIMULATOR_SELECTION_ABSORB_SCALE = 0.03f

/** 吸い込みが終わる少し前に弾ませ、吸い込まれた勢いでアイコンが膨らんだように見せる。 */
private const val SIMULATOR_ICON_POP_DELAY_MS = 370L
private const val SIMULATOR_ICON_POP_GROW_MS = 90

/** 下部バーでアイコンが弾むときの拡大率。 */
internal const val SIMULATOR_ICON_POP_SCALE_BAR = 1.45f

/** 左レールはタップ範囲の角丸で切り抜かれるため、内側の余白（4dp）に収まる拡大率にする。 */
internal const val SIMULATOR_ICON_POP_SCALE_RAIL = 1.2f

/** 決定した選択画面を、ナビゲーションのシミュレーター選択ボタンへ吸い込むアニメーションの状態。 */
internal class SimulatorSelectionAbsorbState {
    var containerBounds: Rect = Rect.Zero
    var iconCenter: Offset = Offset.Zero

    /** 表示中の選択画面が決定で閉じたか。閉じるボタンや戻る操作では false のまま。 */
    var confirmed by mutableStateOf(false)
        private set

    /** 決定のたびに増える。アイコンを弾ませるきっかけにする。 */
    var popRequest by mutableIntStateOf(0)
        private set

    fun confirm() {
        confirmed = true
        popRequest++
    }

    fun reset() {
        confirmed = false
    }
}

/** [container] 内で [point] の位置を中心に拡大縮小するための [TransformOrigin]。大きさが未確定なら中央にする。 */
internal fun absorbTransformOrigin(
    point: Offset,
    container: Rect,
): TransformOrigin =
    if (container.isEmpty) {
        TransformOrigin.Center
    } else {
        TransformOrigin((point.x - container.left) / container.width, (point.y - container.top) / container.height)
    }

/** シミュレーター選択ボタンのアイコンに付け、位置の記録と吸い込み後の弾みを行う。 */
@Composable
internal fun Modifier.simulatorAbsorbTarget(
    state: SimulatorSelectionAbsorbState,
    popScale: Float,
): Modifier {
    val scale = remember { Animatable(1f) }
    // 画面の再構成でアイコンを作り直したときは、過去の決定では弾ませない
    val initialRequest = remember { state.popRequest }
    LaunchedEffect(state.popRequest) {
        if (state.popRequest == initialRequest) return@LaunchedEffect
        delay(SIMULATOR_ICON_POP_DELAY_MS)
        scale.animateTo(popScale, tween(SIMULATOR_ICON_POP_GROW_MS))
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
    }
    return onGloballyPositioned { state.iconCenter = it.boundsInRoot().center }
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }.testTag("primarySimulatorIcon")
}

/**
 * シミュレーター選択画面をアプリの画面の上に重ねて表示する。決定で閉じるときは選択ボタンへ吸い込まれるように縮み、
 * それ以外で閉じるときは下へ流れて消える。
 */
@Composable
internal fun SimulatorSelectionOverlay(
    visible: Boolean,
    backHandler: AppBackHandler,
    selectedSimulatorId: String,
    onSimulatorSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    absorbState: SimulatorSelectionAbsorbState,
) {
    // タブ内の画面より後に登録して、戻る操作を選択画面で先に受け取る
    if (visible) backHandler(true, {}, onDismiss)
    AnimatedVisibility(
        visible = visible,
        enter =
            fadeIn(tween(SIMULATOR_SELECTION_ENTER_MS)) +
                slideInVertically(tween(SIMULATOR_SELECTION_ENTER_MS)) { it / SIMULATOR_SELECTION_SLIDE_DIVISOR },
        exit = simulatorSelectionExit(absorbState),
    ) {
        Box(
            modifier =
                if (!visible && absorbState.confirmed) Modifier.clip(MaterialTheme.shapes.extraLarge) else Modifier,
        ) {
            SimulatorSelectionScreen(
                selectedSimulatorId = selectedSimulatorId,
                // 閉じるアニメーション中のタップでは選択を変えない
                onSimulatorSelected = {
                    if (visible) {
                        absorbState.confirm()
                        onSimulatorSelected(it)
                    }
                },
                onDismiss = onDismiss,
            )
        }
    }
}

private fun simulatorSelectionExit(absorbState: SimulatorSelectionAbsorbState): ExitTransition =
    if (absorbState.confirmed) {
        scaleOut(
            animationSpec = tween(SIMULATOR_SELECTION_ABSORB_MS, easing = FastOutLinearInEasing),
            targetScale = SIMULATOR_SELECTION_ABSORB_SCALE,
            transformOrigin = absorbTransformOrigin(absorbState.iconCenter, absorbState.containerBounds),
        ) +
            fadeOut(
                tween(
                    durationMillis = SIMULATOR_SELECTION_ABSORB_FADE_MS,
                    delayMillis = SIMULATOR_SELECTION_ABSORB_MS - SIMULATOR_SELECTION_ABSORB_FADE_MS,
                ),
            )
    } else {
        fadeOut(tween(SIMULATOR_SELECTION_EXIT_MS)) +
            slideOutVertically(tween(SIMULATOR_SELECTION_EXIT_MS)) { it / SIMULATOR_SELECTION_SLIDE_DIVISOR }
    }
