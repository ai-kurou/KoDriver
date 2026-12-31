package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.pressureKpaFromPsi
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsTyrePressureReadoutTextTest {
    @Test
    fun `警告の既定文言は輪名とpsiに置換し既知のプレースホルダーは未知に含めない`() {
        listOf(
            ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT to "タイヤ空気圧低下 リアライト 24.5PSI",
            ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT to "タイヤ空気圧上昇 リアライト 24.5PSI",
        ).forEach { (template, expected) ->
            assertEquals(
                expected,
                formatAcrWindowsTyrePressureWarningReadoutText(
                    template,
                    WheelIndex.REAR_RIGHT,
                    pressureKpaFromPsi(24.5),
                ),
            )
            assertEquals(emptyList(), findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders(template))
        }
        assertEquals(
            listOf("{x}"),
            findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders("{wheel}{kpa}{psi}{x}"),
        )
        listOf("フロントレフト", "フロントライト", "リアレフト", "リアライト").zip(WheelIndex.entries).forEach { (name, wheel) ->
            assertEquals(
                name,
                formatAcrWindowsTyrePressureWarningReadoutText("{wheel}", wheel, pressureKpaFromPsi(0.0)),
            )
        }
    }

    @Test
    fun `未知のプレースホルダーは重複なく返しそのまま残す`() {
        val template = "{wheel}{kpa} {psi}{x}{wheel}"
        assertEquals(
            "{wheel}26.0 26.0{x}{wheel}",
            formatAcrWindowsTyrePressureReadoutText(template, pressureKpaFromPsi(26.0)),
        )
        assertEquals(listOf("{wheel}", "{x}"), findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template))
    }
}
