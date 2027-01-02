package org.uyil.thirukkural.reading

import android.content.Context
import android.content.SharedPreferences

private class SharedPreferencesStorage(private val preferences: SharedPreferences) : Storage {
    override fun read(key: String): String? = preferences.getString(key, null)

    override fun write(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}

/** Returns the storage of the Android app. */
public fun createStorage(context: Context): Storage = SharedPreferencesStorage(context.getSharedPreferences("reading", Context.MODE_PRIVATE)) // No I18N
