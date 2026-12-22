# iracing-windows-debug-state-detail

iRacing（Windows）専用のデバッグ状態画面。

表示するカードは、選択中のシミュレーター・接続・セッション状態（接続ビット、`tickCount`、`SessionState`）・速度、RPM、ギア・周回とラップタイム（直前・ベスト。未計測は「-」）・燃料（L・%）・コース上の状態（コース上、ガレージ、ピットロード、`SessionFlags`）。実機で変数の読み取りを確認する用途を想定している。デバッグ読み上げ依頼カードはない（受け取る NarratorViewModel がないため）。

カード順序の保存は他のシミュレーターのデバッグ状態画面と同じ仕組み（`DebugStateCardOrderUseCases`）を使う。`ObserveIracingWindowsStatusUseCase` は main feature が登録し、このモジュールはテレメトリの UseCase とカード順序の UseCase を登録する。

Android 版は PR 8 まで Repository が No-Op のため、値は表示されない（未取得のまま）。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-debug-state-detail.svg)
<!-- MODULE-GRAPH-END -->
