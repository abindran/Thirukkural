package org.uyil.thirukkural.colors

import org.uyil.thirukkural.toTokenName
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
    public val tokenName: String = toTokenName()
}
