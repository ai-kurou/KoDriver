# server-discovery-data

LAN 内の Windows 版 KoDriver サーバー（`:server`）の検出と、接続先への疎通確認を行う Repository を実装する JVM / Android マルチプラットフォームモジュールです。

- jvmMain: jmDNS で mDNS 広告（`MdnsConstants.KO_DRIVER_SERVICE_TYPE`）を検出する `JmdnsWindowsServerDiscoveryRepository`。`:server` と同じ基準で選んだすべての IPv4 アドレスで検出し、同じ名前のサーバーは1件にまとめる（アドレスの選び方は両モジュールの `MdnsAddresses.kt` にあるので、片方を変えたらもう片方も合わせる）。
- androidMain: `NsdManager` で検出する `NsdWindowsServerDiscoveryRepository`。
- jvmAndroidMain: UDP ブロードキャスト（PS5 の Remote Play 探索、ポート 9302）で LAN 内の PS5 を検出する `UdpPs5ConsoleDiscoveryRepository`（約5秒検索して Flow を完了する。PS4 など PS5 以外の応答は無視する）。起動中の PS5 には、ゲームごとの `Ps5GameProbe` で動いているかを確認し、確認できたら `DiscoveredConsole.runningGames` にそのゲーム（`Ps5Game`）を加えて一覧を更新する（確認は1件ずつ順に行う。応答がなくてもゲームが動いていないとは限らない）。対応ゲームを増やすときは、`Ps5Game` に値を足し、`Ps5GameProbe` の実装を `UdpPs5ConsoleDiscoveryRepository` の `gameProbes` に追加する。現在は GT7 のみで、`UdpGt7ResponseProbe` が GT7 のハートビート（ポート 33739）を送り、テレメトリのサイズの応答が返れば確認できたとする（33740 番が使用中なら別のポートで待ち受ける）。
- jvmAndroidMain: 指定した IPv4 アドレスのサーバーポートへ TCP 接続して確認する `TcpServerConnectivityRepository`。IPv4 形式でない接続先には接続しません。

いずれも `:core:server-connection-domain` の `WindowsServerDiscoveryRepository` / `Ps5ConsoleDiscoveryRepository` / `ServerConnectivityRepository` を実装し、`serverDiscoveryDataModule` でバインドします。
検出は Flow を購読している間だけ動き、購読が終わると停止します。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-server-discovery-data.svg)
<!-- MODULE-GRAPH-END -->
