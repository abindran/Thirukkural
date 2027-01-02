package org.uyil.thirukkural

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.painterResource
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.kurals.Kural
import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.kurals.getMeaning
import org.uyil.thirukkural.layout.Space
import org.uyil.thirukkural.theme.dp
import thirukkural.sharedui.generated.resources.Res
import thirukkural.sharedui.generated.resources.check_24px

@Composable
internal fun Meanings(kural: Kural, chosen: Meaning, onMeaningChange: (Meaning) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Space.Md.dp)) {
        Text(text = getDictionary().meaningsTitle.inLanguage(TAMIL), modifier = Modifier.semantics { heading() }, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
        FlowRow(modifier = Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(Space.Sm.dp)) {
            Meaning.entries.forEach { meaning ->
                MeaningChip(getDictionary().meaningName(meaning), isChosen = meaning == chosen, onClick = { onMeaningChange(meaning) })
            }
        }
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(Space.Sm.dp)) {
                Text(kural.getMeaning(chosen).inLanguage(chosen.language), style = MaterialTheme.typography.bodyLarge)
                Text(getDictionary().meaningAuthors(chosen), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun MeaningChip(name: String, isChosen: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilterChip(
        selected = isChosen,
        onClick = onClick,
        label = { Text(name) },
        modifier = modifier.semantics { role = Role.RadioButton },
        leadingIcon = if (isChosen) {
            { Icon(painterResource(Res.drawable.check_24px), null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
        } else {
            null
        },
    )
}
