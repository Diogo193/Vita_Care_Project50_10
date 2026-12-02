package upca.example.vitacare.ui.contacts

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.vitacare.R
import upca.example.vitacare.models.Contacto
import upca.example.vitacare.ui.components.SpeakButton
import upca.example.vitacare.ui.components.bounceClick
import upca.example.vitacare.ui.components.staggeredEntrance
import upca.example.vitacare.ui.theme.VitaCareTheme

@Composable
fun EmergencyContactsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val viewModel: EmergencyContactsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.fetchContactos() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "intro") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Números importantes", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Toque num cartão para abrir a chamada. Só liga quando carregar no botão verde do telefone. Em Portugal, bombeiros, polícia, GNR e ambulância chamam-se todos pelo 112.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SpeakButton(
                    text = "Contactos de ajuda. " + uiState.contactos.joinToString(". ") { "${it.titulo}: ${it.numero}" },
                    label = "Ouvir os contactos"
                )
            }
        }
        val urgentes = uiState.contactos.filter { it.emergencia }
        val outros = uiState.contactos.filter { !it.emergencia }

        item(key = "h-urgente") {
            Text(
                "🚨 Perigo de vida",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
        itemsIndexed(urgentes, key = { _, c -> "u-" + (c.id ?: c.titulo.orEmpty()) }) { index, c ->
            ContactCard(contacto = c, onClick = { dial(context, c) }, modifier = Modifier.staggeredEntrance(index))
        }

        item(key = "h-outros") {
            Text(
                "☎️ Saúde, apoio e informação",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        itemsIndexed(outros, key = { _, c -> "o-" + (c.id ?: c.titulo.orEmpty()) }) { index, c ->
            ContactCard(contacto = c, onClick = { dial(context, c) }, modifier = Modifier.staggeredEntrance(index))
        }

        item(key = "nota") {
            Text(
                "Estes números são nacionais. Os dos serviços locais podem mudar: confirme com a sua unidade de saúde.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun dial(context: android.content.Context, c: Contacto) {
    val digits = c.numero.orEmpty().filter { it.isDigit() || it == '+' }
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")))
}

@Composable
private fun ContactCard(contacto: Contacto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val urgent = contacto.emergencia
    val container = if (urgent) colors.errorContainer else colors.surface
    val onContainer = if (urgent) colors.onErrorContainer else colors.onSurface
    val accent = if (urgent) colors.error else colors.primary

    Card(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClickLabel = "Ligar para ${contacto.titulo}", onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = if (urgent) 6.dp else 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_phone_24),
                    contentDescription = null,
                    tint = if (urgent) colors.onError else colors.onPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(contacto.titulo.orEmpty(), style = MaterialTheme.typography.titleLarge, color = onContainer)
                Text(
                    contacto.numero.orEmpty(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
                Text(contacto.descricao.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = onContainer)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmergencyContactsViewPreview() {
    VitaCareTheme { EmergencyContactsView() }
}
