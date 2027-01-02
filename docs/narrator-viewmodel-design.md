# NarratorViewModel は共通化しない

`Gt7Ps5NarratorViewModel`（`feature:gt7-ps5-narrator`）・`LmuWindowsNarratorViewModel`（`feature:lmu-windows-narrator`）・`AceWindowsNarratorViewModel`（`feature:ace-windows-narrator`）・`AcrWindowsNarratorViewModel`（`feature:acr-windows-narrator`）・`IracingWindowsNarratorViewModel`（`feature:iracing-windows-narrator`）は、いずれも「テレメトリFlowを購読し、判定 UseCase（GT7 PS5 は `DetermineGt7Ps5NarratorReadoutUseCase`、ほかのシミュレーターは項目別の `Determine*ReadoutUseCase`）で読み上げ判定した結果を `NarratorEventProcessor` 系のクラスへ渡す」という共通の骨格を持つが、シミュレーターごとに `ReadoutItemKey` の種類・判定対象のテレメトリ項目・購読するUseCase群が異なる。この骨格の類似を理由に、共通ViewModel基底やシミュレーター横断の共通購読ロジックへ切り出すことはしない。

- 各featureモジュールの独立性（`CLAUDE.md` の「モジュール構成」を参照）を優先する。共通基底に切り出すと、シミュレーターごとに異なるUseCase群・判定対象・`ReadoutItemKey`を型パラメータやコールバック注入で表現することになり、素直な `flatMapLatest`/`onEach` の配線より可読性が落ちやすい。
- シミュレーターが増える・読み上げ項目が増えるたびに各NarratorViewModelの構造が微妙にズレていくため（[`readout-item-key-wiring.md`](readout-item-key-wiring.md) も参照）、無理に共通基底へ合わせ込むと将来の項目追加のたびに歪みが生じやすい。
- 各NarratorViewModelを独立させておくことで、モックが単純なテストのまま保てる。共通基底化すると基底クラス側のテストとサブクラス固有のテストの両方が必要になり、テストの複雑さが増す。

新しいシミュレーター向けのNarratorViewModelを実装する際は、既存の類似ViewModel（`CLAUDE.md` の「実装前の類似コード確認」を参照）の構成をそのままコピーして書いてよい。

## シミュレーターの選択解除では判定状態をすべて初期値に戻す

各 NarratorViewModel は、自分のシミュレーターの選択が外れたら自動読み上げの判定状態（警告済みフラグ、前回値、自己ベストなど）をすべて初期値に戻し、離れる前の状態を次の判定に持ち越さない。状態クラスを持つ場合は、項目ごとの `copy` ではなく丸ごと作り直す（項目を追加したときの戻し忘れを防ぐため）。

## NarratorEventProcessor のAPI形状はテレメトリソースの型構造に従う

`Gt7Ps5NarratorEventProcessor` は `process(sourceKey, telemetry, events, ...)` という汎用1メソッドで全項目を処理する一方、`AceWindowsNarratorEventProcessor`・`LmuWindowsNarratorEventProcessor` は `processMyBestLap` / `processTyreWear` のような項目別メソッドを持つ。この違いは恣意的な設計差ではなく、各シミュレーターのテレメトリ取得方式の違いに起因する。

- GT7 PS5 は UDP から取得する単一の `Gt7Ps5TelemetryData` に全項目が含まれるため、`process()` は同じ型の `telemetry` を受け取りつつ `sourceKey`（`ReadoutItemKey`）で呼び出し元の項目を区別すれば足りる。項目ごとにメソッドを分けても、パラメータの型は変わらず本質的な違いが生まれない。
- ACE Windows / LMU Windows は共有メモリ由来のデータが `AceWindowsFuelData` / `LmuWindowsTyreWearData` のように項目ごとに別の型へ分解されているため、各項目でメソッドの引数の型そのものが異なる。これを1メソッドに統合するには sealed class 等でのラップが必要になり、素直な項目別メソッドより複雑になる。

- ACR Windows・iRacing Windows も項目ごとに型が分かれているため、項目別のメソッドを持つ。ACR は車両データの `processVehicle` とステージ進捗の `processStageProgress` の2つ、iRacing は `processFlag` / `processRemainingFuel` などの項目別メソッドである。

新しいシミュレーターを追加する場合は、そのシミュレーターのテレメトリ取得方式（単一構造体か、項目別に分解された構造体か）に応じて、上記いずれかの既存パターン（GT7 PS5 か、ACE Windows・LMU Windows・ACR Windows・iRacing Windows の項目別メソッド）を踏襲すること。

## 一度きりの警告フラグは優先度負けで読まれなかった場合に戻す

燃料残量・VE残量・ブレーキ摩耗・タイヤ摩耗のように「閾値を下回った瞬間に1回だけ警告する」項目は、判定 UseCase が `*Warned` フラグを先に立てた状態を返す。手動読み上げの再生中でキューも無効だと、この警告は優先度判定で読み上げられない（`NarrationOutcome.SKIPPED`）。そのままではフラグだけが立ち、警告が一度も読まれない。

`NarratorEventProcessor` の該当 `process*` は、本文を解決できたのに優先度判定で読まれなかったイベントが1件でもあれば `true` を返す（本文が空でスキップされた場合は含めない）。ViewModel は `true` のとき該当の `*Warned` フラグを `false` に戻し、次回の判定で再試行する。対象は LMU の燃料・VE・ブレーキ摩耗・タイヤ摩耗、GT7 と ACE の燃料残量。
