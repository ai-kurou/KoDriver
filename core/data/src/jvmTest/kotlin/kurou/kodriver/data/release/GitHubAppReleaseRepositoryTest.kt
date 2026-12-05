package kurou.kodriver.data.release

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GitHubAppReleaseRepositoryTest {
    @Test
    fun `tag_nameを含むJSONのときAppUpdateとして返す`() =
        runTest {
            val repository =
                GitHubAppReleaseRepository(
                    fetch = { """{"tag_name":"v1.2.3","name":"Release 1.2.3"}""" },
                )

            val update = repository.getLatestRelease()

            assertEquals("v1.2.3", update?.tagName)
        }

    @Test
    fun `最新リリースを取得できないときnullを返す`() =
        runTest {
            listOf<Pair<String, suspend () -> String?>>(
                "fetchがnull" to { null },
                "tag_nameが含まれない" to { """{"message":"Not Found"}""" },
                "tag_nameがnull" to { """{"tag_name":null}""" },
                "fetchが例外をスロー" to { error("network error") },
            ).forEach { (case, fetch) ->
                val repository = GitHubAppReleaseRepository(fetch = fetch)

                assertNull(repository.getLatestRelease(), case)
            }
        }

    @Test
    fun `fetchがCancellationExceptionをスローするとき再スローする`() =
        runTest {
            val repository = GitHubAppReleaseRepository(fetch = { throw CancellationException() })

            assertFailsWith<CancellationException> { repository.getLatestRelease() }
        }

    @Test
    fun `GitHubの最新リリースURLだけ許可する`() {
        listOf(
            "https://api.github.com/repos/ai-kurou/KoDriver/releases/latest" to true,
            "http://api.github.com/repos/ai-kurou/KoDriver/releases/latest" to false,
            "https://example.com/repos/ai-kurou/KoDriver/releases/latest" to false,
            "https://api.github.com/repos/other-owner/OtherRepo/releases/latest" to false,
            "https://api.github.com/repos/ai-kurou/KoDriver/releases/latest?redirect=https://example.com" to false,
            "https://api.github.com/repos/ai-kurou/KoDriver/releases/latest#fragment" to false,
        ).forEach { (uri, expected) ->
            assertEquals(expected, URI(uri).isAllowedGitHubLatestReleaseUri(), uri)
        }
    }
}
