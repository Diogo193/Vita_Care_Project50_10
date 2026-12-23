package pt.upca.vita_care_project5010

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import pt.upca.vita_care_project5010.ui.components.MyBottomBar
import pt.upca.vita_care_project5010.ui.components.MyTopBar
import pt.upca.vita_care_project5010.ui.navigation.AppNavHost
import pt.upca.vita_care_project5010.ui.navigation.Screen
import pt.upca.vita_care_project5010.ui.theme.Vita_Care_Project5010Theme

const val TAG = "VitaCare"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            var title by remember { mutableStateOf("Vita Care") }
            val isBaseScreen = when (currentRoute) {
                Screen.Home.route, Screen.Meds.route, Screen.Questions.route,
                Screen.Unit.route, Screen.Contacts.route -> true
                else -> false
            }

            title = when (currentRoute) {
                Screen.Welcome.route -> "Bem-vindo"
                Screen.Home.route -> "Vita Care - Início"
                Screen.Identity.route -> "Identificação do Utente"
                Screen.Questions.route -> "Perguntas para o Profissional"
                Screen.Unit.route -> "A Minha Unidade"
                Screen.Contacts.route -> "Contactos e Ajuda"
                Screen.Communication.route -> "Comunicação com Profissionais"
                Screen.Meds.route -> "A Minha Medicação"
                Screen.Add.route -> "Adicionar Medicamento"
                Screen.AddName.route -> "Configurar Dose e Horário"
                Screen.Alert.route -> "Aviso de Princípio Ativo"
                Screen.MedDetail.route -> "Detalhes do Medicamento"
                Screen.Remind.route -> "Lembrete de Medicação"
                Screen.MedErrors.route -> "Erros de Medicação"
                Screen.Settings.route -> "Definições"
                else -> "Vita Care"
            }

            Vita_Care_Project5010Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            if (currentRoute != Screen.Welcome.route) {
                                MyTopBar(
                                    title = title,
                                    canNavigateBack = !isBaseScreen,
                                    onBackClick = { navController.popBackStack() },
                                    onSpeakClick = { /* Leitura em voz alta via Speaker */ },
                                    onSettingsClick = { navController.navigate(Screen.Settings.route) }
                                )
                            }
                        },
                        bottomBar = {
                            if (currentRoute != Screen.Welcome.route) {
                                MyBottomBar(navController = navController)
                            }
                        }
                    ) { innerPadding ->
                        AppNavHost(
                            navController = navController,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
