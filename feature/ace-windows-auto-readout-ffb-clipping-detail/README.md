# ace-windows-auto-readout-ffb-clipping-detail

ACE の FFB クリッピングアナウンスの詳細ペイン。説明文と、読み上げ文言の編集欄（入力・デフォルトに戻す・試聴）を表示する（タイトルは詳細ペインの上部バーが表示する）。
項目の有効/無効・開始音・キューは一覧の共通スイッチ（`FfbClipping.Root`）が担うため、この画面にはスイッチを置かない。
文言は `AceWindowsFfbClippingPreferencesRepository`（`ace_windows_auto_ffb_clipping_preferences.pb`）に保存し、空欄なら読み上げない。プレースホルダーはない。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-ace-windows-auto-readout-ffb-clipping-detail.svg)
<!-- MODULE-GRAPH-END -->
