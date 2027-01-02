package org.uyil.thirukkural.colors

import kotlin.js.JsExport

/** What a color is used for. */
@JsExport
public enum class ColorRole {
    Background,
    Surface,
    Text,
    TextSecondary,
    Border,
    Primary,
    OnPrimary,
    PrimaryBackground,
    Success,
    OnSuccess,
    SuccessText,
    SuccessBackground,
    Warning,
    OnWarning,
    WarningText,
    WarningBackground,
    Error,
    OnError,
    ErrorText,
    ErrorBackground,
    Info,
    OnInfo,
    InfoText,
    InfoBackground,
    ;

    /** The name in the design file and in CSS, such as `text-secondary`. */
    public val tokenName: String = name.fold("") { token, letter -> if (letter.isUpperCase() && token.isNotEmpty()) "$token-${letter.lowercase()}" else token + letter.lowercase() }
}
