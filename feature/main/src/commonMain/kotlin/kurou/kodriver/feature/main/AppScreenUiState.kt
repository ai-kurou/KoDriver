package kurou.kodriver.feature.main

import kurou.kodriver.domain.model.DYNAMIC_COLOR_ENABLED_DEFAULT
import kurou.kodriver.domain.model.HAPTIC_FEEDBACK_ENABLED_DEFAULT
import kurou.kodriver.domain.model.KEEP_SCREEN_ON_ENABLED_DEFAULT
import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator

/**
 * AppScreen 画面の表示状態。
 */
public data class AppScreenUiState(
    val hasAppUpdate: Boolean = false,
    val accessLocalNetworkPermissionGranted: Boolean = true,
    /**
     * 実際に画面を常時オンにするかどうか。設定がONで、かつ選択中シミュレーターのテレメトリを
     * 実際に受信中の場合のみ true になる（設定値そのものではない）。
     */
    val keepScreenOn: Boolean = KEEP_SCREEN_ON_ENABLED_DEFAULT,
    val dynamicColorEnabled: Boolean = DYNAMIC_COLOR_ENABLED_DEFAULT,
    val hapticFeedbackEnabled: Boolean = HAPTIC_FEEDBACK_ENABLED_DEFAULT,
    val selectedSimulator: Simulator = SELECTED_SIMULATOR_DEFAULT,
    /** 選択中のシミュレーターの手動読み上げセットで、ホットキーの登録に問題（競合・失敗）がある。 */
    val manualReadoutHotkeyProblem: Boolean = false,
    /** ウェイクワードホットキーの登録に問題（競合・失敗）がある。その他タブのナビ項目に警告バッジを出す。 */
    val wakeWordHotkeyProblem: Boolean = false,
) {
    /**
     * app:shared など `:core:domain` に依存しないモジュールへ渡すための、選択中シミュレーターの ID。
     * `:core:domain` の `Simulator` 型は `implementation` 依存のため、モジュール境界を越えて型を渡せない。
     */
    val selectedSimulatorId: String
        get() = selectedSimulator.id
}
