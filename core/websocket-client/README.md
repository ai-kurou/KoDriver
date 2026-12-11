# core:websocket-client

KoDriver サーバーの WebSocket エンドポイントへ接続する Android 向けクライアントの共通部品です。

- `createWebSocketHttpClient`: ping 間隔を設定した WebSocket 用の `HttpClient` を生成する
- `HttpClient.webSocketFlow`: 再接続付きでテキストフレームを受信し、デコードした値を `Flow` で流す

`:core:data`・`:core:lmu-windows-data`・`:core:ace-windows-data`・`:core:acr-windows-data` が利用します。依存先は `:core:domain` のみです。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-websocket-client.svg)
<!-- MODULE-GRAPH-END -->
