# auto-readout-list

アナウンス設定一覧画面（設定できる読み上げ項目の一覧・並び替え・有効無効切り替え）を提供する feature モジュール。

## 主要なファイルの役割

- `AutoReadoutListPane.kt` / `AutoReadoutContent.kt`: 一覧画面のUI。`AutoReadoutContent.kt` は `Material3 Adaptive` の `ListDetailPaneScaffold` とナビゲーターで list/detail ペインの表示切り替えを行い、選択状態は ViewModel の UiState から同期する。
- `AutoReadoutListPane.kt`（キーボード操作）: 一覧のキーボード操作は `:core:designsystem` の `ListRowKeyboardNavigation.kt`（`handleListRowArrowKey`）を項目キーの一覧と共に呼び出して行う。行内のどの部品（スイッチ・トグル・主操作領域）にフォーカスがあっても、↑↓ で隣の行の主操作領域（詳細を開く領域）へフォーカスを移す（行単位の移動）。先頭の↑・末尾の↓では何もせず折り返さない。画面外の行はスクロールしてから移動する。Alt（Mac では Option）+ ↑↓ はフォーカス中の行を1つ上下へ並べ替える（`handleListRowReorderKey` から `onMove` を呼び、移動後も同じ行にフォーカスを残す。先頭の↑・末尾の↓では何もしない）。Ctrl / Shift / Meta 付きの↑↓と、行外（ヒント行など）にフォーカスがある場合は処理せず既定のフォーカス移動に任せる。行内のタッチ判定用の空き領域（キュー非対応時）とシェブロンはフォーカス対象外とし、Tab 移動では行ごとに主操作領域だけが停止する。 行内の部品へは ←→ でも移動でき（`handleListRowPartArrowKey`）、主操作領域 → 読み上げスイッチ → 開始音 → キュー（対応項目のみ）の順に進む。読み上げが無効なときは開始音・キューを飛ばし、端では折り返さない。
- `AutoReadoutListItemCard.kt`: 一覧の1項目分のカード（順位・名前・アイコン・開始音／順番待ち／読み上げのスイッチ・チップ）。`AutoReadoutListPane.kt` から切り出したもの。
- `AutoReadoutDetailPane.kt`: 選択した読み上げ項目の詳細設定画面。一覧側の Root スイッチ（`ReadoutItemKey.*.Root`）がOFFの場合は、画面上部に警告バナー（左端に縦方向中央の警告アイコン、中央にメッセージ、右端に Root を有効化する「ONにする」リンク）を表示し、詳細内容全体を薄く表示する（操作は可能なまま、保存値は変更しない）。バナーの表示・非表示は縦方向の展開とフェードでアニメーションする。詳細内容の透明度も滑らかに変化する。バナー全体がタップ領域となり、タップすると Root を有効化する。波紋はバナーの角丸内に表示する。各 detail モジュール側の変更は不要。
- `AutoReadoutListFlow.kt` / `AutoReadoutListViewModel.kt`: Flow が設定を観測して表示状態を合成し、ViewModel が並び替え・選択・設定保存などの操作を扱う。並び替え時は `LocalOrderState` で楽観的に状態を保持しつつ `SaveAutoReadoutOrderUseCase` で保存する。保存値が追いついたら `LocalOrderState` を破棄して保存値の表示に戻し（設定のリセットを反映するため）、保存に失敗した場合も破棄する。
- `AutoReadoutListModule.kt`: この feature の Koin モジュール定義。
- `AutoReadoutItemDisplayName.kt`: `ReadoutItemKey`（ASCIIの内部ID）から画面表示名への変換。
- `AutoReadoutListItemType.kt`: 一覧に表示する行の種別（通常項目 / 見出し等）を表す型。
- `LmuWindowsAutoReadoutListItemType.kt` / `Gt7Ps5AutoReadoutListItemType.kt` / `AceWindowsAutoReadoutListItemType.kt` / `AcrWindowsAutoReadoutListItemType.kt` / `IracingWindowsAutoReadoutListItemType.kt`: `AutoReadoutListItemType` のシミュレーター別サブクラス（項目定義とキーからの逆引き）。
- `AutoReadoutListHints.kt`: 一覧画面のヒント表示（初回操作案内等）。

読み上げ優先度のヘルプでは、キューOFF時の割り込み・省略条件と、キューON時は優先順位に関係なく順番待ちすることを説明する。ヘルプ全体は縦スクロールに対応し、低い画面や大きな文字設定でも末尾まで読める。

読み上げ有効状態が未読み込み、または設定にRootキーが存在しない場合は、一覧のスイッチと詳細画面のRoot有効状態に `:core:auto-readout-domain` の `READOUT_ENABLED_STATE_DEFAULT` を使用する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-auto-readout-list.svg)
<!-- MODULE-GRAPH-END -->

ACEのデフォルト優先度は、フラッグ → 車両接近 → 燃料残り周回数 → 燃料残量 → タイヤ温度 → ブレーキ温度 → 自己ベストラップの順。保存済みの並び順がある場合はそちらを優先し、一覧とNarratorで同じ実効順序を使用する。
