# lmu-windows-auto-readout-remaining-fuel-detail

LMU の燃料残量を読み上げる機能の詳細設定画面。燃料残量が設定した閾値（10〜90%、デフォルト30%）以下になったタイミングで警告を読み上げる。文言入力欄で自由文言を設定し、`{percent}` を設定した残量閾値（%）に置換して OS 標準TTSで読み上げる。挿入チップで `{percent}` を追加でき、試聴ボタンでは現在の閾値を使って開始音の後に文言を再生する。文言と閾値スライダーの設定値は DataStore に永続化される。空白文言・TTS利用不可では読み上げず、WAVにはフォールバックしない。試聴時の音量がゼロ以下の場合も開始音・本文を再生しない。

UI 状態の合成は `LmuWindowsAutoReadoutRemainingFuelDetailFlow` が cold Flow として担う。共有・初期値・`viewModelScope` での実行は ViewModel が管理する。

文言入力欄の前に「対象クラス」セクションを表示する。7クラスの画像タイルに対象・対象外を示し、LMP2・ELMS LMP2・LMP3・LMGTE・Innovative が対象、Hypercar・LMGT3 は対象外となる。判定には domain のエネルギーソース判定を使い、タイルは選択操作のない表示専用とする。

文言入力欄の「デフォルトに戻す」ボタンで、読み上げ文言をデフォルトに戻せる（TTS利用不可、または既にデフォルトと同じ場合は無効）。

「残量閾値」は燃料の残量割合（%）に対する閾値を指します。

文言欄は最新入力の正規化値と保存値が異なる間、古い保存結果による巻き戻りを防ぐ。前後の空白除去・40文字制限後の保存値が一致したら待機を解除し、以降の外部更新を反映する。保存値が変わらない入力でも待機を解除する。編集直後に編集前の保存値へ戻す操作の競合は [#1884](https://github.com/ai-kurou/KoDriver/issues/1884) で別途扱う。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-lmu-windows-auto-readout-remaining-fuel-detail.svg)
<!-- MODULE-GRAPH-END -->

試聴中に試聴ボタンを再押しすると停止する。詳細ペインを離れたときも試聴を停止する。

## 燃料警告

LMU燃料クラス向けの閾値、自由文言、`{percent}` 挿入、未知プレースホルダー警告、リセット、試聴を提供する。設定値と既定文言は ACE の燃料警告と共通仕様。
