# core:datastore

Jetpack DataStore（Proto DataStore）の共通実装です。プロジェクト内のどのモジュールにも依存しません（葉のモジュール）。

- `preferencesDataStore`: 保存先ディレクトリ・ファイル名・`Serializer` から、破損ファイルを既定値で置き換え、読み取り失敗時に既定値へフォールバックする `DataStore` を組み立てる
- `protoBufPreferencesSerializer`: ProtoBuf ベースの `Serializer` を組み立てる汎用ファクトリ
- `fallbackOnReadError` / `FallbackOnReadErrorDataStore`: `IOException` による読み取り失敗時に既定値を流し、間隔を延ばしながら読み直す
- `observeProperty` / `saveProperty`: `DataStore` の値をプロパティ単位で購読・更新する薄いラッパー

エラーの記録先は呼び出し側が `onError` で渡します（このモジュールは `:core:domain` の `captureError` を参照しません）。`:core:data`・`:core:gt7-ps5-data`・`:core:ace-windows-data`・`:core:acr-windows-data`・`:core:lmu-windows-data`・`:core:iracing-windows-data` が、`captureError` を渡す薄いラッパー（各モジュールの `DataStoreHelpers.kt`）経由で利用します。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-datastore.svg)
<!-- MODULE-GRAPH-END -->
