package pt.upca.vita_care_project5010.ui.screens.surgery

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalStore

@Composable
fun SurgeryScreen(nav: NavHostController) {
    val store = LocalStore.current
    var showAdd by remember { mutableStateOf(value = false) }
    var text by remember { mutableStateOf("") }
    AppScaffold(nav, "Vou ser operado", "Preparação geral para a cirurgia. Confirme sempre com a equipa.", back = true) {
        Text("Preparação geral. Confirme sempre as indicações com a equipa.", fontSize = 20.sp)
        store.steps.forEachIndexed { i, s ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(s.done, { store.toggleStep(i) }, Modifier.size(56.dp))
                    Text(s.text, fontSize = 20.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { store.removeStep(i) }) { Text("✕", fontSize = 22.sp) }
                }
            }
        }
        BigButton("Acrescentar passo") { text = ""; showAdd = true }
    }
    if (showAdd) AlertDialog(
        onDismissRequest = { showAdd = false },
        title = { Text("Novo passo", fontSize = 24.sp) },
        text = {
            OutlinedTextField(text, { text = it }, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 22.sp), modifier = Modifier.fillMaxWidth())
        },
        confirmButton = { TextButton(onClick = { if (text.isNotBlank()) store.addStep(text.trim()); showAdd = false }) { Text("Guardar", fontSize = 22.sp) } },
        dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar", fontSize = 22.sp) } }
    )
}
