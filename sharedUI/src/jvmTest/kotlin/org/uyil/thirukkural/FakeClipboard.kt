package org.uyil.thirukkural

import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard

internal class FakeClipboard : Clipboard {
    var entry: ClipEntry? = null

    override suspend fun getClipEntry(): ClipEntry? = entry

    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        entry = clipEntry
    }
}
