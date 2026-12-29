# other-shared-memory-polling-interval-detail

デスクトップ版の接続設定「共有メモリの読み出し間隔」の詳細ペイン。25 / 50 / 100 / 200 / 500ms からラジオボタンで選び、選んだ時点で保存する。標準は100ms。保存済みの値が選択肢にない場合は、どれも選択しない。

`ObserveSharedMemoryPollingIntervalUseCase` で保存済みの間隔を監視し、`SaveSharedMemoryPollingIntervalUseCase` で保存する。保存した値は各シミュレーターの共有メモリ読み取りに反映され、再起動は不要。LMU と ACE の FFB クリッピングの読み取り（10ms 固定）には影響しない。

`SharedMemoryPollingIntervalPreferencesRepository` はデスクトップ版にしかないため、Koin モジュール（`otherSharedMemoryPollingIntervalDetailModule`）は expect/actual とし、Android の actual は何も登録しない。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-other-shared-memory-polling-interval-detail.svg)
<!-- MODULE-GRAPH-END -->
