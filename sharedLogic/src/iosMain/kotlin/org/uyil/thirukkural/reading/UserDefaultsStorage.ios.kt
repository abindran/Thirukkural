package org.uyil.thirukkural.reading

import platform.Foundation.NSUserDefaults

internal class UserDefaultsStorage(private val defaults: NSUserDefaults) : Storage {
    override fun read(key: String): String? = defaults.stringForKey(key)

    override fun write(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }
}

/** Returns the storage of the iOS app. */
public fun createStorage(): Storage = UserDefaultsStorage(NSUserDefaults.standardUserDefaults)
