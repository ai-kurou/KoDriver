# telemetry-log-data

テレメトリログを Room（`TelemetryLogDatabase` / `TelemetryLogDao` / `TelemetryLogEntity`）で永続化し、`core:telemetry-log-domain` の `TelemetryLogRepository` を実装する JVM / Android マルチプラットフォームモジュールです。

DB バージョンは 7。6→7 の移行で、最新1件と一覧の検索用に `createdAt` と `(simulatorId, createdAt)` の索引を追加する。一覧の検索は `telemetryJson` を読まない。5→6 の移行で読み上げの起点 `narrationSource`（`auto` / `manual`）を追加し、既存行は `auto` として保持する。4→5 の移行で `readoutItemKey` の `lmu_windows_` / `ace_windows_` / `gt7_ps5_` 直後に `auto_` を追加し、既存ログを保持する。変更済みのキーは維持する。

Koin モジュールは `telemetryLogDataModule`（Desktop は保存先ディレクトリ、Android は `Context` を受け取る）で、各アプリの composition root が登録する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-telemetry-log-data.svg)
<!-- MODULE-GRAPH-END -->
