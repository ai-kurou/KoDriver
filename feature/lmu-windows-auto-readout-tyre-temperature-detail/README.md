# lmu-windows-auto-readout-tyre-temperature-detail

過熱・低温警告の自由文言は `{celsius}` に対応し、過熱警告は `{wheel}` にも対応する。実際の読み上げでは、過熱警告は判定時に最も高温の輪の輪名（フロントレフト・フロントライト・リアレフト・リアライト）を `{wheel}` に、その輪のカーカス温度を四捨五入した整数（℃）を `{celsius}` に置換する。低温警告は全輪の最高カーカス温度を使い、`{wheel}` は未対応。

UI 状態の合成は `LmuWindowsAutoReadoutTyreTemperatureDetailFlow` が cold Flow として担う。共有・初期値・`viewModelScope` での実行は ViewModel が管理する。

挿入チップは入力末尾へ `{celsius}`（過熱は `{wheel}` も）を追加し、文字数上限を超える場合とTTS利用不可時は無効になる。未知のプレースホルダーは警告を表示し、そのまま読み上げる。試聴は過熱では輪名「フロントレフト」と選択中車両クラスの高温閾値（スライダーの現在値）、低温では60℃固定を使い、空白・TTS利用不可・音量ゼロ以下では再生しない。既定文言は「タイヤ過熱 {wheel} {celsius}℃」「タイヤ低温{celsius}℃」。DataStore の保存済み文言は変更せず、未設定の場合と「デフォルトに戻す」操作で新しい既定文言を使用する。DataStore の移行は不要。

Narrator は判定時に解決した本文を `resolvedText` に保持し、キュー待機中の設定変更で発話とログがずれることを防ぐ。

文言欄は最新入力の正規化値と保存値が異なる間、古い保存結果による巻き戻りを防ぐ。前後の空白除去・40文字制限後の保存値が一致したら待機を解除し、以降の外部更新を反映する。保存値が変わらない入力でも待機を解除する。編集直後に編集前の保存値へ戻す操作の競合は [#1884](https://github.com/ai-kurou/KoDriver/issues/1884) で別途扱う。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-lmu-windows-auto-readout-tyre-temperature-detail.svg)
<!-- MODULE-GRAPH-END -->

試聴中に試聴ボタンを再押しすると停止する。詳細ペインを離れたときも試聴を停止する。
