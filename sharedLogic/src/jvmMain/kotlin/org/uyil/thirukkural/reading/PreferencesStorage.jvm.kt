package org.uyil.thirukkural.reading

import java.util.prefs.Preferences

internal class PreferencesStorage(private val preferences: Preferences) : Storage {
    override fun read(key: String): String? = preferences.get(key, null)

    override fun write(key: String, value: String) {
        preferences.put(key, value)
    }
}

/** Returns the storage of the desktop app. */
public fun createStorage(): Storage = PreferencesStorage(Preferences.userRoot().node("org/uyil/thirukkural")) // No I18N
