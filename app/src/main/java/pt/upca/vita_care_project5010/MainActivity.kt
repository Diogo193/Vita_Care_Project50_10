package pt.upca.vita_care_project5010

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import pt.upca.vita_care_project5010.data.repository.SettingsRepository
import pt.upca.vita_care_project5010.data.repository.UserSettings
import pt.upca.vita_care_project5010.notifications.Reminders
import pt.upca.vita_care_project5010.ui.components.MyBottomBar
import pt.upca.vita_care_project5010.ui.components.MyTopBar
import pt.upca.vita_care_project5010.ui.navigation.AppNavHost
import pt.upca.vita_care_project5010.ui.navigation.Screen
import pt.upca.vita_care_project5010.ui.theme.Vita_Care_Project5010Theme
import pt.upca.vita_care_project5010.utils.Speaker
import javax.inject.Inject

const val TAG = "VitaCare"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var speaker: Speaker

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private var pendingRemindMedId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ícones claros na barra de estado, por cima do azul
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        Reminders.createNotificationChannel(this)
        val prefs = getSharedPreferences("vitacare_settings", MODE_PRIVATE)
        val isOnboarded = prefs.getBoolean("isOnboarded", false)
        val startDestination = if (isOnboarded) Screen.Home.route else Screen.Welcome.route
        pendingRemindMedId.value = intent?.getStringExtra("userMedId")?.takeIf { it.isNotBlank() && it != "0" }

        setContent {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val remindMedId by pendingRemindMedId

            var hasAskedNotificationPermission by remember { mutableStateOf(false) }
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { _ -> }

            LaunchedEffect(currentRoute) {
                if (!hasAskedNotificationPermission &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    currentRoute != null &&
                    currentRoute != Screen.Welcome.route
                ) {
                    hasAskedNotificationPermission = true
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            LaunchedEffect(remindMedId) {
                val targetId = remindMedId
                if (!targetId.isNullOrBlank()) {
                    pendingRemindMedId.value = null
                    navController.navigate(Screen.Remind.createRoute(targetId))
                }
            }

            var title by remember { mutableStateOf("Vita Care") }
            val isHome = currentRoute == Screen.Home.route

            title = when (currentRoute) {
                Screen.Welcome.route -> "Bem-vindo"
                Screen.Home.route -> "Vita Care"
                Screen.Identity.route -> "Identificação segura"
                Screen.Questions.route -> "Perguntas para a consulta"
                Screen.Unit.route -> "A minha unidade"
                Screen.Contacts.route -> "Preciso de ajuda"
                Screen.Communication.route -> "Comunicação com Profissionais"
                Screen.Meds.route -> "Os meus remédios"
                Screen.Add.route -> "Adicionar remédio"
                Screen.AddName.route -> "Configurar Dose e Horário"
                Screen.Alert.route -> "Aviso de Princípio Ativo"
                Screen.MedDetail.route -> "Detalhes do Medicamento"
                Screen.Remind.route -> "Lembrete de Medicação"
                Screen.MedErrors.route -> "Erros de Medicação"
                Screen.Settings.route -> "Definições"
                else -> "Vita Care"
            }

            val settings by settingsRepository.settings.collectAsState(initial = UserSettings())
            Vita_Care_Project5010Theme(fontScale = settings.fontScale) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            if (currentRoute != Screen.Welcome.route) {
                                MyTopBar(
                                    title = title,
                                    canNavigateBack = !isHome,
                                    showSettings = isHome,
                                    onBackClick = {
                                        speaker.stop()
                                        navController.popBackStack()
                                    },
                                    onSpeakClick = {
                                        val speechText = getScreenSpeechText(currentRoute, title)
                                        speaker.speak(speechText)
                                    },
                                    onSettingsClick = {
                                        speaker.stop()
                                        navController.navigate(Screen.Settings.route)
                                    }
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
                            modifier = Modifier.padding(innerPadding),
                            startDestination = startDestination
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingRemindMedId.value = intent.getStringExtra("userMedId")?.takeIf { it.isNotBlank() && it != "0" }
    }

    override fun onPause() {
        super.onPause()
        if (::speaker.isInitialized) {
            speaker.stop()
        }
    }

    private fun getScreenSpeechText(route: String?, currentTitle: String): String {
        return when (route) {
            Screen.Home.route ->
                "Ecrã inicial do Vita Care. Acompanhe a sua próxima toma de medicação e aceda rapidamente às suas perguntas, contactos de emergência e unidade de saúde."

            Screen.Identity.route ->
                "Identificação inequívoca do utente. Apresenta o seu nome completo, data de nascimento, pulseira de identificação e número de registo de saúde. Confirme sempre a sua identidade com a equipa de saúde."

            Screen.Questions.route ->
                "Perguntas para o profissional de saúde. Guarde e selecione as perguntas mais importantes para colocar na sua próxima consulta médica."

            Screen.Unit.route ->
                "A minha unidade de saúde. ULSBE - Unidade Local de Saúde de Barcelos e Esposende. Apresenta a morada, telefone de contacto, horário e serviços disponíveis."

            Screen.Contacts.route ->
                "Contactos importantes e ajuda. Acesso rápido e direto ao 112 de emergência nacional, SNS 24 e Gabinete do Cidadão."

            Screen.Communication.route ->
                "Comunicação com profissionais de saúde. Orientações sobre como fazer perguntas, indicar que não compreendeu uma explicação e comunicar alergias."

            Screen.MedErrors.route ->
                "Erros de medicação. Informação educativa sobre prevenção de doses duplicadas, troca de embalagens e dúvidas na toma."

            Screen.Meds.route ->
                "A minha medicação. Apresenta a lista dos seus medicamentos programados."

            Screen.Settings.route ->
                "Definições da aplicação Vita Care."

            else -> currentTitle
        }
    }
}