package pt.upca.vita_care_project5010.ui.screens.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.upca.vita_care_project5010.R
import pt.upca.vita_care_project5010.ui.navigation.Screen

@Composable
fun WelcomeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    viewModel: WelcomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    WelcomeViewContent(
        modifier = modifier,
        uiState = uiState,
        onFontScaleSelected = { viewModel.updateFontScale(it) },
        onAudioToggled = { viewModel.toggleAudio(it) },
        onContinueClick = {
            viewModel.completeWelcome()
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Welcome.route) { inclusive = true }
            }
        }
    )
}

@Composable
fun WelcomeViewContent(
    modifier: Modifier = Modifier,
    uiState: WelcomeViewState = WelcomeViewState(),
    onFontScaleSelected: (Float) -> Unit = {},
    onAudioToggled: (Boolean) -> Unit = {},
    onContinueClick: () -> Unit = {}
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Bem-vindo ao Vita Care",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
                )
                Text(
                    text = "A sua aplicação para gerir a medicação com simplicidade e segurança.",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                Text(
                    text = "Tamanho da Letra:",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = { onFontScaleSelected(1.0f) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Normal (A)", fontSize = 16.sp) }
                    OutlinedButton(
                        onClick = { onFontScaleSelected(1.3f) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Grande (A+)", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Leitura em Voz Alta (Áudio):",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = { onAudioToggled(true) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_volume),
                            contentDescription = "Ativar áudio",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sim", fontSize = 16.sp)
                    }
                    OutlinedButton(
                        onClick = { onAudioToggled(false) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_volume_off),
                            contentDescription = "Desativar áudio",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Não", fontSize = 16.sp)
                    }
                }
            }

            Button(
                onClick = onContinueClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(bottom = 16.dp)
            ) {
                Text("Iniciar Aplicação", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeViewPreview() {
    WelcomeViewContent()
}
