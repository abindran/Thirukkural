package org.uyil.thirukkural.reading

/** Keeps short texts on the device after the app closes. */
public interface Storage {
    /** Returns the text saved under [key], or `null` if there is none or it cannot be read. */
    public fun read(key: String): String?

    /** Saves [value] under [key]. If the device cannot save it, nothing happens. */
    public fun write(key: String, value: String)
}
