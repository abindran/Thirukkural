package org.uyil.thirukkural.reading

import org.uyil.thirukkural.kurals.Kural
import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.kurals.getFirstKural
import org.uyil.thirukkural.kurals.getKural

private const val KURAL_KEY = "kural" // No I18N
private const val MEANING_KEY = "meaning" // No I18N

/** Remembers in [storage] where the reader stopped and which meaning they chose. */
public class Bookmark(private val storage: Storage) {
    /** The couplet where the reader stopped, or the first one if none is saved. */
    public var kural: Kural
        get() = storage.read(KURAL_KEY)?.toIntOrNull()?.let(::getKural) ?: getFirstKural()
        set(value) = storage.write(key = KURAL_KEY, value = value.number.toString())

    /** The meaning that the reader chose last, or the first one if none is saved. */
    public var meaning: Meaning
        get() = storage.read(MEANING_KEY).let { name -> Meaning.entries.find { it.name == name } } ?: Meaning.entries.first()
        set(value) = storage.write(key = MEANING_KEY, value = value.name)
}
