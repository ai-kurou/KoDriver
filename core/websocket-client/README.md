# core:websocket-client

KoDriver サーバーの WebSocket エンドポイントへ接続する Android 向けクライアントの共通部品です。

- `createWebSocketHttpClient`: ping 間隔を設定した WebSocket 用の `HttpClient` を生成する
- `HttpClient.webSocketFlow`: 再接続付きでテキストフレームを受信し、デコードした値を `Flow` で流す
- `Flow<String?>.connectWhenIpAvailable`: サーバーの IP が null の間は接続せず、値があれば接続する。IP が変わると前の接続を打ち切る

`:core:data`・`:core:lmu-windows-data`・`:core:ace-windows-data`・`:core:acr-windows-data`・`:core:iracing-windows-data` が利用します。`:core:domain` には依存しません（エラー記録は Sentry へ直接送ります）。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-websocket-client.svg)
<!-- MODULE-GRAPH-END -->
