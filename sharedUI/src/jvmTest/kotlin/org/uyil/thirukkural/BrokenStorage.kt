package org.uyil.thirukkural

import org.uyil.thirukkural.reading.Storage

internal object BrokenStorage : Storage {
    override fun read(key: String): String? = null

    override fun write(key: String, value: String) = Unit
}
