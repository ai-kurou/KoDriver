# acr-windows-auto-readout-tyre-pressure-detail

ACR のタイヤ空気圧アナウンスの詳細画面。低下警告（100〜200 kPa、既定180）と上昇警告（210〜300 kPa、既定240）それぞれの有効/無効、読み上げ文言、閾値を設定して保存する。
走行中の読み上げ判定は `:feature:acr-windows-narrator` が担い、ここで保存した設定を参照する。タイトルはタイトルバーが表示する。

読み上げ文言の `{wheel}` は警告の原因となった輪（低下は最も空気圧が低い輪、上昇は最も高い輪）の輪名（フロントレフト等）に、`{kpa}` はその輪の空気圧（kPa、四捨五入）に置き換わる。既定文言は「タイヤ空気圧低下 {wheel} {kpa}キロパスカル」「タイヤ空気圧上昇 {wheel} {kpa}キロパスカル」で、保存済みの文言は変更しない。`{wheel}`・`{kpa}` の挿入チップを持つ。未知のプレースホルダーは警告を表示し、そのまま読み上げる。試聴は `{wheel}` を「フロントレフト」、`{kpa}` を画面に表示中の閾値に置換し、空白・TTS利用不可・音量ゼロ以下では再生しない。開始音は `TyrePressure.Root` を参照する。詳細ペインを離れると試聴を停止する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-auto-readout-tyre-pressure-detail.svg)
<!-- MODULE-GRAPH-END -->
