# manual-readout-list

手動読み上げセットの一覧・依頼・ナビゲーションを担う feature モジュール。デスクトップ版で GT7 を選択中は、最上部に読み上げ音声は PC から再生されることの案内（`:core:designsystem` の `Gt7Ps5PcAudioHint`）を表示する。シミュレーター ID と表示名を受け取り、選択中シミュレーターの保存済みセット一覧を ViewModel で観測する。一覧上部の案内と説明見出し行は固定せず、一覧・グリッド・空状態と一緒にスクロールする。見出し右端の2つのセグメントから選んで標準表示と再生ボタン表示を切り替える設定を保存する。再生ボタン表示は2列固定の大きな再生ボタンタイルで、タップで再生し、長押しすると標準表示と同じ「編集」「削除」メニューを表示する。セットが1件以上あるときは見出し行の下に「Nセット」を表示する（狭い幅で操作部を潰さないため別行）。同じ行の右端に、手動読み上げ全体の開始音を切り替える「開始音 ON/OFF」トグル（スピーカーアイコン付き、既定 OFF）を置き、タップで `SaveManualReadoutStartSoundEnabledUseCase` により保存する。0件のときは行ごと表示しない。ホットキーチップは対応環境で割り当て済みのみ表示する。再生不可または項目なしのタイルは再生できない。末尾の追加タイルはセット0件でも表示する。標準表示では、保存済みセットが0件なら説明シート付きの見出しと、選択中シミュレーター名入りの空状態を表示する。標準表示の空状態・一覧と再生ボタン表示のグリッドは Crossfade で切り替え、最後のセットを削除したときも退場中の一覧は残る。1件以上なら説明見出し行の下に、保存済みセットを1件1行のカードで表示する。各行にはセット名（未設定なら固定番号の「セット N」）と、カテゴリのアイコン・名称・件数をチップで表示する。カテゴリはバーチャルエネルギー・燃料・タイヤ・ブレーキ・タイム・距離・FFB・エンジンの8種で、最初の出現順に集計し、不明なキーは無視する。項目キーが空なら「項目なし」、不明なキーだけなら「N項目」とする。左端の5dpストライプは先頭カテゴリの色、カテゴリなしは outlineVariant。右端の再生ボタンは52dpの塗りつぶし円。再生タイルには、カテゴリごとの「アイコン + カテゴリ名」のチップ（件数なし、項目数の「N項目」表示もなし）を同じ順序で表示し、標準表示と同じ背景画像（同じカテゴリは1枚にまとめる）をタイル全面に左右等分で敷く。画像の上には primary を65%重ねて、アイコン・文字の視認性を保つ。項目なしのタイルは「項目なし」、不明なキーだけのタイルは「N項目」を表示する。標準表示の行の右側には、カテゴリごとに1枚（同じカテゴリの項目は1枚にまとめる）の背景画像を、カテゴリの出現順に横へ等分して表示する。カテゴリ色は `:core:designsystem` の拡張カラー（`KoDriverExtendedColors`）を参照する。右下の「セットを追加」拡張 FAB は標準表示で常時表示し、UUID を ID とする空のセットを`AddManualReadoutSetUseCase` を通じて保存済みセットの末尾へアトミックに追加する。LMU・GT7・ACE・ACR・iRacing の行の右端の ▶ は `RequestManualReadoutUseCase` で `ManualReadoutRequest(simulatorId, setId)` を送る。`canReadSets` は全シミュレーターで true。ACE の対象セットに燃料残量・燃料残り周回数・自己ベストラップ・タイヤ温度・ブレーキ温度・前後車ギャップ、GT7 の対象セットに燃料残量・燃料残り周回数・タイヤ温度・自己ベストラップ、または LMU の対象セットにバーチャルエネルギー残量・燃料残量・タイヤ摩耗・ブレーキ残量・ブレーキ温度・タイヤ温度・自己ベストラップ・バーチャルエネルギーの残り周回数・タイヤ摩耗の残り周回数の項目が含まれる場合は、保存した項目順に現在値の文を「、」でつないだ1イベントとして自動読み上げスイッチに関係なく読み、キュー設定に関係なく手動優先で読み上げる（自動の再生中は停止して先に読み、手動の再生中は末尾へ並べる）。対象項目がないセットは、データの有無に関係なく編集不可の固定文言「読み上げる項目がありません」を開始音付きで読み上げ、手動優先で読み上げ、ログを保存する。セットが見つからない場合は読み上げない。一部の項目が未受信・鮮度切れなら「<項目名>はデータがありません」を連結し、LMU も ACE・GT7 と同様に先頭 `MANUAL_READOUT_SET_ITEM_MAX`（3件）までを開始音付きで読み上げ、手動優先で読み上げ、ログを保存する。行タップで詳細を開く。標準表示では、詳細を開いている行を自動タブと同じ表現（`primary` の枠線と影、`secondaryContainer` の背景）で示す（再生ボタン表示のタイルは変えない）。標準表示では、詳細を開いている行をもう一度タップすると選択を解除して詳細を閉じる（自動タブと同じ。長押しメニューの「編集」は閉じない）。行（再生ボタン表示ではタイル）を長押しすると、右端に揃えた「編集」「削除」メニューを表示する（「編集」は行タップと同じく詳細を開く）。「削除」は確認ダイアログで確定すると `DeleteManualReadoutSetUseCase` でセットを削除する。選択中のセットを削除すると選択が解除され詳細も閉じる。詳細は `ManualReadoutContent` のスロットとして受け取り、詳細モジュールへの依存は持たない。詳細スロットに `canNavigateBack` と `onBack` を渡し、戻るボタンと削除後の通知で一覧に戻る。説明シートでは読み上げ・順番待ち・データがないときの動作・長押しによる編集・削除を説明し（両表示共通）、Windows デスクトップ版のみ（macOS/Linux では表示しない。開発用の[疑似ホットキー](../../docs/build-commands.md)を有効にした場合を除く）ホットキーの説明と、その直下に SimHub 手順書を外部ブラウザで開くリンクを表示する。アプリの「手動」タブから表示され、離脱時に選択は解除せず、他タブから戻ると選択中のセットの詳細を引き続き表示する。選択はシミュレーターごとの ViewModel が保持する。

