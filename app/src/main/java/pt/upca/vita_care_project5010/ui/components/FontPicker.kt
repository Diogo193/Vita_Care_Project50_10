package pt.upca.vita_care_project5010.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FontPicker(store: Store) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(1f to "A", 1.25f to "A+", 1.5f to "A++").forEach { (v, l) ->
            BigButton(l, Modifier.weight(1f), filled = store.fontScale == v) { store.fontScale = v; store.saveSettings() }
        }
    }
}