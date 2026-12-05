package kurou.kodriver.core.designsystem

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.ui.unit.IntRect

private const val PANE_TRANSITION_MILLIS = 250

/**
 * 一覧・詳細ペインの出入りはフェードにする。
 * 既定は減衰比0.8のバネでペインを横へスライドさせるため、目標位置を行き過ぎて左右に揺れて見える。
 */
public val KoDriverPaneEnterTransition: EnterTransition =
    fadeIn(animationSpec = tween(durationMillis = PANE_TRANSITION_MILLIS))

/** [KoDriverPaneEnterTransition] の対になる退出側。 */
public val KoDriverPaneExitTransition: ExitTransition =
    fadeOut(animationSpec = tween(durationMillis = PANE_TRANSITION_MILLIS))

/** ペインが表示されたまま大きさや位置が変わるときの動き。既定のバネと違い、行き過ぎない。 */
public val KoDriverPaneBoundsAnimationSpec: FiniteAnimationSpec<IntRect> =
    tween(durationMillis = PANE_TRANSITION_MILLIS)

/**
 * 現在のペインへ scaffold が自動でフォーカスを移す動きを止めた [PaneScaffoldDirective] を返す。
 *
 * `AnimatedPane` を使うと、詳細へ移るたびにペイン内の最初のフォーカス可能な部品へフォーカスが移る。
 * 詳細の下部にあるスライダーなどが選ばれると、画面内へ出すためのスクロールで TopAppBar が畳まれて戻るボタンが押せなくなる。
 * キーボード操作の初期フォーカスは [detailPaneInitialFocus] が受け持つため、ここでは止める。
 * [PaneScaffoldDirective.copy] はこの設定を引き継がないため、コンストラクターで作り直す。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
public fun PaneScaffoldDirective.withoutAutoFocusOnCurrentDestination(): PaneScaffoldDirective =
    PaneScaffoldDirective(
        maxHorizontalPartitions = maxHorizontalPartitions,
        horizontalPartitionSpacerSize = horizontalPartitionSpacerSize,
        maxVerticalPartitions = maxVerticalPartitions,
        verticalPartitionSpacerSize = verticalPartitionSpacerSize,
        defaultPanePreferredWidth = defaultPanePreferredWidth,
        defaultPanePreferredHeight = defaultPanePreferredHeight,
        excludedBounds = excludedBounds,
        shouldAutoFocusCurrentDestination = false,
    )
