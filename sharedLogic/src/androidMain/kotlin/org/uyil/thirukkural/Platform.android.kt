package org.uyil.thirukkural

import android.os.Build

private class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}" // No I18N
}

public actual fun getPlatform(): Platform = AndroidPlatform()
