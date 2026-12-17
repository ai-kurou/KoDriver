# other-console-ip-detail

GT7 PS5 の接続先IPアドレスとUDPポートを設定する画面を提供する feature モジュール。ゲーム機に直接接続するポート（33740）を選んでいる間は、LAN 内の PS5 を検索し、見つかった PS5 をダイアログから選んで IP を入力できる（SimHub 経由の 33741 では検索しない）。

## 主要なファイルの役割

- `OtherConsoleIpDetailViewModel.kt`: 編集状態の保持、入力イベント、stateIn による購読管理と保存処理・副作用。PS5 の検索は、ゲーム機に直接接続するポートを選んでいてローカルネットワークの許可がある間だけ、画面の購読に合わせて行い、ポートの選び直しと再検索でやり直す。
- `OtherConsoleIpDetailFlow.kt`: 保存済みIPとUDPポート、編集状態、PS5 の検索結果から画面状態を合成する冷たい Flow。保存済みIPが null の場合の空文字への正規化、入力と選択ポートのフォールバックを担当し、IP形式判定は保存操作と共有する。
- `OtherConsoleIpDetailUiState.kt`: 入力中のIP、バリデーション結果、選択ポートと保存状態、PS5 の検索状態（`Ps5SearchState`）と見つかった一覧。
- `OtherConsoleIpDiscoveryDialog.kt`: 見つかった PS5 を電源状態つきで一覧して選ばせるダイアログ。動いているゲームを確認できた PS5 には、ゲームごとの「GT7起動中」などのラベルも表示する（確認できなくても動いていないとは限らないため、表示は確認できたときだけ。対応ゲームを増やすときは `Ps5Game.runningLabelRes()` に文言を足す）。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-other-console-ip-detail.svg)
<!-- MODULE-GRAPH-END -->
