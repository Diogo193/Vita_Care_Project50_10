package pt.upca.vita_care_project5010.ui.screens.contacts

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

@Composable
fun ContactsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    viewModel: ContactsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    ContactsViewContent(modifier = modifier, uiState = uiState)
}

@Composable
fun ContactsViewContent(
    modifier: Modifier = Modifier,
    uiState: ContactsViewState = ContactsViewState()
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Contactos Importantes e Ajuda",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        // Emergência 112
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "🚨 Emergência (112)",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )
                Text(
                    text = "Ligue imediatamente em caso de emergência médica grave.",
                    fontSize = 16.sp
                )
                Button(
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, "tel:${uiState.emergency112}".toUri())) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Text("Ligar 112", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // SNS 24
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "👩‍⚕️ SNS 24 (808 24 24 24)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Triagem, aconselhamento e encaminhamento na saúde.",
                    fontSize = 16.sp
                )
                Button(
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, "tel:${uiState.sns24}".toUri())) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text("Ligar SNS 24", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Gabinete do Cidadão
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "🏢 Gabinete do Cidadão",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Informações, apoio e atendimento ao utente da unidade.",
                    fontSize = 16.sp
                )
                Button(
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, "tel:${uiState.gabineteCidadao}".toUri())) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text("Ligar Gabinete do Cidadão", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ContactsViewPreview() {
    ContactsViewContent()
}
