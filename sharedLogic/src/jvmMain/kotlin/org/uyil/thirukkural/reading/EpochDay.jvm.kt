package org.uyil.thirukkural.reading

import java.util.TimeZone
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal actual fun getUtcOffset(epochSeconds: Long): Int = TimeZone.getDefault().getOffset(epochSeconds.seconds.inWholeMilliseconds).milliseconds.inWholeSeconds.toInt()
