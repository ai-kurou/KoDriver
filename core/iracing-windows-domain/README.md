# core:iracing-windows-domain

iRacing（Windows）固有のドメイン層（モデル・Repository インターフェース・UseCase）。

## 提供するもの

- `IracingWindowsStatusData`: 接続ビット・`tickCount`・`IracingWindowsSessionState`・コース上／ガレージ／ピットロードの状態・`SessionFlags` のビット値。
- `IracingWindowsTelemetryData`: 速度（m/s）・RPM・ギア・周回番号・完了周回数・直近／ベストのラップタイム・燃料（L・割合）。変数の選定は最小限にしている。
- `IracingWindowsStatusRepository`（`statusStream()` と、共有メモリの接続ビットと `tickCount` の進行で判定する `isConnected()`）、`IracingWindowsTelemetryRepository`（`telemetryStream()`）。
- `ObserveIracingWindowsStatusUseCase` / `ObserveIracingWindowsTelemetryUseCase` / `CheckIracingWindowsConnectionUseCase`。
- `IRACING_WINDOWS_TICK_COUNT_STALE_THRESHOLD_MILLIS`: `tickCount` が止まったとみなすまでの時間（実機での確認は未実施）。

モデルは KoDriver サーバーの配信と Android の受信で使うため `@Serializable`。読み上げ項目（`ReadoutItemKey`）はまだない。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-iracing-windows-domain.svg)
<!-- MODULE-GRAPH-END -->
