package org.fieldontrack.text.suggest.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PlainFieldsScreen(
    values: List<String>,
    onFieldClick: (index: Int) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Form", style = MaterialTheme.typography.titleLarge)
        values.forEachIndexed { i, v ->
            ListItem(
                headlineContent = { Text("Field ${i + 1}") },
                supportingContent = { Text(if (v.isBlank()) "Tap to edit" else v) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFieldClick(i) }
            )
            if (i < values.lastIndex) HorizontalDivider()
        }
    }
}