セット追加（FAB／タイル）と表示切り替え、標準カード内の再生ボタンと再生タイルの再生操作には `ContextClick` の触覚フィードバックを1回返す。再生不可の操作では返さず、選択・長押しのフィードバックと重複させない。選択済みの表示セグメントでは返さない。標準行タップ・長押しメニューの編集・手順書リンクの既存フィードバックは維持する。カテゴリチップは表示専用で、状態の同期や追加アニメーションでは触覚を返さない。`ManualReadoutListPaneHapticTest` で操作ごとの回数と重複しないことを確認する。

再生ボタンのタップ直後に約1.5秒の依頼中表示を出す。再生状態は購読できないため、タップ起点の擬似表示とし、連打すると最後のタップから約1.5秒まで延長する。再生不可のタップでは表示しない。

選択中の「手動」タブを再タップすると、セット選択中は選択を解除して一覧へ戻り、一覧表示中は先頭へアニメーションスクロールする。

Windows デスクトップでは、各セット行の左側にセット名・項目数に続けてホットキーチップを表示する。割り当て済みは `Ctrl+Shift+A` のように修飾キーを Ctrl → Alt → Shift の順で空白なしに連結し、テーマの小さい角丸の枠と太い下辺を持つキーキャップ風に表示し、未割り当ては薄い枠の「未設定」を表示する。割り当て済みのセットでOS側の登録が競合または失敗しているときは、一覧が登録状態を購読し、チップを赤枠の「⚠ Ctrl+Shift+A 競合」に切り替える（再生ボタン表示のタイルも同じ）。詳細を開かなくても競合に気づけるようにするためで、再試行は従来どおり詳細画面で行う。非対応環境ではチップを表示しない。

## 主要なファイルの役割

- `ManualReadoutContent.kt`: Adaptive scaffold の list/detail 切り替え・戻る操作。選択は一覧 ViewModel の UiState から同期する。

