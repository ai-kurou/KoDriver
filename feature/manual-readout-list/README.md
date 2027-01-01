# manual-readout-list

手動読み上げセットの一覧・依頼・ナビゲーションを担う feature モジュール。デスクトップ版で GT7 を選択中は、最上部に読み上げ音声は PC から再生されることの案内（`:core:designsystem` の `Gt7Ps5PcAudioHint`）を表示する。シミュレーター ID と表示名を受け取り、選択中シミュレーターの保存済みセット一覧を ViewModel で観測する。一覧上部の案内と説明見出し行は固定せず、一覧・グリッド・空状態と一緒にスクロールする。見出し右端の2つのセグメントから選んで標準表示と再生ボタン表示を切り替える設定を保存する。再生ボタン表示は2列固定の大きな再生ボタンタイルで、タップで再生し、長押しすると標準表示と同じ「編集」「削除」メニューを表示する。セットが1件以上あるときは見出し行の下に「Nセット」を表示する（狭い幅で操作部を潰さないため別行）。同じ行の右端に、手動読み上げ全体の開始音を切り替える「開始音 ON/OFF」トグル（スピーカーアイコン付き、既定 OFF）を置き、タップで `SaveManualReadoutStartSoundEnabledUseCase` により保存する。0件のときは行ごと表示しない。ホットキーチップは対応環境で割り当て済みのみ表示する。再生不可または項目なしのタイルは再生できない。末尾の追加タイルはセット0件でも表示する。標準表示では、保存済みセットが0件なら説明シート付きの見出しと、選択中シミュレーター名入りの空状態を表示する。標準表示の空状態・一覧と再生ボタン表示のグリッドは Crossfade で切り替え、最後のセットを削除したときも退場中の一覧は残る。1件以上なら説明見出し行の下に、保存済みセットを1件1行のカードで表示する。各行にはセット名（未設定なら固定番号の「セット N」）と、カテゴリのアイコン・名称・件数をチップで表示する。カテゴリはバーチャルエネルギー・燃料・タイヤ・ブレーキ・タイム・距離・FFB・エンジン・インシデントの9種で、最初の出現順に集計し、不明なキーは無視する。項目キーが空なら「項目なし」、不明なキーだけなら「N項目」とする。左端の5dpストライプは先頭カテゴリの色、カテゴリなしは outlineVariant。右端の再生ボタンは52dpの塗りつぶし円。再生タイルには、カテゴリごとの「アイコン + カテゴリ名」のチップ（件数なし、項目数の「N項目」表示もなし）を同じ順序で表示し、標準表示と同じ背景画像（同じカテゴリは1枚にまとめる）をタイル全面に左右等分で敷く。画像の上には primary を65%重ねて、アイコン・文字の視認性を保つ。項目なしのタイルは「項目なし」、不明なキーだけのタイルは「N項目」を表示する。標準表示の行の右側には、カテゴリごとに1枚（同じカテゴリの項目は1枚にまとめる）の背景画像を、カテゴリの出現順に横へ等分して表示する。カテゴリ色は `:core:designsystem` の拡張カラー（`KoDriverExtendedColors`）を参照する。右下の「セットを追加」拡張 FAB は標準表示で常時表示し、UUID を ID とする空のセットを`AddManualReadoutSetUseCase` を通じて保存済みセットの末尾へアトミックに追加する。LMU・GT7・ACE・ACR・iRacing の行の右端の ▶ は `RequestManualReadoutUseCase` で `ManualReadoutRequest(simulatorId, setId)` を送る。`canReadSets` は全シミュレーターで true。対象セットに[対応項目](../../docs/readout-item-key-wiring/manual-readout.md)が含まれる場合は、保存した項目順に現在値の文を「、」でつないだ1イベントとして自動読み上げスイッチに関係なく読み、キュー設定に関係なく手動優先で読み上げる（自動の再生中は停止して先に読み、手動の再生中は末尾へ並べる）。対象項目がないセットは、データの有無に関係なく編集不可の固定文言「読み上げる項目がありません」を開始音付きで読み上げ、手動優先で読み上げ、ログを保存する。セットが見つからない場合は読み上げない。一部の項目が未受信・鮮度切れなら「<項目名>はデータがありません」を連結し、どのシミュレーターも先頭 `MANUAL_READOUT_SET_ITEM_MAX`（3件）までを開始音付きで読み上げ、手動優先で読み上げ、ログを保存する。行タップで詳細を開く。標準表示では、詳細を開いている行を自動タブと同じ表現（`primary` の枠線と影、`secondaryContainer` の背景）で示す（再生ボタン表示のタイルは変えない）。標準表示では、詳細を開いている行をもう一度タップすると選択を解除して詳細を閉じる（自動タブと同じ。長押しメニューの「編集」は閉じない）。行（再生ボタン表示ではタイル）を長押しすると、右端に揃えた「編集」「削除」メニューを表示する（「編集」は行タップと同じく詳細を開く）。「削除」は確認ダイアログで確定すると `DeleteManualReadoutSetUseCase` でセットを削除する。選択中のセットを削除すると選択が解除され詳細も閉じる。詳細は `ManualReadoutContent` のスロットとして受け取り、詳細モジュールへの依存は持たない。詳細スロットに `canNavigateBack` と `onBack` を渡し、戻るボタンと削除後の通知で一覧に戻る。説明シートでは読み上げ・順番待ち・データがないときの動作・長押しによる編集・削除を説明し（両表示共通）、Windows デスクトップ版のみ（macOS/Linux では表示しない。開発用の[疑似ホットキー](../../docs/build-commands.md)を有効にした場合を除く）ホットキーの説明と、その直下に SimHub 手順書を外部ブラウザで開くリンクを表示する。アプリの「手動」タブから表示され、離脱時に選択は解除せず、他タブから戻ると選択中のセットの詳細を引き続き表示する。選択はシミュレーターごとの ViewModel が保持する。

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


<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-manual-readout-list.svg)
<!-- MODULE-GRAPH-END -->

項目ごとの対応キー・データ源・既定文言・開始音のキーは [`docs/readout-item-key-wiring/manual-readout.md`](../../docs/readout-item-key-wiring/manual-readout.md) を参照する。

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
- おすすめセット・Android の運転中モード・セット数の上限は別フェーズ（未実装）。

セット名は詳細画面でインライン編集できる（最大20文字、重複可）。未設定時は作成時に採番された固定番号による「セット N」を表示する。未採番（0）のセットは一覧上の位置を使う。削除しても他の採番済みセットの番号は変わらない。
名前は表示専用で、読み上げ文には含めない。全シミュレーター共通仕様。

項目選択肢は詳細側の `manualReadoutItemKeys(simulatorId)` から取得するため、一覧側にシミュレーター別の候補は持たない。
ACE の空セット追加・詳細遷移・一覧の ▶ の配線は既存経路を使う。

対応シミュレーターの判定（`canReadManualReadoutSets`）・項目カテゴリ・SimHub 案内の表示有無は、
`ReadoutItemKeyRegistry` に登録された `ManualReadoutSimulatorSpec` から引く（詳細は `core/domain/README.md`）。
新しいシミュレーターの追加は、そのドメインモジュールの `*ReadoutItemKeys.kt` へ spec を渡すだけでよく、一覧側の変更は不要。
テストでは事前に各 `register*ReadoutItemKeys()`（`registerAllManualReadoutSimulators()`）を呼ぶ。
