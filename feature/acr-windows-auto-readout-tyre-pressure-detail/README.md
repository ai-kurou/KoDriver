# acr-windows-auto-readout-tyre-pressure-detail

ACR のタイヤ空気圧アナウンスの詳細画面。低下警告（100〜200 kPa、既定180）と上昇警告（210〜300 kPa、既定240）それぞれの有効/無効、読み上げ文言、閾値を設定して保存する。
走行中の読み上げ判定は `:feature:acr-windows-narrator` が担い、ここで保存した設定を参照する。タイトルはタイトルバーが表示する。

読み上げ文言の `{kpa}` は閾値（kPa）に置き換わる（実測の空気圧ではない）。未知のプレースホルダーは警告を表示し、そのまま読み上げる。試聴は画面に表示中の閾値を使い、空白・TTS利用不可・音量ゼロ以下では再生しない。開始音は `TyrePressure.Root` を参照する。詳細ペインを離れると試聴を停止する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-auto-readout-tyre-pressure-detail.svg)
<!-- MODULE-GRAPH-END -->
