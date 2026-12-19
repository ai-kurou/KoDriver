package kurou.kodriver.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AppInstallFailure
import kurou.kodriver.domain.repository.AppInstaller
import kotlin.test.Test
import kotlin.test.assertEquals

class InstallAppUpdateUseCaseTest {
    private val installer: AppInstaller = mockk()

    @Test
    fun `インストーラーの起動結果をそのまま返す`() =
        runTest {
            coEvery { installer.install("a.msi") } returns true
            coEvery { installer.install("b.msi") } returns false
            val useCase = InstallAppUpdateUseCase(installer)

            assertEquals(true, useCase("a.msi"))
            assertEquals(false, useCase("b.msi"))

            coVerify(exactly = 1) { installer.install("a.msi") }
            coVerify(exactly = 1) { installer.install("b.msi") }
            confirmVerified(installer)
        }

    @Test
    fun `ダウンロード前の権限確認と許可の要求をインストーラーへ委ねる`() =
        runTest {
            coEvery { installer.isInstallPermitted() } returns false
            every { installer.requestInstallPermission() } returns Unit
            val useCase = InstallAppUpdateUseCase(installer)

            assertEquals(false, useCase.isPermitted())
            useCase.requestPermission()

            coVerify(exactly = 1) { installer.isInstallPermitted() }
            verify(exactly = 1) { installer.requestInstallPermission() }
            confirmVerified(installer)
        }

    @Test
    fun `起動後のインストール失敗の待機をインストーラーへ委ねる`() =
        runTest {
            coEvery { installer.awaitInstallFailure() } returns AppInstallFailure.SignatureMismatch

            assertEquals(AppInstallFailure.SignatureMismatch, InstallAppUpdateUseCase(installer).awaitFailure())

            coVerify(exactly = 1) { installer.awaitInstallFailure() }
            confirmVerified(installer)
        }
}
