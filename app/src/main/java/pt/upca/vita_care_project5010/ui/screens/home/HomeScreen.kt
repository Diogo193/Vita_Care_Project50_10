package pt.upca.vita_care_project5010.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.not
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalStore
import java.util.Calendar

@Composable
fun HomeScreen(nav: NavHostController) {
    val store = LocalStore.current
    val hour = Calendar.getInstance()[Calendar.HOUR_OF_DAY]
    val greet = when { hour < 12 -> "Bom dia!"; hour < 20 -> "Boa tarde!"; else -> "Boa noite!" }
    val nextMed = store.meds.asSequence().filter { !it.takenToday() }.minWithOrNull(compareBy({ it.hour }, { it.minute }))
    AppScaffold(nav, "Vita Care", "$greet " + (nextMed?.let { "Próxima toma às ${it.timeText}: ${it.name}." } ?: "Não tem tomas por fazer.")) {
        Text(greet, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        if (nextMed != null) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F1FB)), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Próxima toma · ${nextMed.timeText}", fontSize = 18.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MedPhoto(nextMed.photo, 64.dp)
                        Text(nextMed.name, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                    BigButton("Já tomei", color = MaterialTheme.colorScheme.secondary) {
                        store.markTaken(nextMed.id)
                    }
                }
            }
        } else if (store.meds.isNotEmpty()) {
            Text("Já tomou tudo o que estava previsto para hoje. ✔", fontSize = 20.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tile("Medicamentos", "A minha lista", "💊", Modifier.weight(1f)) { nav.navigate("meds") }
            Tile("Quem sou eu", "Identificação", "🪪", Modifier.weight(1f)) { nav.navigate("identity") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tile("A minha unidade", "Serviços", "🏥", Modifier.weight(1f)) { nav.navigate("unit") }
            Tile("Contactos", "112 e SNS 24", "📞", Modifier.weight(1f)) { nav.navigate("contacts") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tile("Vou ser operado", "Preparação", "📋", Modifier.weight(1f)) { nav.navigate("surgery") }
            Tile("Ajuda", "Perguntas", "❓", Modifier.weight(1f)) { nav.navigate("contacts") }
        }
    }
}