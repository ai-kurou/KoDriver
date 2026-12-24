package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveIracingWindowsFlagEnabledStatesUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerIracingWindowsReadoutItemKeys()
    }

    val repository: IracingWindowsFlagPreferencesRepository = mockk()

    private lateinit var useCase: ObserveIracingWindowsFlagEnabledStatesUseCase

    @BeforeTest
    fun setUp() {
        useCase = ObserveIracingWindowsFlagEnabledStatesUseCase(repository)
    }

    @Test
    fun `永続化された値がない場合は全フラッグがデフォルトで有効になる`() =
        runTest {
            every { repository.observeFlagEnabledStates() } returns flowOf(emptyMap<ReadoutItemKey, Boolean>())

            val result: Map<ReadoutItemKey, Boolean> = useCase().first()

            val expected: Map<ReadoutItemKey, Boolean> =
                mapOf(
                    IracingWindowsReadoutItemKey.Flag.CheckeredFlag to true,
                    IracingWindowsReadoutItemKey.Flag.WhiteFlag to true,
                    IracingWindowsReadoutItemKey.Flag.GreenFlag to true,
                    IracingWindowsReadoutItemKey.Flag.YellowFlag to true,
                    IracingWindowsReadoutItemKey.Flag.RedFlag to true,
                    IracingWindowsReadoutItemKey.Flag.BlueFlag to true,
                    IracingWindowsReadoutItemKey.Flag.DebrisFlag to true,
                    IracingWindowsReadoutItemKey.Flag.CautionFlag to true,
                    IracingWindowsReadoutItemKey.Flag.BlackFlag to true,
                    IracingWindowsReadoutItemKey.Flag.DisqualifyFlag to true,
                    IracingWindowsReadoutItemKey.Flag.RepairFlag to true,
                )
            assertEquals(expected, result)
            verify(exactly = 1) { repository.observeFlagEnabledStates() }
            confirmVerified(repository)
        }

    @Test
    fun `永続化された値がデフォルトより優先される`() =
        runTest {
            every { repository.observeFlagEnabledStates() } returns
                flowOf(
                    mapOf(IracingWindowsReadoutItemKey.Flag.BlueFlag to false),
                )

            val result = useCase().first()

            assertEquals(false, result.getValue(IracingWindowsReadoutItemKey.Flag.BlueFlag))
            assertEquals(true, result.getValue(IracingWindowsReadoutItemKey.Flag.WhiteFlag))
            verify(exactly = 1) { repository.observeFlagEnabledStates() }
            confirmVerified(repository)
        }
}
