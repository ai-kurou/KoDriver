# core:acr-windows-domain

ACR（Assetto Corsa Rally）固有のドメイン層（モデル・Repository インターフェース・UseCase）。

現時点では、共有メモリから読み取る車両の状態と `AC_STATUS` のモデル・Repository インターフェース・UseCase と、自動読み上げ項目のキーと設定（ブレーキ温度の過熱警告、タイヤ空気圧の低下・上昇警告。それぞれ閾値・文言）、手動読み上げの判定を持つ。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-acr-windows-domain.svg)
<!-- MODULE-GRAPH-END -->
