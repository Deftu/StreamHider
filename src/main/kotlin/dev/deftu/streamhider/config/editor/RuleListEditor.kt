@file:OptIn(ExperimentalOneConfigUiApi::class)

package dev.deftu.streamhider.config.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.deftu.streamhider.config.StreamHiderConfig
import dev.deftu.streamhider.redact.CustomRules
import dev.deftu.streamhider.redact.LegacyText
import dev.deftu.streamhider.redact.RuleSet
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.components.Chip
import org.polyfrost.oneconfig.api.ui.v1.components.ControlSize
import org.polyfrost.oneconfig.api.ui.v1.components.ControlStyle
import org.polyfrost.oneconfig.api.ui.v1.components.IconButton
import org.polyfrost.oneconfig.api.ui.v1.components.LabeledField
import org.polyfrost.oneconfig.api.ui.v1.components.SurfaceKind
import org.polyfrost.oneconfig.api.ui.v1.components.Text
import org.polyfrost.oneconfig.api.ui.v1.components.TextButton
import org.polyfrost.oneconfig.api.ui.v1.components.TextField
import org.polyfrost.oneconfig.api.ui.v1.components.themedSurface
import org.polyfrost.oneconfig.api.ui.v1.theme.OneConfigTheme

private class RuleRow(val id: Int, val entry: CustomRules.Entry)

private var nextRowId = 0

private fun rows(source: String): List<RuleRow> = CustomRules.entries(source).map { RuleRow(nextRowId++, it) }

private fun encodeRows(rows: List<RuleRow>): String = CustomRules.encode(rows.map { it.entry })

@Composable
fun RuleListEditor(prop: Property<*>) {
    val rules = rememberStoredText(prop, ::rows, ::encodeRows)
    val theme = OneConfigTheme.current
    val spacing = theme.spacing
    val hiddenText = StreamHiderConfig.hiddenText.ifBlank { "[hidden]" }

    fun update(id: Int, entry: CustomRules.Entry) {
        rules.commit(rules.value.map { if (it.id == id) RuleRow(id, entry) else it })
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        if (rules.value.isEmpty()) {
            Text("Nothing here yet. Add your real name, socials, your town or anything else you don't want on stream.", Modifier, theme.textColorSecondary, OneConfigTheme.typography.small)
        }

        for (row in rules.value) {
            key(row.id) {
                RuleCard(
                    entry = row.entry,
                    hiddenText = hiddenText,
                    onChange = { update(row.id, it) },
                    onRemove = { rules.commit(rules.value.filterNot { it.id == row.id }) },
                )
            }
        }

        TextButton("Add a rule", "plus", {
            rules.draft(rules.value + RuleRow(nextRowId++, CustomRules.Entry("")))
        }, style = ControlStyle.Primary)

        RulePreview(encodeRows(rules.value), hiddenText)
    }
}

@Composable
private fun RuleCard(entry: CustomRules.Entry, hiddenText: String, onChange: (CustomRules.Entry) -> Unit, onRemove: () -> Unit) {
    val theme = OneConfigTheme.current
    val spacing = theme.spacing
    val error = entry.error
    Column(
        Modifier.fillMaxWidth().themedSurface(SurfaceKind.Field).padding(horizontal = spacing.l, vertical = spacing.m),
        verticalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
            TextField(
                entry.find,
                { onChange(entry.copy(find = it)) },
                Modifier.weight(1f),
                placeholder = if (entry.regex) "Regex, like \\d{3}-\\d{4}" else "Text to hide",
                invalid = error != null,
            )
            Text("becomes", Modifier, theme.textColorSecondary, OneConfigTheme.typography.small)
            TextField(entry.replacement, { onChange(entry.copy(replacement = it.replace("=>", ""))) }, Modifier.width(140.dp), placeholder = hiddenText)
            Chip("Regex", entry.regex, { onChange(entry.copy(regex = !entry.regex)) }, contentDescription = "Treat this as a regex")
            IconButton("trash", "Remove rule", onRemove, size = ControlSize.Compact, danger = true)
        }
        if (error != null) {
            Text("This regex won't work: $error", Modifier, theme.error, OneConfigTheme.typography.small)
        }
    }
}

@Composable
private fun RulePreview(source: String, hiddenText: String) {
    val theme = OneConfigTheme.current
    var sample by remember { mutableStateOf("") }
    val parsed = remember(source, hiddenText) { CustomRules.parse(source, hiddenText) }
    val ruleSet = remember(parsed) { RuleSet(literals = parsed.literals, patterns = parsed.patterns) }
    LabeledField("Try your rules") {
        TextField(sample, { sample = it }, Modifier.fillMaxWidth(), placeholder = "Type something to see what viewers would see")
        if (sample.isNotEmpty()) {
            Text(LegacyText.redact(sample, ruleSet), Modifier.padding(top = theme.spacing.s), theme.textColor, OneConfigTheme.typography.label)
        }
    }
}
