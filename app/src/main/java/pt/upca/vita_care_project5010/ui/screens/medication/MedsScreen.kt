package pt.upca.vita_care_project5010.ui.screens.medication

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalStore

@Composable
fun MedsScreen(nav: NavHostController) {
    val store = LocalStore.current
    val sorted = store.meds.sortedWith(compareBy({ it.hour }, { it.minute }))
    val ctx = LocalContext.current
    AppScaffold(
        nav, "Os meus medicamentos",
        if (sorted.isEmpty()) "A lista está vazia. Toque em adicionar medicamento."
        else "Tem ${sorted.size} medicamentos. " + sorted.joinToString(". ") { "${it.name} às ${it.timeText}" }
    ) {
        if (sorted.isEmpty()) Text("A lista está vazia.", fontSize = 20.sp)
        sorted.forEach { m ->
            Card(
                onClick = { nav.navigate("med/${m.id}") },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    MedPhoto(m.photo, 72.dp)
                    Column(Modifier.weight(1f)) {
                        Text(m.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("${m.timeText} · ${m.label}", fontSize = 18.sp)
                    }
                    Text(
                        if (m.takenToday()) "Tomado" else "Por tomar", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = if (m.takenToday()) Color(0xFF2E7D32) else Color(0xFFB26A00)
                    )
                }
            }
        }
        BigButton("Adicionar medicamento") { nav.navigate("add") }
        if (sorted.isNotEmpty()) {
            BigButton("Mostrar ao médico", filled = false) {
                val txt = "Os meus medicamentos:\n" + sorted.joinToString("\n") { "- ${it.name} (${it.timeText})" }
                ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, txt), "Mostrar"))
            }
        }
    }
}