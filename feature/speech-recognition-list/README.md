# speech-recognition-list

「音声」タブの一覧（listPane）を担う feature モジュール。選択中のシミュレーターについて、「コドライバー」と呼びかけたあとに言うと読み上げられる語句を、読み上げ項目ごとのカードで一覧にする。一覧の先頭には、呼びかけの案内（「コドライバー」を大きく見せ、確認音 → 語句を言う → 読み上げの3ステップと、確認音のあとの制限時間（`SPEECH_RECOGNITION_COMMAND_TIMEOUT_MS`）と時間切れの下降音の説明、語句を最後まで言うよう促す補足文と、優先度判定をせず手動読み上げと同じ経路で処理する旨の補足文と、読み上げる文言は固定で手動タブで編集した文言は使われない旨の補足文を添える。判定は [`:core:narrator` の README](../../core/narrator/README.md) を参照）を固定で表示する。デスクトップ版で GT7 を選択中は、その上に読み上げ音声は PC から再生されることと、呼びかけは PC のマイクで認識することの案内（`:core:designsystem` の `Gt7Ps5PcAudioHint`）を表示する。

- 項目は `ManualReadoutItemCategory`（バーチャルエネルギー・燃料・タイヤ・ブレーキ・タイム・距離・FFB・エンジン・インシデント）ごとの見出しでまとめ、カードには手動タブと同じ種類色の帯・アイコンを付け、項目名・語句数・語句をすべて並べる（省略しない）。語句チップは種類色で薄く染める。
- 残り周回数を消費量から推定する項目（LMU のバーチャルエネルギー・タイヤ摩耗の残り周回数、GT7・iRacing の燃料残り周回数）のカードには、語句の下に情報アイコン付きの注記を出す。「起動後に1周以上走行すると読み上げできます。値は起動後の消費量からの推定です。」を共通とし、LMU と iRacing は「補給・タイヤ交換をした周は計測に使いません。」を続ける。注記の有無と種類は項目定義の `ManualReadoutItemDefinition.lapEstimateNote`（`LapEstimateNote`）で決まり、`SpeechCommandGuideItem.lapEstimateNote` 経由で届く。
- 元データは `ObserveSpeechCommandGuideUseCase`（`:core:speech-recognition-domain`）。`SpeechRecognitionListViewModel` が購読して `SpeechRecognitionListUiState` にし、`speechRecognitionListModule` で Koin に登録する。
- 音声認識の語句で依頼された項目が実際に読み上げられたとき（`ObserveManualReadoutItemSpokenUseCase`）、一覧がその項目のカードまで自動でスクロールし（既に全体が見えていればスクロールしない）、決め手になった語句のチップを3回点滅させる。読み上げに至らなかった依頼や、手動タブ・ホットキー由来の読み上げでは何もしない。一覧を表示していない間は購読しないため、別のタブを見ている間の読み上げは無視する。`SpeechRecognitionListUiState.highlight` が強調の指示で、同じ語句を続けても点滅をやり直せるよう読み上げのたびに `sequence` が増える。指示は点滅が終わる頃（`HIGHLIGHT_DURATION_MS`）に取り下げ、スクロールで出し入れしたりタブへ素早く戻ったりしても再発しない。
- 読み上げのON/OFF・検索・detailPane は対象外。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-speech-recognition-list.svg)
<!-- MODULE-GRAPH-END -->
- 呼びかけの案内カードの下に、音声認識の状態カード（状態・音量・認識結果・入力デバイス選択）を置くスロット `recognitionCard` を持つ。feature 同士は依存しないため、中身は `app:shared` が `:feature:speech-recognition` の `SpeechRecognitionSlots.card` を渡す。

- 案内に出すのは「コドライバー」だけにする。「このドライバー」などの表記ゆれは内部で反応するが、案内には出さない。
- 語句の定義先は各シミュレーターのドメインモジュールの `*ManualReadoutItemPhrases` で、手動読み上げと音声認識の照合で共有する。`ManualReadoutSimulatorSpec.itemPhrases` に載せ、registry から引く（詳細は [`core/speech-recognition-data/README.md`](../../core/speech-recognition-data/README.md)）。
