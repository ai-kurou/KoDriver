# ace-windows-data

Assetto Corsa EVO 向けのデータ実装を提供する Kotlin Multiplatform モジュール（JVM + Android）です。`jvmMain` は Windows 共有メモリ読み取りと ACE 固有の構造体パース、`jvmAndroidMain` は DataStore による設定永続化、`androidMain` は KoDriver サーバーの WebSocket クライアントを担当します。`jvmTest` は JVM 向けユニットテスト、`androidHostTest` は Android WebSocket クライアントのホストテストを担当します。共有メモリI/Oの汎用部分は `:core:windows-shared-memory` にあります（JVM source set のみで利用）。

`jvmMain` の各 Repository は、共有メモリのバッファの変換を購読側のスレッド（デスクトップの Narrator では UI スレッド）で実行しないため、変換の後ろに `convertOnDefaultDispatcher()` を適用します。結果は購読側で受け取り、遅い購読側に古い値が滞留しないようバッファは持たせません。Repository を追加する場合も適用してください。

`AceWindowsAutoReadoutSettingsResetter` は ACE の自動読み上げ設定・自由文言を端末ローカルで既定値に戻し、Desktop / Android で `AutoReadoutSettingsResetter` として登録します。

## FFB クリッピング

`AceWindowsFfbClippingRepositoryImpl` は Graphics 共有メモリの `ffbStrength` を配信する。クリッピングは一瞬のことがあるため、10ms 間隔でも読み取り（`ffbStrengthSampleFlow`）、前回の配信以降の絶対値の最大を配信する（`peakAbsoluteValue`。200ms より古い値は捨てる）。

## DataStore の共通実装と proto の複製

DataStore の共通実装（`DataStore` の組み立て・読み取り失敗時のフォールバック・ProtoBuf `Serializer`・プロパティ単位の購読/更新）は `:core:datastore` を使い、`captureError` を渡す薄いラッパーを `DataStoreHelpers.kt` に置いています。`:core:data` とは moduleGraphAssert によりデータモジュール間の依存が禁止されているため、proto の定義はこのモジュールへ複製します。再接続付きの WebSocket クライアントは `:core:websocket-client` を使います。`MyBestLapPreferences` も ACE 用に複製し、ProtoNumber 1 と 4 のフィールド・既定値を維持しています。番号2（GT7）・3（LMU）は定義せず、他シミュレーターのドメインに依存しません。ACE 固有コードは `kurou.kodriver.core.acewindowsdata.preferences` / `.websocket` パッケージに置き、同一クラス名の jar 間衝突を避けます。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-ace-windows-data.svg)
<!-- MODULE-GRAPH-END -->
