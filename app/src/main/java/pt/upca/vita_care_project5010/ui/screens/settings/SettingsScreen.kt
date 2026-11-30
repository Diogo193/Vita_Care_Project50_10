package pt.upca.vita_care_project5010.ui.screens.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalStore
import pt.upca.vita_care_project5010.data.Reminders

@Composable
fun SettingsScreen(nav: NavHostController) {
    val store = LocalStore.current
    val ctx = LocalContext.current
    AppScaffold(nav, "Definições", "Definições. Tamanho da letra, voz e lembretes.") {
        Text("Tamanho da letra", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        FontPicker(store)
        Text("Ler os ecrãs em voz alta", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        YesNo(store.voice) { store.voice = it; store.saveSettings() }
        Text("Lembretes com som e luz", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        YesNo(store.reminders) {
            store.reminders = it; store.saveSettings()
            Reminders.rescheduleAll(ctx, store.meds, it)
        }
        Text("Os seus medicamentos ficam só neste telemóvel.", fontSize = 18.sp)
    }
}