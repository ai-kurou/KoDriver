package kurou.kodriver.domain.lmuwindows.model

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsRaceFlagsDataTest {
    @Test
    fun `完走状態を送らないサーバーのJSONは未完走として復元する`() {
        val json =
            """{"gamePhase":"GREEN_FLAG","yellowFlagState":"NONE","sectorFlags":["CLEAR","CLEAR","CLEAR"],""" +
                """"playerFlag":"GREEN","playerUnderYellow":false}"""

        val decoded = Json.decodeFromString<LmuWindowsRaceFlagsData>(json)

        assertEquals(FinishStatus.NONE, decoded.playerFinishStatus)
        assertEquals(
            decoded.copy(playerFinishStatus = FinishStatus.FINISHED),
            Json.decodeFromString<LmuWindowsRaceFlagsData>(
                Json.encodeToString(decoded.copy(playerFinishStatus = FinishStatus.FINISHED)),
            ),
        )
    }
}
