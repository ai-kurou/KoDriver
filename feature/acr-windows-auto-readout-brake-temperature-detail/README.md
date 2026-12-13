# acr-windows-auto-readout-brake-temperature-detail

ACR のブレーキ温度アナウンスの詳細画面。過熱警告の有効/無効、読み上げ文言、過熱閾値（300〜1000℃、既定600℃）を設定して保存する。
走行中の読み上げ判定は `:feature:acr-windows-narrator` が担い、ここで保存した設定を参照する。タイトルはタイトルバーが表示する。

読み上げ文言の `{wheel}` は警告時点で最も高温のブレーキの輪名（フロントレフト等）に、`{celsius}` はそのブレーキ温度（℃、四捨五入）に置き換わる。既定文言は「ブレーキ過熱 {wheel} {celsius}度」で、保存済みの文言は変更しない。`{wheel}`・`{celsius}` の挿入チップを持つ。未知のプレースホルダーは警告を表示し、そのまま読み上げる。試聴は `{wheel}` を「フロントレフト」、`{celsius}` を画面に表示中の閾値に置換し、空白・TTS利用不可・音量ゼロ以下では再生しない。開始音は `BrakeTemperature.Root` を参照する。試聴中に試聴ボタンを再押しするか、詳細ペインを離れると停止する。

UI 状態の合成は `AcrWindowsAutoReadoutBrakeTemperatureDetailFlow` が cold Flow として担う。共有・初期値・`viewModelScope` での実行は ViewModel が管理する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-auto-readout-brake-temperature-detail.svg)
<!-- MODULE-GRAPH-END -->