- `ManualReadoutListUiState.kt` / `ManualReadoutListViewModel.kt`: 保存済みセット一覧を `StateFlow` で提供し、空のセットを追加・保存し、シミュレーター ID とセット ID を指定した読み上げ依頼を送る。
- `ManualReadoutListModule.kt`: `named(simulatorId)` の Repository を使う ViewModel の Koin 登録。
- `ManualReadoutListViewModelTest.kt` / `ManualReadoutListModuleTest.kt`: 空一覧・一覧更新・末尾への追加保存・全シミュレーターの観測・保存・読み上げ依頼の Repository 解決を確認する JVM テスト。
- `ManualReadoutListPaneWiringTest.kt`: `ManualReadoutContent` がシミュレーターごとの選択を保持し、離脱後の再表示でも詳細を表示することを確認する JVM テスト。
- `ManualReadoutListPane.kt` / `ManualReadoutPlayTile.kt` / `ManualReadoutSetRow.kt` / `ManualReadoutHotkeyChip.kt` / `ManualReadoutHintSheet.kt` / `ManualReadoutHeaderControls.kt`: 一覧 UI を責務ごとに分割したファイル群。Pane が一覧本体と追加 FAB／タイル、PlayTile が再生タイル、SetRow が標準行と両表示共通の長押しメニュー・削除確認、HotkeyChip がホットキーチップ、HintSheet が説明シート、HeaderControls が表示切り替えセグメントを持つ。全体として、手動読み上げセット一覧の見出し（表示切り替えセグメント・セット数）・保存済みセットの行・再生ボタンの2列グリッド・説明シート・空状態・セット追加 FAB／タイルを表示する UI。タップ直後に約1.5秒の依頼中表示を出す（再生状態は購読できないためタップ起点の擬似表示）。
- ホットキー説明と行のチップの表示に使う対応判定（Windows デスクトップのみ true）は `:core:manual-readout-domain` の `kurou.kodriver.domain.manualreadout.util.isManualReadoutHotkeySupported` を参照する。
- `src/commonMain/composeResources/values/strings.xml`: 見出し・セットのタイトルと項目数・読み上げボタン・説明シート・空状態・セット追加 FAB の表示文言。
- `ManualReadoutHotkeyLabel.kt` / `ManualReadoutHotkeyLabelTest.kt`: 一覧専用のラベル生成と、全修飾キー・英数字・未割り当て・範囲外コードの検証。
- `ManualReadoutListPaneRequestFeedbackTest.kt`: 両表示の依頼中表示・約1.5秒後の復帰・連打時の延長・項目なしの標準表示での表示と、長押しメニューの編集時・再生不可時に表示しないことを確認する JVM テスト。
- `ManualReadoutListPaneHeaderTest.kt`: 表示切り替えセグメントの選択状態・未選択側だけの切り替え通知と、セット数の表示・更新・0件時の非表示を確認する JVM テスト。
- `ManualReadoutListPaneTest.kt`: 再生タイルの再生・無効状態・長押しメニューの編集・削除・追加タイル・空グリッド、およびホットキーチップの割り当て済み・未設定・非対応時の表示分岐と、Content のセット追加 FAB の表示とクリック・見出し・空状態の表示分岐・複数セットのタイトルと項目数・読み上げボタンの有効/無効状態とセット ID の送信・ヘルプの表示とホットキー説明の表示分岐を確認する JVM テスト。
- `ManualReadoutListPaneScreenshotTest.kt`: 再生ボタン表示（割り当て済みチップ付き）、見出し・セット追加 FAB 付きの空状態・読み上げボタンが有効な LMU の保存済みセット一覧と説明シート（ホットキーあり・なし）を確認する Desktop/JVM 向けスクリーンショットテスト。
- `ManualReadoutListPaneHotkeyProblemScreenshotTest.kt`: ホットキーの登録が競合・失敗したセットのチップ（赤枠の「⚠ … 競合」）を、標準表示と再生ボタン表示で、正常なセットと並べて確認する Desktop/JVM 向けスクリーンショットテスト。
- `ManualReadoutHintSheetContentScreenshotTest.kt`: Android 版の説明シート（ホットキーの説明なし）を確認する Android 向けスクリーンショットテスト。Windows デスクトップ版と表示内容が異なるため追加している。

手動の「燃料残り周回数」の仕様は [`core/lmu-windows-domain/README.md`](../../core/lmu-windows-domain/README.md) を参照。

手動の「クラス内前後車とのギャップ」の仕様は [`core/lmu-windows-domain/README.md`](../../core/lmu-windows-domain/README.md) を参照。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-manual-readout-list.svg)
<!-- MODULE-GRAPH-END -->

LMU の手動「燃料残量」の仕様は [`feature/lmu-windows-narrator/README.md`](../../feature/lmu-windows-narrator/README.md) を参照。

