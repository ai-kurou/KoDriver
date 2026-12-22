# iracing-windows-data

iRacing（Windows）向けのデータ実装を提供する Kotlin Multiplatform モジュール（JVM + Android）。

iRacing の共有メモリ（`Local\IRSDKMemMapFileName`）は、ヘッダーに変数の定義（名前・型・オフセット）が並ぶ可変レイアウトで、値はリングバッファのうち `tickCount` が最大の1つから読む。LMU / ACE / ACR のような固定オフセットの Mapper は流用できないため、`parser` パッケージの純粋なパーサで読む。

現時点の実装は JVM 側のパーサ（`internal`）だけで、Repository・Source・Mapper、Android の WebSocket 受信は後続の PR で実装する。

## パーサ（`parser` パッケージ）

- `IracingWindowsLayoutParser`: `ByteBuffer`（共有メモリ全体）からヘッダーと変数ヘッダーを読み、`IracingWindowsFrame` を返す。ヘッダーが範囲外などで読めない場合は null。変数名からオフセットへの表は、`numVars` と `varHeaderOffset` が変わったときだけ作り直す（インスタンスは状態を持つので、共有メモリごとに1つ使う）。
- `IracingWindowsFrame`: `tickCount` が最大のバッファから、`getInt` / `getBitField` / `getFloat` / `getDouble` / `getBoolean` で名前を指定して値を読む。見つからない・型が違う・配列の範囲外・バッファからはみ出す場合は null（iRacing のバージョンで変数が増減するため）。`read { ... }` で包むと、読み取り中に最新バッファの `tickCount` が変わった場合に結果を捨てる。
- バイトオーダーは渡された `ByteBuffer` の設定にかかわらずリトルエンディアンとして読む。
- 共有メモリのサイズ（`IRACING_SHARED_MEMORY_SIZE_BYTES = 1164 * 1024`）は pyirsdk などの実装が使う値で、公式 SDK（`irsdk_defines.h`）と実機での確認は未実施。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-iracing-windows-data.svg)
<!-- MODULE-GRAPH-END -->
