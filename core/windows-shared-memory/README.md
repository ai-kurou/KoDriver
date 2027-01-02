# windows-shared-memory

Windows共有メモリ（`OpenFileMappingA` / `MapViewOfFile`）を読み取る汎用I/O基盤を提供するJVM専用モジュールです。
シミュレーター固有の構造体レイアウトやパースロジックは持たず、`core:lmu-windows-data` / `core:ace-windows-data` / `core:iracing-windows-data` など、
Windows共有メモリからテレメトリを取得する各データモジュールに共通の下層基盤として使われます。

`SharedMemoryPollingSource` は、`SharedMemoryReader` を一定間隔でポーリングして `Flow<ByteBuffer>` として配信する
共通ロジック（open/close・再接続・排他制御・heap バッファへのコピー）を提供します。
間隔は `() -> Long` で受け取り、読み取りのたびに取得するため、変更は次の待機から反映されます。保存された間隔の Flow は `asIntervalProvider` でこの形に変換します。
呼び出し元が渡す `changeKey`（LMU は Scoring と自車 Telemetry の経過時間、ACE は `packetId`、iRacing は最新バッファの `tickCount`）が前回コピーしたバッファと同じ間は、
コピーも配信もしません。後から購読した側には最後にコピーしたバッファを配信し、読み取れない状態や全購読の解除後は破棄します。
`isCopyConsistent` を渡すと、書き込みと重なったコピー（iRacing が判定）を配信せず、次のポーリングで読み直します。
複数の購読が同じ変換を使う場合は `sharedMappedFlow` を使うと、変換は購読の数によらず1回だけ、生成時に渡したスコープのディスパッチャで実行します。`distinctKey` を渡すと、そのキーが前回配信したバッファと同じ間は変換も配信も行いません（`changeKey` より粗いキーで変換頻度を抑える用途）。読み取れない状態（null）は常に通し、再接続後は同じキーでも配信します。接続判定など reader への
追加操作が必要な呼び出し元は `withReaderLock` を使うことで、ポーリングループと同じ排他制御の下で安全に実行できます。

`sampledFlow` は、全体をコピーせずに一部の値だけを指定した間隔で読み取ります。ポーリングより短い間隔で一瞬の値を拾う用途（LMU と ACE の FFB クリッピング）に使います。reader の open/close はしないので、`bufferFlow` などと同時に購読します。

`peakAbsoluteValue` は、バッファの値と `sampledFlow` の値を合わせ、前回の配信以降の絶対値の最大を配信します（ポーリング間隔の2倍、最低 200ms より古い値は捨てます）。LMU と ACE の FFB クリッピングが利用します。

`SharedMemoryConnectionMonitor` は、接続判定（reader を開き直して読み取り、変化の目印になる値が一定時間変わらなければ切断とみなす）を共通化します。
既定の時刻は単調増加する `monotonicTimeMs()` で、システム時計が戻っても切断を検知できます。

`convertOnDefaultDispatcher()` は、共有メモリのバッファの変換を購読側のスレッドではなく `Dispatchers.Default` で実行し、バッファを持たせず（`Channel.RENDEZVOUS`）結果を購読側へ渡す共通の拡張関数です。LMU / ACE / ACR / iRacing の各 Repository が利用します。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-windows-shared-memory.svg)
<!-- MODULE-GRAPH-END -->

## Kernel32の遅延初期化テスト

`Kernel32FileMappingTest` は `INSTANCE` の初回参照までライブラリを取得しないこと、
`kernel32` を指定したJNAプロキシを一度だけ生成して再利用すること、
ロード失敗を伝播し次の参照で再試行することを検証します。
`Native.load` は実行し、DLL取得の境界である `NativeLibrary.getInstance` だけをモック化します。
モックは各テストの `finally` で解除します。

`by lazy` の保持値が他のテストへ残らないよう、対象インターフェースとその生成クラスだけを
テストごとのクラスローダーで読み込み、リフレクションで `INSTANCE` を参照します。
JNAやKotlinのクラスは通常のクラスローダーを共有します。本物のWindows DLLは読み込みません。
