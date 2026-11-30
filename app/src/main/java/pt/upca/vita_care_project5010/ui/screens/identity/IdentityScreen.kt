package pt.upca.vita_care_project5010.ui.screens.identity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalSpeaker

@Composable
fun IdentityScreen(nav: NavHostController) {
    val speaker = LocalSpeaker.current
    val steps = listOf(
        "Diga sempre o seu nome completo e a sua data de nascimento." to "Assim os profissionais sabem que é a pessoa certa.",
        "Vão perguntar-lhe isto várias vezes." to "É normal. É para a sua segurança, antes de cada cuidado.",
        "Se tiver pulseira no hospital, veja se o nome está certo." to "Se estiver errado, avise logo um profissional.",
        "Se algo não lhe parece bem, diga." to "Pode sempre pedir que repitam ou expliquem de outra maneira."
    )
    var i by remember { mutableIntStateOf(0) }
    val (t, s) = steps[i]
    AppScaffold(nav, "Quem sou eu", "Passo ${i + 1} de ${steps.size}. $t $s", back = true) {
        Text("Passo ${i + 1} de ${steps.size}", fontSize = 18.sp, color = Color.DarkGray)
        Text(t, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(s, fontSize = 22.sp)
        BigButton("🐢 Devagar", filled = false) { speaker.speak("$t $s", slow = true) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (i > 0) BigButton("Anterior", Modifier.weight(1f), filled = false) { i-- }
            if (i < (steps.size - 1)) BigButton("Seguinte", Modifier.weight(1f)) { i++ }
            else BigButton("Concluir", Modifier.weight(1f)) { nav.popBackStack() }
        }
    }
}
