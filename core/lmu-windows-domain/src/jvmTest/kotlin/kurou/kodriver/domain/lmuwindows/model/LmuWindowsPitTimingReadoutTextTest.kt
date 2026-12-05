package kurou.kodriver.domain.lmuwindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsPitTimingReadoutTextTest {
    @Test
    fun `1以上の周回数は通常既定文言を置換する`() {
        mapOf(
            PitTimingSource.VirtualEnergy to LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT,
            PitTimingSource.TyreWear to LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_READOUT_TEXT_DEFAULT,
            PitTimingSource.Fuel to LMU_WINDOWS_PIT_TIMING_FUEL_READOUT_TEXT_DEFAULT,
        ).forEach { (source, default) ->
            listOf(1, 3).forEach { laps ->
                assertEquals(
                    default.replace("{laps}", laps.toString()),
                    defaultLmuWindowsPitTimingReadoutText(source, laps),
                )
            }
        }
    }

    @Test
    fun `0以下の周回数は切迫既定文言を返す`() {
        mapOf(
            PitTimingSource.VirtualEnergy to LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_IMMINENT_READOUT_TEXT_DEFAULT,
            PitTimingSource.TyreWear to LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_IMMINENT_READOUT_TEXT_DEFAULT,
            PitTimingSource.Fuel to LMU_WINDOWS_PIT_TIMING_FUEL_IMMINENT_READOUT_TEXT_DEFAULT,
        ).forEach { (source, imminent) ->
            listOf(0, -1).forEach { laps ->
                assertEquals(imminent, defaultLmuWindowsPitTimingReadoutText(source, laps))
            }
        }
    }
}
