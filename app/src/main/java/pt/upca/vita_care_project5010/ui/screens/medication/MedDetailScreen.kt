package pt.upca.vita_care_project5010.ui.screens.medication

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalStore
import pt.upca.vita_care_project5010.data.Reminders

@Composable
fun MedDetailScreen(nav: NavHostController, id: String) {
    val store = LocalStore.current
    val ctx = LocalContext.current
    val med = store.med(id)
    if (med == null) { LaunchedEffect(Unit) { nav.popBackStack() }; return }
    var showTime by remember { mutableStateOf(value = false) }
    var showRemove by remember { mutableStateOf(value = false) }
    AppScaffold(nav, med.name, "${med.name}. Para que serve: ${med.purpose} Como tomar: ${med.how} Hora da toma: ${med.timeText}.", back = true) {
        MedPhoto(med.photo, 160.dp)
        Text("Para que serve", fontSize = 18.sp, color = Color.DarkGray)
        Text(med.purpose, fontSize = 24.sp)
        Text("Como tomar", fontSize = 18.sp, color = Color.DarkGray)
        Text(med.how, fontSize = 24.sp)
        Text("Hora da toma", fontSize = 18.sp, color = Color.DarkGray)
        Text("${med.timeText} · ${med.label}", fontSize = 24.sp)
        BigButton("Mudar hora") { showTime = true }
        BigButton("Tirar da lista", color = Color(0xFFC62828)) { showRemove = true }
    }
    if (showTime) TimeDialog(med.hour, med.minute, { showTime = false }) { h, m ->
        Reminders.cancel(ctx, med)
        val n = med.copy(hour = h, minute = m)
        store.update(n)
        if (store.reminders) Reminders.schedule(ctx, n)
        showTime = false
    }
    if (showRemove) AlertDialog(
        onDismissRequest = { showRemove = false },
        title = { Text("Tirar ${med.name} da lista?", fontSize = 24.sp) },
        text = { Text("Os lembretes deste medicamento também acabam.", fontSize = 20.sp) },
        confirmButton = {
            TextButton(
                onClick = {
                    Reminders.cancel(ctx, med); store.remove(med.id); showRemove = false; nav.popBackStack()
                }
            ) { Text("Sim, tirar", fontSize = 22.sp, color = Color(0xFFC62828)) }
        },
        dismissButton = { TextButton(onClick = { showRemove = false }) { Text("Não, manter", fontSize = 22.sp) } }
    )
}