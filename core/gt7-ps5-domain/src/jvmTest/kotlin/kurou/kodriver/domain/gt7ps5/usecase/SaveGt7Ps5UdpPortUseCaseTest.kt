package kurou.kodriver.domain.gt7ps5.usecase

import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_UDP_PORT_ALTERNATE
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_UDP_PORT_DEFAULT
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5UdpPortPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertFailsWith

class SaveGt7Ps5UdpPortUseCaseTest {
    private val repository: Gt7Ps5UdpPortPreferencesRepository = mockk(relaxUnitFun = true)

    @Test
    fun `33740と33741を保存できる`() =
        runTest {
            listOf(GT7_PS5_UDP_PORT_DEFAULT, GT7_PS5_UDP_PORT_ALTERNATE).forEach { port ->
                SaveGt7Ps5UdpPortUseCase(repository)(port)

                coVerify(exactly = 1) { repository.savePort(port) }
            }
            confirmVerified(repository)
        }

    @Test
    fun `33740でも33741でもない値はIllegalArgumentExceptionをスローする`() =
        runTest {
            val useCase = SaveGt7Ps5UdpPortUseCase(repository)

            assertFailsWith<IllegalArgumentException> { useCase(33739) }
            assertFailsWith<IllegalArgumentException> { useCase(33742) }
            assertFailsWith<IllegalArgumentException> { useCase(0) }

            confirmVerified(repository)
        }
}
