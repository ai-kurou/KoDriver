# iracing-windows-auto-readout-engine-warning-detail

iRacing のエンジン警告読み上げの詳細設定 UI。水温警告・燃圧警告・油圧警告・油温警告の4種のカードは、ON/OFF・自由文言入力・OS標準TTS試聴・デフォルトに戻す操作を提供する。
有効状態と文言は `iracing_windows_auto_engine_warning_preferences.pb` に保存する（`:core:iracing-windows-data`）。
試聴は `EngineWarning.Root` の開始音を使い、空白文言・TTS利用不可・音量0以下では再生しない。試聴中に試聴ボタンを再押しすると停止し、詳細ペインを離れたときも停止する。
読み上げ判定は `:feature:iracing-windows-narrator` が行う。

UI 状態の合成は `IracingWindowsAutoReadoutEngineWarningDetailFlow` が cold Flow として担い、ViewModel が共有・初期値・保存・試聴の副作用を管理する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-auto-readout-engine-warning-detail.svg)
<!-- MODULE-GRAPH-END -->
