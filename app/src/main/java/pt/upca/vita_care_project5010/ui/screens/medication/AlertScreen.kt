package pt.upca.vita_care_project5010.ui.screens.medication

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalStore
import pt.upca.vita_care_project5010.data.Reminders

@Composable
fun TimeDialog(h0: Int, m0: Int, onDismiss: () -> Unit, onOk: (Int, Int) -> Unit) {
    var h by remember { mutableIntStateOf(h0) }
    var m by remember { mutableIntStateOf(m0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hora da toma", fontSize = 24.sp) },
        text = { TimeStepper(h, m, { h = it }) { m = it } },
        confirmButton = { TextButton(onClick = { onOk(h, m) }) { Text("Guardar", fontSize = 22.sp) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", fontSize = 22.sp) } }
    )
}

@Composable
fun TimeStepper(h: Int, m: Int, onH: (Int) -> Unit, onM: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = { onH((h + 1) % 24) }) { Text("+", fontSize = 26.sp) }
            Text("%02d".format(h), fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { onH((h + 23) % 24) }) { Text("−", fontSize = 26.sp) }
        }
        Text(":", fontSize = 36.sp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = { onM((m + 5) % 60) }) { Text("+", fontSize = 26.sp) }
            Text("%02d".format(m), fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { onM((m + 55) % 60) }) { Text("−", fontSize = 26.sp) }
        }
    }
}

@Composable
fun AlertScreen(nav: NavHostController, a: String, b: String) {
    val store = LocalStore.current
    val ctx = LocalContext.current
    val ma = store.med(a)
    val mb = store.med(b)
    val txt = "Estes dois podem ser parecidos. Podem ter a mesma substância. Mostre ao médico ou ao farmacêutico."
    AppScaffold(nav, "Atenção", txt, back = false) {
        Text("Estes dois podem ser parecidos", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(ma, mb).forEach {
                Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))) {
                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        MedPhoto(it?.photo, 80.dp)
                        Text(it?.name ?: "", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        Text("Podem ter a mesma substância.", fontSize = 22.sp)
        Text("Mostre ao médico ou ao farmacêutico.", fontSize = 22.sp)
        BigButton("Mostrar ao médico") {
            val t = "Atenção: ${ma?.name} e ${mb?.name} podem ter a mesma substância ativa."
            ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, t), "Mostrar"))
        }
        BigButton("Percebi", filled = false) { nav.navigate("meds") { popUpTo("meds") { inclusive = true } } }
    }
}

@Composable
fun RemindScreen(nav: NavHostController, id: String) {
    val store = LocalStore.current
    val ctx = LocalContext.current
    val med = store.med(id)
    if (med == null) { LaunchedEffect(Unit) { nav.navigate("home") }; return }
    AppScaffold(nav, "É hora de tomar", "É hora de tomar ${med.name}.", bottom = false) {
        Text("${med.timeText} · ${med.label}", fontSize = 24.sp)
        MedPhoto(med.photo, 180.dp)
        Text(med.name, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        BigButton("Já tomei", color = MaterialTheme.colorScheme.secondary) {
            store.markTaken(med.id); nav.navigate("home") { popUpTo("home") { inclusive = true } }
        }
        BigButton("Mais tarde", filled = false) {
            Reminders.snooze(ctx, med); nav.navigate("home") { popUpTo("home") { inclusive = true } }
        }
    }
}
