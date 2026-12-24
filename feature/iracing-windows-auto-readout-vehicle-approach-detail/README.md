# iracing-windows-auto-readout-vehicle-approach-detail

iRacing の車両接近読み上げの詳細設定 UI。接近開始時（左・右・両側）と接近継続時（左・右）の5つの自由文言を入力・保存し、個別に試聴できる（上限40文字、空白は読み上げない）。開始・継続それぞれの ON/OFF と、継続とみなす秒数も設定する。
文言は `iracing_windows_auto_vehicle_approach_readout_text_preferences.pb`、有効状態と秒数は `iracing_windows_auto_vehicle_approach_preferences.pb` に保存する（`:core:iracing-windows-data`）。
試聴は `VehicleApproach.Root` の開始音を使い、空白文言・TTS利用不可・音量0以下では再生しない。試聴中に試聴ボタンを再押しすると停止し、詳細ペインを離れたときも停止する。

この設定は読み上げ判定（Narrator）が実装されるまで、実際の読み上げには反映されない。

UI 状態の合成は `IracingWindowsAutoReadoutVehicleApproachDetailFlow` が cold Flow として担う。ViewModel は入力 Flow の配線、`stateIn` による共有・初期値、保存・試聴の副作用を管理する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-auto-readout-vehicle-approach-detail.svg)
<!-- MODULE-GRAPH-END -->
