package org.uyil.thirukkural.i18n

internal object EnglishDictionary : Dictionary {
    override val appName = "Thirukkural"
    override val greetingButton = "Click me!"
    override val browserUnknown = "Unknown"

    override fun greetingHello(name: String) = "Hello, $name!"

    override fun greetingFromCompose(greeting: String) = "Compose: $greeting"

    override fun greetingFromReact(greeting: String) = "React: $greeting"
}
