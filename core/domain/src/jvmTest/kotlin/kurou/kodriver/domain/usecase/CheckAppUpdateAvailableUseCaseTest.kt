package kurou.kodriver.domain.usecase

import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AppUpdate
import kurou.kodriver.domain.repository.AppUpdateRepository
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CheckAppUpdateAvailableUseCaseTest {
    private val repository: AppUpdateRepository = mockk()

    private fun createUseCase(release: AppUpdate?): CheckAppUpdateAvailableUseCase {
        coEvery { repository.getLatestRelease() } returns release
        return CheckAppUpdateAvailableUseCase(repository)
    }

    @Test
    fun `最新リリースがnullのとき新バージョンなしと判定する`() =
        runTest {
            val useCase = createUseCase(null)

            assertFalse(useCase("1.0.0"))
            coVerify(exactly = 1) { repository.getLatestRelease() }
            confirmVerified(repository)
        }

    @Test
    fun `最新バージョンが現在より上のとき新バージョンありと判定する`() =
        runTest {
            val cases =
                listOf(
                    Triple("パッチだけ上", "v1.0.1", "1.0.0"),
                    Triple("マイナーだけ上", "v1.1.0", "1.0.9"),
                    Triple("メジャーだけ上", "v2.0.0", "1.9.9"),
                )
            cases.forEach { (name, latest, current) ->
                clearMocks(repository)
                val useCase = createUseCase(AppUpdate(latest))

                assertTrue(useCase(current), "$name: latest=$latest current=$current")
                coVerify(exactly = 1) { repository.getLatestRelease() }
                confirmVerified(repository)
            }
        }

    @Test
    fun `最新バージョンが現在以下のとき新バージョンなしと判定する`() =
        runTest {
            val cases =
                listOf(
                    Triple("同じ", "v1.0.0", "1.0.0"),
                    Triple("古い", "v0.9.9", "1.0.0"),
                    Triple("数値以外のセグメントは0扱い", "v1.0.alpha", "1.0.0"),
                )
            cases.forEach { (name, latest, current) ->
                clearMocks(repository)
                val useCase = createUseCase(AppUpdate(latest))

                assertFalse(useCase(current), "$name: latest=$latest current=$current")
                coVerify(exactly = 1) { repository.getLatestRelease() }
                confirmVerified(repository)
            }
        }

    @Test
    fun `タグにvプレフィックスがない場合でも正しく比較する`() =
        runTest {
            val useCase = createUseCase(AppUpdate("1.1.0"))

            assertTrue(useCase("1.0.0"))
            coVerify(exactly = 1) { repository.getLatestRelease() }
            confirmVerified(repository)
        }

    @Test
    fun `現在バージョンにvプレフィックスがある場合でも正しく比較する`() =
        runTest {
            val useCase = createUseCase(AppUpdate("v1.1.0"))

            assertTrue(useCase("v1.0.0"))
            coVerify(exactly = 1) { repository.getLatestRelease() }
            confirmVerified(repository)
        }

    @Test
    fun `バージョンのセグメントが3未満の場合は不足分を0として扱う`() =
        runTest {
            val useCase = createUseCase(AppUpdate("v2"))

            assertTrue(useCase("1"))
            coVerify(exactly = 1) { repository.getLatestRelease() }
            confirmVerified(repository)
        }
}
