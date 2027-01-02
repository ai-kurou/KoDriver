# main

AppScreen の設定・接続状態に加え、端末または KoDriver の音量低下警告を監視する `LowVolumeWarningViewModel` を提供します。警告を閉じた状態は ViewModel のメモリにのみ保持し、音量が閾値以上に戻る（警告が解消する）までバナーを再表示しません。音量詳細設定から警告バナーをオフにできます。音量が十分でも読み上げが聞こえない状態（出力先なし・メディア音量のミュート。Androidのみ検出）は音量値より優先して表示し、`SilentOutputReason` で app:shared へ渡します。

音量警告の状態生成は `LowVolumeWarningFlow` が cold Flow として担当し、警告解消時の dismissal リセットと表示状態の合成を行います。`LowVolumeWarningViewModel` は閉じた状態と操作、`viewModelScope`・`SharingStarted.WhileSubscribed(5_000)`・初期値による `stateIn` を管理します。

接続バナーの状態生成は `ConnectionBannerFlow` が担当します。選択中のシミュレーターに応じた LMU / ACE / ACR / iRacing のステータス購読、GT7 のコンソール IP 設定監視と周期的な接続確認を cold Flow として構成します。`ConnectionBannerViewModel` は入力の配線と、`viewModelScope`・`SharingStarted.WhileSubscribed()`・既定の `ConnectionBannerVmUiState` による `stateIn` を担当します。
AppScreen の UI 状態の合成は `AppScreenFlow` が cold Flow として担います。共有・初期値・`viewModelScope` での実行は `AppScreenViewModel` が管理します。

手動読み上げのホットキー登録に問題（競合・失敗。`HotkeyRegistrationState.isProblem`）があるセットが、選択中のシミュレーターにあるかは `ManualReadoutHotkeyProblemFlow` が集計し、`AppScreenUiState.manualReadoutHotkeyProblem` として app:shared へ渡します（手動タブのナビ項目に警告バッジを出すため）。手動タブの一覧と対象をそろえるため選択中のシミュレーターだけを見ます。ホットキーも選択中のシミュレーター分だけが OS に登録されるため、他のシミュレーターの競合はそのシミュレーターを選ぶまで分かりません。手動読み上げ非対応のシミュレーターでは出しません。

ウェイクワードホットキーの登録に問題（`isProblem`）があるかは、`ObserveWakeWordHotkeyRegistrationStateUseCase` を購読して `AppScreenUiState.wakeWordHotkeyProblem` として app:shared へ渡し、その他タブのナビ項目の警告バッジ（アップデート・ローカルネットワーク権限未許可と同じ条件の OR）に使います。シミュレーターの選択には依存しません。

`app:shared` は `core:*` へ依存できないため、テーマ（`MainTheme`）・拡張カラー（`MainExtendedColors`）・余白（`MainSpacing`）は `core:designsystem` の値をここで中継します。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-main.svg)
<!-- MODULE-GRAPH-END -->

## メインウィンドウの位置・サイズ（デスクトップ）

デスクトップのメインウィンドウの位置・サイズは、`rememberMainWindowBounds()` / `rememberMainWindowBoundsSaver()` が保存値の購読・保存を担う（ウィンドウ側の復元・保存は `app:desktopApp` の `MainWindowBoundsPersistence`）。

音声認識（チップ・状態カード・コマンド照合・ウェイクワード・入力デバイス選択）は `:feature:speech-recognition` が担う（[README](../speech-recognition/README.md)）。
