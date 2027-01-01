package org.uyil.thirukkural

/** The platform that the app runs on. */
public interface Platform {
    /** The name and version that users see, such as `Android 37`. */
    public val name: String
}

/** Returns the platform that the app runs on. */
public expect fun getPlatform(): Platform
