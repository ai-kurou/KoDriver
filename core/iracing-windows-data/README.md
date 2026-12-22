# iracing-windows-data

iRacing（Windows）向けのデータ実装を提供する Kotlin Multiplatform モジュール（JVM + Android）。

現時点ではモジュールの枠のみで、実装はない。JVM では Windows 共有メモリ（`:core:windows-shared-memory`）の読み取りとパースを、Android では KoDriver サーバーからの WebSocket 受信を後続の PR で実装する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-iracing-windows-data.svg)
<!-- MODULE-GRAPH-END -->
