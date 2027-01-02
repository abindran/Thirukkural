package org.uyil.thirukkural

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.sp
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.kurals.Kural
import org.uyil.thirukkural.kurals.getTransliteration
import org.uyil.thirukkural.layout.Space
import org.uyil.thirukkural.theme.dp

internal const val TAMIL = "ta" // No I18N
private const val TAMIL_IN_ENGLISH_LETTERS = "ta-Latn" // No I18N
private val smallestFontSize = 1.sp

/** Says where [kural] belongs: its part, section, and chapter, and its number in the whole work. */
@Composable
internal fun KuralPlace(kural: Kural, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Space.Sm.dp)) {
        Caption("${kural.part} › ${kural.section}")
        Text(kural.chapter.inLanguage(TAMIL), modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        Caption(getDictionary().kuralNumber(kural.number))
    }
}

@Composable
internal fun Couplet(kural: Kural, lineStyle: TextStyle, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Space.Md.dp)) {
        TwoLines("${kural.firstLine}\n${kural.secondLine}".inLanguage(TAMIL), lineStyle)
        TwoLines(kural.getTransliteration().inLanguage(TAMIL_IN_ENGLISH_LETTERS), MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        Caption(getDictionary().kuralNumberInChapter(kural.numberInChapter))
    }
}

@Composable
private fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(text = text.inLanguage(TAMIL), modifier = modifier, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun TwoLines(text: AnnotatedString, style: TextStyle, modifier: Modifier = Modifier) {
    SelectionContainer(modifier = modifier) {
        Text(text = text, autoSize = TextAutoSize.StepBased(minFontSize = smallestFontSize, maxFontSize = style.fontSize), softWrap = false, style = style)
    }
}

/** Marks this text with the BCP 47 [tag] of its language, so that screen readers pick the right voice. */
internal fun String.inLanguage(tag: String): AnnotatedString = AnnotatedString(this, SpanStyle(localeList = LocaleList(tag)))
