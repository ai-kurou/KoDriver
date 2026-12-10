# acr-windows-auto-readout-remaining-distance-detail

ACR のステージ残り距離アナウンスの詳細ペイン。説明文と、読み上げる距離（500〜5000m、100m刻み）を設定するスライダーを表示する（タイトルは詳細ペインの上部バーが表示する）。
距離は `AcrWindowsRemainingDistancePreferencesRepository`（`:core:acr-windows-data`）に保存する。走行中の読み上げ判定は `:feature:acr-windows-narrator` が担い、同じ設定値を購読する。
読み上げ文言と有効/無効の設定は持たない（有効/無効は一覧ペインのスイッチ）。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-auto-readout-remaining-distance-detail.svg)
<!-- MODULE-GRAPH-END -->