手動ブレーキ残量の仕様は [`feature/lmu-windows-narrator/README.md`](../../feature/lmu-windows-narrator/README.md) を参照。

## 対応項目一覧

| シミュレーター | 項目 | 一覧での保存キー | 開始音・優先度・ログのキー |
| --- | --- | --- | --- |
| LMU Windows | バーチャルエネルギー残量 | `RemainingVirtualEnergy.Root` | `RemainingVirtualEnergy.Root` |
| LMU Windows | 燃料残量 | `RemainingFuel.Root` | `RemainingFuel.Root` |
| LMU Windows | タイヤ摩耗 | `TyreWear.Root` | `TyreWear.Root` |
| LMU Windows | ブレーキ残量 | `BrakeWear.Root` | `BrakeWear.Root` |
| LMU Windows | ブレーキ温度 | `BrakeTemperature.Root` | `BrakeTemperature.Root` |
| LMU Windows | タイヤ温度 | `TyreTemperature.Root` | `TyreTemperature.Root` |
| LMU Windows | 自己ベストラップ | `MyBestLap.Root` | `MyBestLap.Root` |
| LMU Windows | バーチャルエネルギーの残り周回数 | `PitTiming.VirtualEnergy` | `PitTiming.Root` |
| LMU Windows | タイヤ摩耗の残り周回数 | `PitTiming.TyreWear` | `PitTiming.Root` |
| LMU Windows | 燃料残り周回数 | `RemainingFuel.Laps` | `RemainingFuel.Root` |
| LMU Windows | クラス内前後車とのギャップ | `ClassCarGap.Root` | `VehicleApproach.Root` |
| LMU Windows | FFB出力 | `FfbClipping.Root` | `FfbClipping.Root` |
| GT7 PS5 | 燃料残量 | `RemainingFuel.Root` | `RemainingFuel.Root` |
| GT7 PS5 | 燃料残り周回数 | `RemainingFuelLaps.Root` | `RemainingFuel.Root` |
| GT7 PS5 | タイヤ温度 | `TyreTemperature.Root` | `RemainingFuel.Root` |
| GT7 PS5 | 自己ベストラップ | `MyBestLap.Root` | `RemainingFuel.Root` |
| ACE Windows | 燃料残量 | `RemainingFuel.Root` | `RemainingFuel.Root` |
| ACE Windows | 燃料残り周回数 | `RemainingFuelLaps.Root` | `RemainingFuelLaps.Root` |
| ACE Windows | 自己ベストラップ | `MyBestLap.Root` | `MyBestLap.Root` |
| ACE Windows | タイヤ温度 | `TyreTemperature.Root` | `TyreTemperature.Root` |
| ACE Windows | ブレーキ温度 | `BrakeTemperature.Root` | `BrakeTemperature.Root` |
| ACE Windows | 前後車ギャップ | `CarGap.Root` | `VehicleApproach.Root` |
| ACR Windows | ブレーキ温度 | `BrakeTemperature.Root` | `BrakeTemperature.Root` |
| ACR Windows | タイヤ空気圧 | `TyrePressure.Root` | `TyrePressure.Root` |
| ACR Windows | 残り距離 | `RemainingDistance.Root` | `RemainingDistance.Root` |
| iRacing Windows | 燃料残量 | `RemainingFuel.Root` | `RemainingFuel.Root` |
| iRacing Windows | 燃料残り周回数 | `RemainingFuelLaps.Root` | `RemainingFuelLaps.Root` |
| iRacing Windows | 自己ベストラップ | `MyBestLap.Root` | `MyBestLap.Root` |
| iRacing Windows | エンジン警告 | `EngineWarning.Root` | `EngineWarning.Root` |
| iRacing Windows | インシデントポイント | `IncidentPoint.Root` | `IncidentPoint.Root` |
| iRacing Windows | FFB出力 | `FfbClipping.Root` | `FfbClipping.Root` |

