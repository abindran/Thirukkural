package org.uyil.thirukkural.reading

import kotlin.js.Date
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal actual fun getUtcOffset(epochSeconds: Long): Int = -Date(epochSeconds.seconds.inWholeMilliseconds).getTimezoneOffset().minutes.inWholeSeconds.toInt()
