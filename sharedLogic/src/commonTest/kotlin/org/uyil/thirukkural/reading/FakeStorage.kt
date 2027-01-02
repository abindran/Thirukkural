package org.uyil.thirukkural.reading

internal class FakeStorage(private val values: MutableMap<String, String> = mutableMapOf()) : Storage {
    override fun read(key: String): String? = values[key]

    override fun write(key: String, value: String) {
        values[key] = value
    }
}