- LMU の開始音・優先度・ログのキーは、先頭の対応項目から決まる。`PitTiming.VirtualEnergy`・`PitTiming.TyreWear` は `PitTiming.Root`、`RemainingFuel.Laps` は `RemainingFuel.Root`、`ClassCarGap.Root` は `VehicleApproach.Root` を使う。それ以外は先頭項目自身の `Root` を使い、対応項目がない場合は `RemainingVirtualEnergy.Root` を使う。
- ACE と ACR も LMU と同様に、先頭の対応項目から決まる（表の「開始音・優先度・ログのキー」列。ACE の `CarGap.Root` は `VehicleApproach.Root`、それ以外は項目自身の `Root`）。対応項目がない場合は、ACE は `RemainingFuel.Root`、ACR は `BrakeTemperature.Root` を使う。ACR の「残り距離」の仕様は `docs/readout-item-key-wiring/manual-readout.md` を参照。
- GT7 は、表の「開始音・優先度・ログのキー」列を固定のキーとして使う（`RemainingFuel.Root` 固定）。
- 項目の既定文言（定数名）・データなし文言・プレースホルダーは `feature/manual-readout-detail/README.md` の項目カタログを参照する。

## 仕様（合意済み）

- 位置: 「自動読み上げ」と「ログ」の間。LMU (Win)・ACE・ACR・iRacing・GT7 の全シミュレーター、Windows版と Android版の両方に出す。
- 一覧の1行が1セット（1つのキーに複数の項目）。行の▶をタップすると読み上げ、行のそれ以外は詳細（編集）を開く。セットの初期状態は空。
- 標準の行一覧では ↑↓ キーで行単位にフォーカスを移動する（`:core:designsystem` の `ListRowKeyboardNavigation` を使用）。
- 2列の再生ボタン一覧では ↑↓←→ キーでタイル間を移動する（`ListGridKeyboardNavigation` を使用）。末尾の「セットを追加」タイルも移動先に含む。
- 計算と読み上げは各 Narrator が担当し、タブとホットキーは「このセットを読んで」という依頼を出すだけ。蓄積値を使う読み上げ（ピットタイミング等）にも対応する。
- 自動読み上げの ON/OFF とは無関係に読む。自動警告の「読み上げ済み」状態は変えない。
- 文言は編集できる。4輪ある項目は1輪。開始音は鳴らす。データが無い時は「データがありません」と読む。
- 手動を常に最優先にする。自動の再生中は停止して手動を先に読み、手動の再生中は末尾に並べる。手動の再生中に来た自動読み上げは、キュー無効なら破棄し、有効なら手動の後ろに並べる（緊急警告の例外は設けない）。テレメトリログにもオーバーレイにも出す。
- ホットキー（Windowsのみ）: 修飾キーは Ctrl+Alt（初期値）・Ctrl+Shift・Alt+Shift の3種類からセットごとに選ぶ ＋ 数字か英字（Fキーは使わない）。キーを割り当てないセットも作れる。競合判定は「修飾キー＋キー」の組み合わせ単位で、同じ組み合わせは選べないようにする。登録状態（競合/再試行）をセットの詳細画面に表示する。
- 保存はシミュレーターごと。Windows版と Android版は端末ごとのローカル保存なので、OS別のキー分けなどの実装は不要。

- 保存先は `manual_readout_set_preferences_${simulator.id}.pb`。
- おすすめセット・Android の運転中モード・セット数の上限・ログ上での手動/自動の区別は別フェーズ（未実装）。
- 現状は LMU のバーチャルエネルギー残量・燃料残量・タイヤ摩耗・ブレーキ残量・ブレーキ温度・タイヤ温度・自己ベストラップ・バーチャルエネルギーの残り周回数・タイヤ摩耗の残り周回数に対応済み。GT7 は「燃料残量」「燃料残り周回数」「タイヤ温度」「自己ベストラップ」に対応済み。セット内の保存文言（既定は「燃料は残り{percent}%」）に現在の整数％を埋め、未受信・受信から5秒超は「燃料残量はデータがありません」を読む。対応項目なしの固定文言と常時キュー追加・ログ保存は維持する。ACE は「燃料残量」「燃料残り周回数」「自己ベストラップ」「タイヤ温度」「ブレーキ温度」「前後車とのギャップ」に対応済み（自己ベストのみ鮮度判定なし）。周回数は `AceWindowsRemainingFuelLapsData.remainingLaps` の整数部を使い、未受信・鮮度切れ・不正値は「燃料残り周回数はデータがありません」を読む。既存の `RemainingFuel.Root` キーを手動項目に使い、受信から5秒以内の `remainingPercent` を四捨五入した整数％で読む。未受信・鮮度切れ・不正値なら「燃料残量はデータがありません」を読む。

