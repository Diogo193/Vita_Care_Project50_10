package pt.upca.vita_care_project5010.ui.screens.medication

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import pt.upca.vita_care_project5010.LocalStore
import java.io.File

@Composable
fun AddScreen(nav: NavHostController) {
    val store = LocalStore.current
    val ctx = LocalContext.current
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            val f = File(ctx.filesDir, "p_${System.currentTimeMillis()}.jpg")
            f.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, it) }
            store.pendingPhoto = f.absolutePath
            nav.navigate("addname")
        }
    }
    AppScaffold(nav, "Adicionar medicamento", "Como quer adicionar? Tirar foto à caixa, ler o código de barras, ou escrever o nome.", back = true) {
        Text("Como quer adicionar?", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        LaunchedEffect(Unit) { store.pendingPhoto = null; store.pendingCode = null }
        BigButton("📷 Tirar foto\nÀ caixa do medicamento") { camera.launch(null) }
        BigButton("▮▯▮ Ler o código\nO código de barras ou QR") {
            GmsBarcodeScanning.getClient(ctx).startScan()
                .addOnSuccessListener { store.pendingCode = it.rawValue; nav.navigate("addname") }
        }
        BigButton("⌨ Escrever o nome\nSó se não conseguir as outras", filled = false) { nav.navigate("addname") }
    }
}