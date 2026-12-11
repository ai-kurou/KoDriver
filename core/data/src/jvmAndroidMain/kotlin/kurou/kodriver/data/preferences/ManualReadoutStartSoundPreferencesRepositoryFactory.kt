package kurou.kodriver.data.preferences

import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository

/** ManualReadoutStartSoundPreferences Repository の永続化実装を生成する。 */
internal fun createManualReadoutStartSoundPreferencesRepository(
    directory: String,
): ManualReadoutStartSoundEnabledPreferencesRepository =
    ManualReadoutStartSoundPreferencesRepositoryImpl(
        createManualReadoutStartSoundPreferencesDataStore(directory),
    )
