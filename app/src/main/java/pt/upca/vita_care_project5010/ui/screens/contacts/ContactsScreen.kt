package pt.upca.vita_care_project5010.ui.screens.contacts

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavHostController

@Composable
fun ContactsScreen(nav: NavHostController) {
    val ctx = LocalContext.current
    fun dial(n: String) = ctx.startActivity(Intent(Intent.ACTION_DIAL, "tel:$n".toUri()))
    AppScaffold(nav, "Contactos", "Contactos. Emergência 112. SNS 24, 808 24 24 24. Toque num cartão para ligar.") {
        @Composable
        fun C(t: String, n: String, d: String, color: Color, call: String?) {
            Card(
                onClick = { call?.let { dial(it) } },
                colors = CardDefaults.cardColors(containerColor = color), shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(18.dp).fillMaxWidth()) {
                    Text(t, fontSize = 20.sp)
                    Text(n, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text(d, fontSize = 18.sp)
                }
            }
        }
        C("Emergência", "112", "Perigo de vida. Toque para ligar.", Color(0xFFFFE0E0), "112")
        C("SNS 24", "808 24 24 24", "Saúde 24 horas por dia.", Color(0xFFE0EEFF), "808242424")
        C("Gabinete do Cidadão", "[n.º a confirmar]", "Dúvidas ou queixas.", Color(0xFFEDEDED), null)
        Text("Toque num cartão para ligar.", fontSize = 18.sp)
    }
}
