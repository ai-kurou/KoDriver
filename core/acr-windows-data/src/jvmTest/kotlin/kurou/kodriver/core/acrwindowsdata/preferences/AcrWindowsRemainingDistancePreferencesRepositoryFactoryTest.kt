package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

private const val DISTANCE_TEXT = ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT
private const val PROGRESS_TEXT = ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsRemainingDistancePreferencesRepositoryFactoryTest {
    private val tempDir = Files.createTempDirectory("kodriver_acr_remaining_distance_repository_test").toFile()
    private val dataStoreScope = CoroutineScope(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() {
        runBlocking { dataStoreScope.coroutineContext.job.cancelAndJoin() }
        tempDir.deleteRecursively()
    }

    @Test
    fun `初期値は1000メートルと2等分で、保存した値を読み出せ、リセットで初期値に戻る`() =
        runTest {
            val repository =
                createAcrWindowsRemainingDistancePreferencesRepository(
                    directory = tempDir.absolutePath,
                    scope = dataStoreScope,
                )
            assertEquals(ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT, repository.observeThresholdMeters().first())

            assertEquals(ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT, repository.observeProgressDivisions().first())

            repository.saveThresholdMeters(2500)
            repository.saveProgressDivisions(4)
            assertEquals(DISTANCE_TEXT, repository.observeDistanceReadoutText().first())
            assertEquals(PROGRESS_TEXT, repository.observeProgressReadoutText().first())
            repository.saveDistanceReadoutText("あと{distance}")
            repository.saveProgressReadoutText("{progress}です")
            assertEquals("あと{distance}", repository.observeDistanceReadoutText().first())
            assertEquals("{progress}です", repository.observeProgressReadoutText().first())
            assertEquals(2500, repository.observeThresholdMeters().first())
            assertEquals(4, repository.observeProgressDivisions().first())

            repository.resetToDefault()
            assertEquals(ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT, repository.observeThresholdMeters().first())
            assertEquals(ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT, repository.observeProgressDivisions().first())
            assertEquals(DISTANCE_TEXT, repository.observeDistanceReadoutText().first())
            assertEquals(PROGRESS_TEXT, repository.observeProgressReadoutText().first())
        }
}
