package org.uyil.thirukkural

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList
import org.uyil.thirukkural.kurals.Kural
import org.uyil.thirukkural.theme.couplet

private val tamil = SpanStyle(localeList = LocaleList("ta")) // No I18N

@Composable
internal fun Couplet(kural: Kural, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(AnnotatedString(kural.chapter, tamil), modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        Text(AnnotatedString(kural.firstLine, tamil), style = MaterialTheme.typography.couplet)
        Text(AnnotatedString(kural.secondLine, tamil), style = MaterialTheme.typography.couplet)
    }
}
