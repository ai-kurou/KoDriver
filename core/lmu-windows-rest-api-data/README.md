# lmu-windows-rest-api-data

Le Mans Ultimateが内蔵するローカルREST API（`http://localhost:6397`）を利用するためのJVM専用モジュールです。

## 現状

`GET /rest/garage/UIScreen/RepairAndRefuel` から `wearables.brakes`（ブレーキ残り厚さ、4輪、単位: meters）を取得する DataSource（`LmuWindowsRestApiRepairAndRefuelDataSource`）と、ドメインモデル `LmuWindowsBrakeWearData` へ変換する Mapper（`LmuWindowsRestApiBrakeWearMapper`）を実装済み。加えて、`wearables.brakes` を3秒間隔でポーリングする `LmuWindowsRestApiBrakeWearRepository`（`LmuWindowsBrakeWearRepository` の実装）と、Koinモジュール（`lmuWindowsRestApiDataModule`。デスクトップ版のみで束ねる）を実装済み。取得に失敗した周期は `null` を流し、次の周期で再取得する。接続できない失敗（LMU 未起動・タイムアウト・HTTP エラー）は記録しない。応答は届いたが想定外の形式（JSON デコード失敗、`wearables.brakes` の欠落、4輪分が揃わない）の場合は `captureErrorTypeOnly` で種類だけを記録し、同じ記録は購読中に1回、正常値を挟んで再発したときだけ送る。`:server` は `/ws/lmu_windows/brake_wear` でこのデータを JSON `null` を含めて配信し、Android 版は WebSocket 経由で受信する。

LMU の REST API は `Content-Type: text/plain`（charset なし）で返すため、DataSource はボディを文字列として読み取り自前で JSON デコードする。調査結果・エンドポイント仕様は [`docs/lmu-windows-rest-api.md`](../../docs/lmu-windows-rest-api.md) を参照。

## 想定する依存関係

- `:core:domain` / `:core:lmu-windows-domain`: パース結果を返すドメインモデル（ブレーキ摩耗など LMU 固有のモデルは `:core:lmu-windows-domain`）の参照・実装先。パースロジックはドメイン層に持ち込まず本モジュール内に隔離する（`:core:lmu-windows-data` と同じ方針）。
- Ktorクライアント（`ktor-client-core` / `ktor-client-okhttp`）: `http://localhost:6397` へHTTP経由でアクセスするため。REST APIは共有メモリとは別レイヤーであり、`:core:windows-shared-memory` には依存しない。
- `kotlinx-coroutines` / `kotlinx-datetime`: ポーリング実装用。
- `koin-core`: DI用。

調査結果・エンドポイント仕様は [`docs/lmu-windows-rest-api.md`](../../docs/lmu-windows-rest-api.md) を参照してください。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-lmu-windows-rest-api-data.svg)
<!-- MODULE-GRAPH-END -->
