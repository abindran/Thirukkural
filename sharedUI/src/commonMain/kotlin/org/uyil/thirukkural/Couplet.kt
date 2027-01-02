package org.uyil.thirukkural

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.TextAutoSize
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
import org.uyil.thirukkural.kurals.Kural
import org.uyil.thirukkural.layout.Space
import org.uyil.thirukkural.theme.dp

private val smallestFontSize = 1.sp
private val tamil = SpanStyle(localeList = LocaleList("ta")) // No I18N

@Composable
internal fun Couplet(kural: Kural, lineStyle: TextStyle, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Space.Sm.dp)) {
        Text(AnnotatedString(kural.chapter, tamil), modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = AnnotatedString("${kural.firstLine}\n${kural.secondLine}", tamil),
            autoSize = TextAutoSize.StepBased(minFontSize = smallestFontSize, maxFontSize = lineStyle.fontSize),
            softWrap = false,
            style = lineStyle,
        )
    }
}
