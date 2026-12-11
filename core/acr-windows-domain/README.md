# core:acr-windows-domain

ACR（Assetto Corsa Rally）固有のドメイン層（モデル・Repository インターフェース・UseCase）。

現時点では、共有メモリから読み取る車両の状態と `AC_STATUS` のモデル・Repository インターフェース・UseCase と、ステージの走行距離とステージ長（`AcrWindowsStageProgressData`）の Repository インターフェース・UseCase と、自動読み上げ項目のキーと設定（ブレーキ温度の過熱警告、タイヤ空気圧の低下・上昇警告、ステージの残り距離とコースの区切り。それぞれ閾値・文言など）、手動読み上げの判定（ブレーキ温度・タイヤ空気圧・残り距離）を持つ。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-acr-windows-domain.svg)
<!-- MODULE-GRAPH-END -->
