package org.uyil.thirukkural.reading

import kotlin.time.Clock

private const val SECONDS_IN_DAY = 86_400

/** Returns today's date on the reader's device, as the number of days since 1 January 1970. */
public fun getEpochDay(): Int {
    val now = Clock.System.now().epochSeconds

    return toEpochDay(now, getUtcOffset(now))
}

internal fun toEpochDay(epochSeconds: Long, utcOffset: Int): Int = (epochSeconds + utcOffset).floorDiv(SECONDS_IN_DAY).toInt()

/** Returns how many seconds the clock of the device is ahead of UTC at a moment. */
internal expect fun getUtcOffset(epochSeconds: Long): Int
