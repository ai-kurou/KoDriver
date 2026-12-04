package kurou.kodriver.domain.serverconnection.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.domain.serverconnection.repository.AccessLocalNetworkPermissionRepository
import kotlin.test.Test
import kotlin.test.assertTrue

class CheckAccessLocalNetworkPermissionGrantedUseCaseTest {
    private val repository: AccessLocalNetworkPermissionRepository = mockk()

    @Test
    fun `Repositoryがtrueを返す場合trueを返す`() {
        every { repository.isGranted() } returns true

        assertTrue(CheckAccessLocalNetworkPermissionGrantedUseCase(repository)())
        verify(exactly = 1) { repository.isGranted() }
        confirmVerified(repository)
    }
}
