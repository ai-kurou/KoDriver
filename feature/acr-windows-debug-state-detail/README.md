# acr-windows-debug-state-detail

ACR（Assetto Corsa Rally）専用のデバッグ状態画面。

表示するカードは、選択中のシミュレーター・車両（走行中かどうか、速度、回転数、ギア）・ブレーキ温度（4輪、℃）・タイヤ空気圧（4輪、kPa）。実機でオフセットを確認する用途を想定している。デバッグ読み上げ依頼カードはない。

ステータス（`AC_STATUS`）は、実機で「Off（未起動）」のまま変化しなかったため表示しない。読み取りと配信は残している。

Android 版は KoDriver サーバーから受信した値を表示する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-debug-state-detail.svg)
<!-- MODULE-GRAPH-END -->

## 受信途絶の扱い

どの配信も3秒間届かなければ、全カードを未取得の表示に戻し、どれかを受信すると復帰する。サーバーは値が変わらない間は再送しない配信があるため、配信ごとには判定せず、受信済みの値は破棄せずに隠す。
