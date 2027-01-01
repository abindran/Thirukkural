package org.uyil.thirukkural

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}" // No I18N
}

actual fun getPlatform(): Platform = AndroidPlatform()
