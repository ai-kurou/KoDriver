# other-shared-memory-polling-interval-detail

デスクトップ版の接続設定「共有メモリの読み出し間隔」の詳細ペイン。25 / 50 / 100 / 200 / 500ms からラジオボタンで選び、選んだ時点で保存する。標準は100ms。保存済みの値が選択肢にない場合は、どれも選択しない。

`ObserveSharedMemoryPollingIntervalUseCase` で保存済みの間隔を監視し、`SaveSharedMemoryPollingIntervalUseCase` で保存する。保存した値は、まだ共有メモリの読み出し処理には反映されない。

`SharedMemoryPollingIntervalPreferencesRepository` はデスクトップ版にしかないため、Koin モジュール（`otherSharedMemoryPollingIntervalDetailModule`）は expect/actual とし、Android の actual は何も登録しない。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-other-shared-memory-polling-interval-detail.svg)
<!-- MODULE-GRAPH-END -->