手動ブレーキ温度は `BrakeTemperature.Root` に対応し、`LmuWindowsBrakeTemperatureData.wheels` の有限値で最も高温の輪と、その温度を四捨五入した整数℃を、既定文言「{wheel}のブレーキ温度は{celsius}℃」へ置換する（`{wheel}` は輪名。値は `LmuWindowsManualReadoutValue.WheelCelsius`）。未受信・受信から5秒超・空の wheels はデータ無しとして扱う。セットの保存順に他項目と連結し、先頭項目の開始音と常時キュー追加を使う。自動過熱警告の前回値・警告済み状態は変更しない。

手動タイヤ温度は `TyreTemperature.Root` に対応し、`LmuWindowsTyreCarcassTemperatureData.wheels` の有限値で最も高温の輪と、そのカーカス温度を四捨五入した整数℃を、既定文言「{wheel}のタイヤ温度は{celsius}℃」へ置換する（`{wheel}` は輪名。値は `LmuWindowsManualReadoutValue.WheelCelsius`）。未受信・受信から5秒超・空の wheels はデータ無しとして扱う。セットの保存順に他項目と連結し、先頭項目の開始音と常時キュー追加を使う。自動過熱・低温警告の前回値・警告済み状態は変更しない。

手動自己ベストラップは `LmuWindowsReadoutItemKey.MyBestLap.Root.value` に対応し、セッションの `timing.bestLapTimeMs` を読む。既定文言は `LMU_WINDOWS_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT`（「自己ベストラップ {laptime}」）。既存の `formatLmuWindowsMyBestLapReadoutText` で `{laptime}` を「1分23秒456」形式に置換する。未受信・最後の受信から `NARRATOR_CURRENT_VALUE_MAX_AGE_MS`（5秒）超・0以下はデータ無しとし、複数項目では「自己ベストラップはデータがありません」を連結。自動の `MyBestLap.Root` / `DetailEnabled` スイッチとは独立し、`determineMyBestLap`・`personalBestMs` の自動更新判定の状態は変更しない。保存順に連結した1イベントを手動優先で読み上げ、開始音・優先度・ログには先頭項目のキーを使う。

手動バーチャルエネルギー残り周回数は `LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value` に対応し、蓄積済みの `pitTimingVirtualEnergy.trackingState` から `(currentValue / lastValidLapConsumption).toInt()` で算出する。既定文言は `LMU_WINDOWS_MANUAL_READOUT_VIRTUAL_ENERGY_LAPS_TEXT_DEFAULT`（「バーチャルエネルギーは残り約{laps}周」）で、1周以上なら `formatLmuWindowsPitTimingReadoutText` で置換し、0周なら固定文言「バーチャルエネルギーは残り1周未満」を読む。蓄積前（`currentLap == -1`）、消費量が null・0以下、算出結果が負、最新エネルギーが未受信・受信から5秒超の場合はデータ無しとし、複数項目では「バーチャルエネルギーの残り周回数はデータがありません」を連結。自動のスイッチ・閾値・ベストラップ経過時間には依存せず、追跡状態・自動判定状態（`pitTimingVirtualEnergy.lastAnnouncedLaps` 等）は変更しない。保存順の1イベントを手動優先で読み上げ、先頭がこの項目なら開始音・優先度・ログには `PitTiming.Root` を使う。タイヤ摩耗の残り周回数は別項目として扱う。

手動タイヤ摩耗残り周回数は `LmuWindowsReadoutItemKey.PitTiming.TyreWear.value`（項目名「タイヤ摩耗の残り周回数」）に対応し、蓄積済みの `pitTimingTyreWear.trackingState` からエネルギーと同じ式で算出する（共通の private ヘルパーを `manualPitTimingTyreWearRemainingLaps` から呼ぶ）。既定文言は `LMU_WINDOWS_MANUAL_READOUT_TYRE_WEAR_LAPS_TEXT_DEFAULT`（「タイヤは残り約{laps}周」）で、1周以上なら `formatLmuWindowsPitTimingReadoutText` で置換し、0周なら固定文言「タイヤは残り1周未満」を読む（空欄テンプレートなら0周でも空文字）。蓄積前・消費量が null・0以下・非有限、算出結果が負、最新タイヤ摩耗が未受信・受信から5秒超の場合はデータ無しとし、`PitTiming.Root` を開始音・優先度・ログに使う。バーチャルエネルギーの残り周回数とは別項目で、既存の「タイヤ摩耗」(%) 項目とも別。

