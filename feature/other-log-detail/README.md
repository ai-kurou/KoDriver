# other-log-detail

テレメトリログ詳細を表示する Feature モジュール。

`TelemetryLogDetailFlow` が選択したログIDをもとに `ObserveTelemetryLogDetailUseCase` を購読し、詳細を表示項目へ変換する cold Flow を提供する。`TelemetryLogDetailViewModel` は選択ログIDを保持し、この Flow を `viewModelScope` で `SharingStarted.Eagerly` により StateFlow 化して `uiState` を公開する。`TelemetryLogDetailContent` は `LazyColumn` に、読み上げなしの場合はその理由（保存済みの文言が空なら「文言がないか、音声合成が使えない」、それ以外は「ほかの読み上げを優先した」）、選択したログで読み上げ文言の全文（空の場合は表示しない）、選択したログのテレメトリJSON、一つ前のログがある場合はそのJSONを表示する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-other-log-detail.svg)
<!-- MODULE-GRAPH-END -->
