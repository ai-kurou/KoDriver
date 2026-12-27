package kurou.kodriver.core.windowshotkeydata

import kurou.kodriver.core.windowshotkeydata.repository.ManualReadoutHotkeyRepositoryImpl
import kurou.kodriver.core.windowshotkeydata.repository.WakeWordHotkeyRepositoryImpl
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.manualreadout.util.isFakeHotkeyEnabled
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.speechrecognition.repository.WakeWordHotkeyRepository
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** [useFakeHotkey] が true なら開発用の疑似ホットキーを、それ以外は OS ごとの本来の実装を返す。 */
internal fun createGlobalHotkeySource(useFakeHotkey: Boolean = isFakeHotkeyEnabled()): GlobalHotkeySource =
    if (useFakeHotkey) AwtFakeGlobalHotkeySource() else WindowsGlobalHotkeySource.create()

/** 手動セットの読み上げとウェイクワードのホットキー。登録は Repository 内で共有する。 */
public val windowsHotkeyDataModule: Module =
    module {
        single<GlobalHotkeySource> { createGlobalHotkeySource() }
        single<ManualReadoutHotkeyRepository> {
            ManualReadoutHotkeyRepositoryImpl(
                source = get(),
                setRepositories = Simulator.entries.associateWith { get(named(it.id)) },
                simulatorRepository = get(),
            )
        }
        single<WakeWordHotkeyRepository> {
            WakeWordHotkeyRepositoryImpl(source = get(), preferencesRepository = get())
        }
    }
