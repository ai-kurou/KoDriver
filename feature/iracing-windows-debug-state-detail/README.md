# iracing-windows-debug-state-detail

iRacing（Windows）専用のデバッグ状態画面。

表示するカードは、選択中のシミュレーター・接続・セッション状態（接続ビット、`tickCount`、`SessionState`）・フラッグ（`SessionFlags` から作った `IracingWindowsFlagData`。立っているフラッグをすべて列挙し、無ければ「フラッグなし」。状態が未取得のときはカードを無効）・速度、RPM、ギア・周回とラップタイム（直前・ベスト。未計測は「-」）・燃料（L・%。直近の有効な1周の消費量を計測できたら、消費量と残り周回数も表示する。計算は読み上げと同じ `DetermineIracingWindowsRemainingFuelLapsReadoutUseCase` で、画面を開いてから丸1周を観測するまでは表示しない）・コース上の状態（コース上、ガレージ、ピットロード、ピットリミッター（`EngineWarnings` の `pitSpeedLimiter`）、`SessionFlags`）・左右の並走車（`CarLeftRight`）・エンジン警告（`EngineWarnings` のうち水温・燃圧・油圧・油温。立っているものをすべて列挙し、無ければ「警告なし」。状態が未取得のときはカードを無効）・インシデントポイント（チーム・現ドライバー・自分の数。状態が未取得のときはカードを無効）・FFB（`SteeringWheelPctTorque` の出力割合を百分率で表示し、読み上げと同じく 100% 以上ならクリッピング中とする。テレメトリが未取得のときはカードを無効）。実機で変数の読み取りを確認する用途を想定している。先頭のデバッグ読み上げ依頼カードでは、項目と文言を指定して `RequestDebugReadoutUseCase` で依頼でき、`:feature:iracing-windows-narrator` が入力した文言をそのまま読み上げる（走行中でなくても試せる）。

カード順序の保存は他のシミュレーターのデバッグ状態画面と同じ仕組み（`DebugStateCardOrderUseCases`）を使う。`ObserveIracingWindowsStatusUseCase` は main feature が登録し、このモジュールはテレメトリの UseCase、燃料の消費量を求める `DetermineIracingWindowsRemainingFuelLapsReadoutUseCase`、デバッグ読み上げ依頼の UseCase、カード順序の UseCase を登録する。

Android 版は KoDriver サーバーから WebSocket で受信した値を表示する。

状態・テレメトリは、最後の受信から3秒間届かなければ未取得（カードを無効）へ戻す。iRacing の終了やサーバーの配信停止後に、最後の値が残り続けないようにするため。再び届けば表示を復帰する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-debug-state-detail.svg)
<!-- MODULE-GRAPH-END -->
