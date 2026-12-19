# gt7-ps5-data

Gran Turismo 7（PS5）の UDP テレメトリを受信し、ドメイン層の Repository と DataStore による設定永続化を実装する JVM / Android マルチプラットフォームモジュールです。

`Gt7Ps5AutoReadoutSettingsResetter` は GT7 の自動読み上げ設定・自由文言を端末ローカルで既定値に戻し、Desktop / Android で `AutoReadoutSettingsResetter` として登録します。接続用の UDP ポート設定は対象外です。

## DataStore の共通実装と proto の複製

DataStore の共通実装（`DataStore` の組み立て・読み取り失敗時のフォールバック・ProtoBuf `Serializer`・プロパティ単位の購読/更新）は `:core:datastore` を使い、`captureError` を渡す薄いラッパーを `DataStoreHelpers.kt` に置いています。`:core:data` とは moduleGraphAssert によりデータモジュール間の依存が禁止されているため、proto の定義はこのモジュールへ複製します。`MyBestLapPreferences` も GT7 用に複製し、ProtoNumber 1 と 2 のフィールド・既定値を維持しています。番号3（LMU）・4（ACE）は定義せず、他シミュレーターのドメインに依存しません。GT7 固有コードは `kurou.kodriver.core.gt7ps5data.preferences` パッケージに置き、同一クラス名の jar 間衝突を避けます。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-gt7-ps5-data.svg)
<!-- MODULE-GRAPH-END -->