GT7 の燃料残り周回数は保存文言（既定「燃料は残り約{laps}周」）に、燃料追跡の平均消費から推定した整数周回数を埋める。
自動読み上げが無効でも追跡し、しきい値・重複抑止・周回内タイミングに関係なく読む。
0周以下は「燃料は残り1周未満」、推定不能・未受信・受信から5秒超は「燃料残り周回数はデータがありません」。
空欄の項目は値の有無にかかわらず連結しない。

GT7 の手動「タイヤ温度」は `TyreTemperature.Root` を使い、`currentMaxTyreTemperatureCelsius(telemetry)` で
4輪の有限値の最高温度を `roundToInt()` した整数℃を取得する。未受信・5秒超・全輪が非有限値または0（取得不能）は
「タイヤ温度はデータがありません」。既定文言は `GT7_PS5_MANUAL_READOUT_TYRE_TEMPERATURE_TEXT_DEFAULT`
（「{wheel}のタイヤ温度は{celsius}℃」）で、既存の GT7 用フォーマッターとプレースホルダー検証を使う。
詳細のカテゴリはタイヤ、プレビューはフロントレフト90℃。空文言は読まず、自動のしきい値・ヒステリシス・重複抑止・
スイッチ判定は適用しない。最大3項目を「、」で連結し、開始音・ログのキーは `RemainingFuel.Root` を維持する。

GT7 の手動「自己ベストラップ」は `MyBestLap.Root` を使い、`currentBestLapTimeMs(telemetry)` でテレメトリの
`bestLapTimeMs`（ms）を取得する。未受信・5秒超・0以下（未確定）は「自己ベストラップはデータがありません」。
既定文言は `GT7_PS5_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT`（「自己ベストラップ {laptime}」）で、
既存の `Gt7Ps5MyBestLap` を手動文言を `resolvedText` に指定して再利用し、既存の GT7 用フォーマッターと
プレースホルダー検証を使う。詳細のカテゴリはタイム、プレビューは83456ms。空文言は読まず、自動の
`determineMyBestLap` の状態（personalBestMs 等）は変更しない。開始音・ログのキーは `RemainingFuel.Root` を維持する。

セット名は詳細画面でインライン編集できる（最大20文字、重複可）。未設定時は作成時に採番された固定番号による「セット N」を表示する。未採番（0）のセットは一覧上の位置を使う。削除しても他の採番済みセットの番号は変わらない。
名前は表示専用で、読み上げ文には含めない。ACE・ACR・LMU・GT7 共通仕様。

項目選択肢は詳細側の `manualReadoutItemKeys(simulatorId)` から取得するため、一覧側にシミュレーター別の候補は持たない。
ACE の空セット追加・詳細遷移・一覧の ▶ の配線は既存経路を使う。

ACE の手動項目は `RemainingFuel`、`RemainingFuelLaps`、`MyBestLap`、`TyreTemperature`、`BrakeTemperature`、`CarGap` の順。
手動「タイヤ温度」は既存の `AceWindowsReadoutItemKey.TyreTemperature.Root` を使い、
`currentMaxTyreTemperature` で `AceWindowsTyreCarcassTemperatureData.wheels` の有限かつ0より大きい
最高値の輪と、その温度を四捨五入した整数℃（`ManualReadoutValue.WheelCelsius`）を取得する。未受信・受信から5秒超・有効な温度なし・ACE以外への切り替え後は
「タイヤ温度はデータがありません」を読む。既定文言は `ACE_WINDOWS_MANUAL_READOUT_TYRE_TEMPERATURE_TEXT_DEFAULT`
（「{wheel}のタイヤ温度は{celsius}℃」）。自動過熱警告と同じ `formatAceWindowsTyreOverheatReadoutText` と
`findUnknownAceWindowsTyreOverheatReadoutPlaceholders` を使い（`{wheel}` は最高温の輪名）、詳細画面ではタイヤカテゴリ、プレビューはフロントレフト90℃。
`AceWindowsTyreTemperatureCurrentValue` の本文をセットの保存順に連結し、空欄は読み上げない。
自動過熱警告のしきい値・ヒステリシス・スイッチ判定は適用せず、警告状態も変更しない。
開始音とログには既存の `RemainingFuel.Root` を使い、手動優先で読み上げる。

