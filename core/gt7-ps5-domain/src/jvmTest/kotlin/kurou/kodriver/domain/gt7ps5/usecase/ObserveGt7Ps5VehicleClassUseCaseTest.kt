package kurou.kodriver.domain.gt7ps5.usecase

import io.mockk.clearMocks
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5Repository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveGt7Ps5VehicleClassUseCaseTest {
    private val repo: Gt7Ps5Repository = mockk()

    @Test
    fun `invokeはリポジトリのtelemetryStreamからcarCategoryだけを取り出す`() =
        runTest {
            listOf("GR3", "").forEach { carCategory ->
                clearMocks(repo)
                val data = fakeGt7Ps5TelemetryData(carCategory = carCategory)
                every { repo.telemetryStream() } returns flowOf(data)
                val useCase = ObserveGt7Ps5VehicleClassUseCase(repo)

                val result = useCase().first()

                assertEquals(carCategory, result.name, "carCategory=$carCategory")
                verify(exactly = 1) { repo.telemetryStream() }
                confirmVerified(repo)
            }
        }
}
