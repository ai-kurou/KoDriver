# iracing-windows-auto-readout-pit-limiter-detail

iRacing の ピットリミッターアナウンスの詳細ペイン。説明文と、右上に有効/無効スイッチを持つ読み上げ文言のカード（入力・デフォルトに戻す・試聴）を表示する（タイトルは詳細ペインの上部バーが表示する）。
カード右上のスイッチは `PitLimiter.DetailEnabled`（既定ON）を保存し、読み上げには一覧の共通スイッチ（`PitLimiter.Root`）と両方の有効が必要。開始音・キューは一覧側の `Root` が担う。
文言は `IracingWindowsPitLimiterPreferencesRepository`（`iracing_windows_auto_pit_limiter_preferences.pb`）に保存し、空欄なら読み上げない。プレースホルダーはない。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-auto-readout-pit-limiter-detail.svg)
<!-- MODULE-GRAPH-END -->
