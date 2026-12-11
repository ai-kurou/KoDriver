# acr-windows-auto-readout-remaining-distance-detail

ACR のステージ残り距離アナウンスの詳細ペイン。説明文と、読み上げる距離（500〜5000m、100m刻み）を設定するカード、コースを2〜5等分した位置の通過を読み上げるカード（等分数のスライダー）を表示する（タイトルは詳細ペインの上部バーが表示する）。
距離と等分数は `AcrWindowsRemainingDistancePreferencesRepository`（`:core:acr-windows-data`）に保存する。走行中の読み上げ判定は `:feature:acr-windows-narrator` が担い、同じ設定値を購読する。
各カードのスイッチは `RemainingDistance.DetailEnabled`（読み上げる距離）・`RemainingDistance.ProgressDetailEnabled`（コースの区切り）で、共通の自動読み上げ設定に保存する。一覧ペインの `Root` のスイッチと、各カードのスイッチの両方が有効なときだけ、そのカードの読み上げを行う。読み上げ文言の設定は持たない。
各カードのスライダーの上に、設定の位置を示す帯（`StageBars.kt`。装飾のため読み上げ対象にしない）を置く。読み上げる距離の帯は、ゴール手前5km（設定できる最大の距離）の範囲のうち設定した距離の区間をゴール側に塗る（ステージ長は走るまで分からないため、この範囲での割合で示す）。コースの区切りの帯は、等分した位置に目印を置く。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-auto-readout-remaining-distance-detail.svg)
<!-- MODULE-GRAPH-END -->
