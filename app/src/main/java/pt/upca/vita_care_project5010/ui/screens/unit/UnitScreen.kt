package pt.upca.vita_care_project5010.ui.screens.unit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

@Composable
fun UnitScreen(nav: NavHostController) {
    AppScaffold(nav, "A minha unidade", "A minha unidade. Serviços e a quem se dirigir para marcar ou desmarcar consultas.", back = true) {
        // Conteúdo provisório: a ULSBE fornece e valida os serviços e contactos.
        listOf(
            "Consultas" to "Para marcar ou desmarcar, dirija-se ao balcão da unidade. [a confirmar com a ULSBE]",
            "Cirurgias" to "Para marcar ou desmarcar, contacte o serviço cirúrgico. [a confirmar com a ULSBE]",
            "Urgência" to "Em perigo de vida ligue 112. [a confirmar com a ULSBE]"
        ).forEach { (t, d) ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(t, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(d, fontSize = 20.sp)
                }
            }
        }
        Text("Esta app não faz marcações.", fontSize = 18.sp)
    }
}