手動「ブレーキ温度」は既存の `AceWindowsReadoutItemKey.BrakeTemperature.Root` を使い、
`currentMaxBrakeTemperature` で `AceWindowsBrakeTemperatureData.wheels` の有限かつ0より大きい
最高値の輪と、その温度を四捨五入した整数℃（`ManualReadoutValue.WheelCelsius`）を取得する。未受信・受信から5秒超・有効な温度なし・ACE以外への切り替え後は
「ブレーキ温度はデータがありません」を読む。既定文言は `ACE_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT`
（「{wheel}のブレーキ温度は{celsius}℃」）。詳細画面ではブレーキカテゴリ、プレビューはフロントレフト500℃。
自動過熱警告のしきい値・ヒステリシス・スイッチ判定は適用せず、警告状態も変更しない。
開始音とログには他の ACE 手動項目と同じ `RemainingFuel.Root` を使う。

ACR の手動「タイヤ空気圧」は `AcrWindowsReadoutItemKey.TyrePressure.Root` を使い、`AcrWindowsVehicleData.tyrePressures` の有限値のうち
最も空気圧が低い輪の輪名と値（四捨五入した整数 kPa）を読む（ブレーキ温度は最も高温の輪）。未受信・鮮度切れ・有限値なしは「タイヤ空気圧はデータがありません」を読む。
既定文言は `ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT`（「{wheel}のタイヤ空気圧は{kpa}キロパスカル」）。
詳細画面ではタイヤカテゴリ、プレビューはフロントレフト190 kPa。自動の低下・上昇警告の閾値・状態は適用も変更もしない。

手動「前後車ギャップ」は新設の `AceWindowsReadoutItemKey.CarGap.Root`（`ace_windows_auto_car_gap`）を使う手動専用の1項目で、
自動読み上げのスイッチ・保存設定は持たない（LMU の `ClassCarGap.Ahead` / `Behind` とは違い前後を1項目にまとめる）。
`AceWindowsCarGapRepository` の `AceWindowsCarGapData`（前車・後車との符号付き秒数）を `ObserveAceWindowsCarGapUseCase` 経由で受信し、
受信から5秒以内のものを `AceWindowsManualReadoutItem.gap` に渡す。未受信・鮮度切れ・ACE以外への切り替え後は
「前後車とのギャップはデータがありません」を読む。既定文言は `ACE_WINDOWS_MANUAL_READOUT_CAR_GAP_TEXT_DEFAULT`
（「前方{ahead}秒、後方{behind}秒」）で、`formatAceWindowsCarGapReadoutText` が `{ahead}` `{behind}` を単位なしの数値（例「1.5」「2.3」）に置換する。
秒数は符号を無視した絶対値を小数1桁に丸める。0・小数1桁で0になる値・非有限値は節全体（「前方{ahead}秒」「後方{behind}秒」）を「前方車なし」「後方車なし」に置換する。節を含まない文言（例「{ahead}と{behind}」）では、車なし時のプレースホルダーを「なし」に置換する。
`findUnknownAceWindowsCarGapReadoutPlaceholders` で `{ahead}` `{behind}` 以外を未知として検出し、詳細画面の挿入チップは
「前方{ahead}秒、後方{behind}秒」をまとめて挿入する。詳細画面のカテゴリはタイム、プレビューは前方1.5秒・後方2.3秒（既定文言）。
`AceWindowsCarGapCurrentValue` の本文をセットの保存順に連結し、空欄は読み上げない。
読み上げ時の開始音とログには他の ACE 手動項目と同じ `RemainingFuel.Root` を使い、試聴の開始音には `VehicleApproach.Root` を使う（`AceWindowsCarGapCurrentValue.readoutItemKey`・定義の `eventKey`）。ACE の共有メモリはクラス情報を持たず、マルチクラスレースもないため、
クラス内かどうかは区別しない。

対応シミュレーターの判定（`canReadManualReadoutSets`）・項目カテゴリ・SimHub 案内の表示有無は、
`ReadoutItemKeyRegistry` に登録された `ManualReadoutSimulatorSpec` から引く（詳細は `core/domain/README.md`）。
新しいシミュレーターの追加は、そのドメインモジュールの `*ReadoutItemKeys.kt` へ spec を渡すだけでよく、一覧側の変更は不要。
テストでは事前に各 `register*ReadoutItemKeys()`（`registerAllManualReadoutSimulators()`）を呼ぶ。
