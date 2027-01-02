# other-log-list

記録済みテレメトリログの一覧画面を提供する feature モジュール。一覧は選択中のシミュレーターのログのみを表示する。

## 主要なファイルの役割

- `OtherLogListPane.kt`: ログ一覧のUI。
- `OtherLogListItem.kt`: 一覧の1行と、読み上げ経路バッジ・結果アイコンの対応付け。
- `TelemetryLogNarrationOutcomeHint.kt`: 読み上げ結果のヒント行とボトムシートの内容。
- `TelemetryLogTimeFormat.kt`: ログの時刻の整形。
- `OtherLogListPaneHost.kt` の `OtherLogListPaneHost`: 一覧だけを `DetailPaneScaffold` に載せる、その他タブの詳細ペイン用の Composable。ログをタップすると `ModalBottomSheet` に呼び出し側から渡された `detailContent(logId)` でログ詳細を表示する（`app:shared` が `:feature:other-log-detail` の `OtherLogDetailContent` を渡す）。項目の長押しは使わず、フィードバック送信・削除は右端のメニューボタンから行う。個別削除の確認ダイアログと結果スナックバーも持つ。「フィードバック送信」は `onFeedbackClick(logId)` で呼び出し側へ通知する（`app:shared` が `OtherListViewModel.selectFeedbackItem` へ接続する）。`:feature:other-list` の「ログを表示」から `app:shared` 経由で表示する。
- `OtherLogListViewModel.kt`: ログ一覧・選択中ログ・削除確認ダイアログ表示状態などを `StateFlow` で公開する。
- `OtherLogListFlow.kt`: ログ一覧と画面内状態を合成する冷たい `Flow<OtherLogListUiState>` を提供する。
- `ObserveSelectedSimulatorTelemetryLogsUseCase.kt`: 選択中のシミュレーターを `:core:telemetry-log-domain` の `ObserveTelemetryLogsUseCase` に渡し、切り替えに追従する、この feature 固有のUseCase。絞り込みと作成日時の降順の並べ替えはDB側で行う。
- `OtherLogListModule.kt`: この feature の Koin モジュール定義。
- `TelemetryLogDeleteConfirmDialog.kt`: 個別ログ削除時の確認ダイアログ。
- `ReadoutItemDisplayName.kt`: ログに紐づく `ReadoutItemKey` の表示名変換。

## 読み上げた文言の表示

一覧の各行は、時刻に続けて読み上げた文言（`narratedText`）を「時刻・文言」の1行で表示し、長い文言は省略する。文言が空のログは時刻だけを表示する。全文はログ詳細で確認できる。

## 読み上げ結果（NarrationOutcome）の表示

一覧の各行は、`:core:telemetry-log-domain` の `NarrationOutcome` に応じて末尾のアイコン・アクセシビリティ用の説明・前景色を切り替える。

ログが1件以上ある場合、一覧の先頭に「読み上げ結果」のヒント行を表示する。ヘルプボタンを押すとボトムシートが開き、4種類の結果と3種類の読み上げ経路（計7項目）の説明を確認できる。ログがない場合は既存の空状態を表示し、ヒント行は表示しない。

| `NarrationOutcome` | アイコン | contentDescription | 前景色 |
| --- | --- | --- | --- |
| `QUEUED` | `Icons.AutoMirrored.Filled.PlaylistAdd` | キュー経由で再生 | 通常 |
| `SPOKEN` | `Icons.AutoMirrored.Filled.VolumeUp` | 通常再生 | 通常 |
| `INTERRUPTED` | `Icons.Filled.PlaylistRemove` | 割り込み再生 | 通常 |
| `SKIPPED` | `Icons.Filled.VolumeOff` | 読み上げなし | `SKIPPED_CONTENT_ALPHA`（0.38）で減光 |

結果アイコンの左隣に、`NarrationSource.AUTO` は `Icons.Default.HeadsetMic`（自動読み上げ）、`MANUAL` は `Icons.Default.TouchApp`（手動読み上げ）、`VOICE` は `Icons.Default.Mic`（音声認識読み上げ）の丸い経路バッジを表示する。自動は無彩色、手動は暖色（tertiaryContainer）、音声認識は primaryContainer とし、選択中は選択行に合わせた配色に切り替える。`SKIPPED` ではバッジの背景・アイコンも減光する。

4つの値は `:core:narrator` の `speakWithPriority` が分岐する4経路と1対1に対応する。`QUEUED` はキュー再生が有効なら再生中の読み上げの有無にかかわらず記録され、即時再生か待機かは区別しない。`SPOKEN` は「キュー再生が無効で、再生中の読み上げがなかったためそのまま読み上げた」ケースで、キュー再生を無効にしている場合はこれが最も多い。`INTERRUPTED` は再生中の読み上げを実際に止めた場合のみを指す。

`SKIPPED` は「読み上げ条件は整ったが、キュー再生が無効で優先度に負けたため読み上げされなかった」ことを表す。実際には音が鳴っていないため、`feature:auto-readout-list` の OFF 項目と同じ減光表現（アルファ 0.38）を使い、読み上げ済みの行と区別する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-other-log-list.svg)
<!-- MODULE-GRAPH-END -->
