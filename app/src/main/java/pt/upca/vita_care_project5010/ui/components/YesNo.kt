package pt.upca.vita_care_project5010.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun YesNo(value: Boolean, onChange: (Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BigButton("Sim", Modifier.weight(1f), filled = value) { onChange(true) }
        BigButton("Não", Modifier.weight(1f), filled = !value) { onChange(false) }
    }
}