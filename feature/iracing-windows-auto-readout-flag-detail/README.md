# iracing-windows-auto-readout-flag-detail

iRacing のフラッグ読み上げの詳細設定 UI。Checkered・White・Green・Yellow・Red・Blue・Debris・Caution・Black・Disqualify・Repair の全11種のカードは、ON/OFF・自由文言入力・OS標準TTS試聴・デフォルトに戻す操作を提供する。
Yellow は黄旗の点灯・振動、Caution はコーションの点灯・振動の両方に使う文言・スイッチ。
文言は `iracing_windows_auto_flag_readout_text_preferences.pb`、有効状態は `iracing_windows_auto_flag_preferences.pb` に保存する（`:core:iracing-windows-data`）。
試聴は `Flag.Root` の開始音を使い、空白文言・TTS利用不可・音量0以下では再生しない。試聴中に試聴ボタンを再押しすると停止し、詳細ペインを離れたときも停止する。

この設定は読み上げ判定（Narrator）が実装されるまで、実際の読み上げには反映されない。

フラッグごとの文言観測 Flow から Map を作る処理と UI 状態の合成は `IracingWindowsAutoReadoutFlagDetailFlow` が cold Flow として担う。ViewModel は入力 Flow の配線、`stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), …)` による共有・初期値、保存・試聴の副作用を管理する。

文言欄は最新入力の正規化値と保存値が異なる間、古い保存結果による巻き戻りを防ぐ。前後の空白除去・40文字制限後の保存値が一致したら待機を解除する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-auto-readout-flag-detail.svg)
<!-- MODULE-GRAPH-END -->
