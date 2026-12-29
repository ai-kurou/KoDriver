# iracing-windows-auto-readout-ffb-clipping-detail

iRacing の FFB クリッピングアナウンスの詳細ペイン。説明文と、右上に有効/無効スイッチを持つ読み上げ文言のカード（入力・デフォルトに戻す・試聴）を表示する（タイトルは詳細ペインの上部バーが表示する）。
カード右上のスイッチは `FfbClipping.DetailEnabled`（既定ON）を保存し、読み上げには一覧の共通スイッチ（`FfbClipping.Root`）と両方の有効が必要。開始音・キューは一覧側の `Root` が担う。
文言は `IracingWindowsFfbClippingPreferencesRepository`（`iracing_windows_auto_ffb_clipping_preferences.pb`）に保存し、空欄なら読み上げない。プレースホルダーはない。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-auto-readout-ffb-clipping-detail.svg)
<!-- MODULE-GRAPH-END -->
