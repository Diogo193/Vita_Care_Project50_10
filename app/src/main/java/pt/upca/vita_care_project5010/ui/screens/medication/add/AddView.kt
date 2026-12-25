package pt.upca.vita_care_project5010.ui.screens.medication.add

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview as CameraPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import pt.upca.vita_care_project5010.R
import pt.upca.vita_care_project5010.ui.components.AppCard
import pt.upca.vita_care_project5010.ui.components.StepHeader
import pt.upca.vita_care_project5010.ui.navigation.Screen
import pt.upca.vita_care_project5010.ui.theme.Vita_Care_Project5010Theme

@Composable
fun AddView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    viewModel: AddViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var cameraPermissionDenied by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPermissionDenied = false
            viewModel.toggleScanner(true)
        } else {
            cameraPermissionDenied = true
            viewModel.toggleScanner(false)
        }
    }

    LaunchedEffect(uiState.foundMedicationId) {
        val medId = uiState.foundMedicationId
        if (!medId.isNullOrBlank()) {
            viewModel.clearNavigation()
            navController.navigate(Screen.AddName.createRoute(medId))
        }
    }

    AddViewContent(
        modifier = modifier,
        uiState = uiState,
        navController = navController,
        cameraPermissionDenied = cameraPermissionDenied,
        onQueryChange = { viewModel.updateSearchQuery(it) },
        onSearch = { viewModel.searchMedications() },
        onToggleScanner = { active ->
            if (active) {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    cameraPermissionDenied = false
                    viewModel.toggleScanner(true)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            } else {
                viewModel.toggleScanner(false)
            }
        },
        onBarcodeDetected = { barcode -> viewModel.onBarcodeScanned(barcode) }
    )
}

@Composable
fun AddViewContent(
    modifier: Modifier = Modifier,
    uiState: AddViewState = AddViewState(),
    navController: NavController = rememberNavController(),
    cameraPermissionDenied: Boolean = false,
    onQueryChange: (String) -> Unit = {},
    onSearch: () -> Unit = {},
    onToggleScanner: (Boolean) -> Unit = {},
    onBarcodeDetected: (String) -> Unit = {}
) {
    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { StepHeader(step = 1, question = "Qual é o remédio?") }
        item {
            AppCard(color = colors.secondaryContainer) {
                Text("Como encontrar o nome", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Olhe para a caixa: o nome está escrito em letras grandes. " +
                        "Escreva as primeiras letras, carregue em Pesquisar e toque no remédio certo."
                )
            }
        }
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                label = { Text("Nome do remédio") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Button(onClick = onSearch, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text("Pesquisar", style = MaterialTheme.typography.titleMedium)
            }
        }
        uiState.errorMessage?.let { message ->
            item { Text(message, color = colors.error) }
        }
        itemsIndexed(uiState.searchResults) { _, result ->
            AppCard(
                color = colors.primaryContainer,
                onClick = { navController.navigate(Screen.AddName.createRoute(result.id)) }
            ) {
                Text(result.name, style = MaterialTheme.typography.titleMedium)
                Text(result.ingredients.joinToString(", "))
                Text(result.purpose)
            }
        }
        item {
            if (uiState.isScannerActive) {
                AppCard(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Aponte a câmara para o código da caixa",
                        style = MaterialTheme.typography.titleMedium
                    )
                    BarcodeScannerPreview(
                        modifier = Modifier.fillMaxWidth().height(220.dp).padding(vertical = 8.dp),
                        onBarcodeDetected = onBarcodeDetected
                    )
                    OutlinedButton(
                        onClick = { onToggleScanner(false) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancelar leitura")
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { onToggleScanner(true) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_camera),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ler o código da caixa", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        if (cameraPermissionDenied) {
            item {
                Text(
                    "Sem permissão para usar a câmara. Pode pesquisar o remédio pelo nome.",
                    color = colors.error
                )
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
fun BarcodeScannerPreview(
    modifier: Modifier = Modifier,
    onBarcodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember { BarcodeScanning.getClient() }
    var hasDetected by remember { mutableStateOf(false) }

    val previewView = remember(context) { PreviewView(context) }

    DisposableEffect(lifecycleOwner, previewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var boundProvider: ProcessCameraProvider? = null

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            boundProvider = cameraProvider

            val preview = CameraPreview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                val mediaImage = imageProxy.image
                if (mediaImage != null && !hasDetected) {
                    val inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )
                    scanner.process(inputImage)
                        .addOnSuccessListener { barcodes ->
                            val rawValue = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                            if (!rawValue.isNullOrBlank() && !hasDetected) {
                                hasDetected = true
                                onBarcodeDetected(rawValue)
                            }
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                } else {
                    imageProxy.close()
                }
            }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, mainExecutor)

        onDispose {
            boundProvider?.unbindAll()
            scanner.close()
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun AddViewPreview() {
    Vita_Care_Project5010Theme {
        AddViewContent()
    }
}
