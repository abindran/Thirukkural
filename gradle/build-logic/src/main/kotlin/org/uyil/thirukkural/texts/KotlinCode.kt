package org.uyil.thirukkural.texts

import java.io.File

internal fun String.toKotlin(): String {
    val text = replace("""\""", """\\""").replace("\"", """\"""").replace("$", """\$""")

    return """"$text""""
}

internal fun File.emptyFolder() {
    check(deleteRecursively() && mkdirs()) { "Cannot empty $this." }
}
