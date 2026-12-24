package kurou.kodriver.feature.otherloglist

import kurou.kodriver.domain.util.MILLISECONDS_PER_DAY
import kurou.kodriver.domain.util.MILLISECONDS_PER_HOUR
import kurou.kodriver.domain.util.decomposeDurationMs
import kurou.kodriver.domain.util.padStartZero

internal fun formatTelemetryLogTime(createdAt: Long): String = formatTimeOfDay(createdAt)

private fun formatTimeOfDay(milliseconds: Long): String {
    val millisInDay = (milliseconds + JST_OFFSET_MILLIS).floorMod(MILLISECONDS_PER_DAY)
    return formatDuration(millisInDay)
}

private fun formatDuration(milliseconds: Long): String {
    val components = decomposeDurationMs(milliseconds)
    return "${components.hours.padStartZero(2)}:${components.minutes.padStartZero(2)}:" +
        "${components.seconds.padStartZero(2)}.${components.millis.padStartZero(3)}"
}

private fun Long.floorMod(other: Long): Long = ((this % other) + other) % other

private const val JST_OFFSET_MILLIS = 9 * MILLISECONDS_PER_HOUR
