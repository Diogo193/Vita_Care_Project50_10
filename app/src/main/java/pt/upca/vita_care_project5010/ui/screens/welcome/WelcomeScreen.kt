package pt.upca.vita_care_project5010.ui.screens.welcome

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalStore
import pt.upca.vita_care_project5010.ui.components.AppScaffold
import pt.upca.vita_care_project5010.ui.components.BigButton
import pt.upca.vita_care_project5010.ui.components.FontPicker
import pt.upca.vita_care_project5010.ui.components.YesNo

@Composable
fun WelcomeScreen(nav: NavHostController) {
    val store = LocalStore.current
    AppScaffold(nav, "Bem-vindo", "Bem-vindo ao Vita Care. Escolha o tamanho da letra e se quer ouvir os ecrãs em voz alta.", bottom = false) {
        Text("Tamanho da letra", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        FontPicker(store)
        Text("Quer ouvir os ecrãs em voz alta?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        YesNo(store.voice) { store.voice = it; store.saveSettings() }
        Text("Não pedimos nome nem dados. Pode mudar isto depois, nas Definições.", fontSize = 18.sp)
        BigButton("Começar") {
            store.onboarded = true
            store.saveSettings()
            nav.navigate("home") { popUpTo("welcome") { inclusive = true } }
        }
    }
}
