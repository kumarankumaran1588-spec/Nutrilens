package com.kumaran.nutrilens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.collectAsState
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kumaran.nutrilens.data.Analytics
import com.kumaran.nutrilens.data.NutritionResult
import com.kumaran.nutrilens.ui.AnalyticsScreen
import com.kumaran.nutrilens.ui.AnalyzingScreen
import com.kumaran.nutrilens.ui.Brand
import com.kumaran.nutrilens.ui.EntryScreen
import com.kumaran.nutrilens.ui.FoodSearchScreen
import com.kumaran.nutrilens.ui.GlassCard
import com.kumaran.nutrilens.ui.HomeScreen
import com.kumaran.nutrilens.ui.NutriViewModel
import com.kumaran.nutrilens.ui.NutriLensTheme
import com.kumaran.nutrilens.ui.ResultScreen
import com.kumaran.nutrilens.ui.Screen
import com.kumaran.nutrilens.ui.ScreenBackground
import com.kumaran.nutrilens.util.PdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriLensTheme {
                ScreenBackground {
                    NutriLensApp()
                }
            }
        }
    }
}

@Composable
private fun NutriLensApp() {
    val context = LocalContext.current
    val vm: NutriViewModel = viewModel()
    val scope = rememberCoroutineScope()

    val screen by vm.screen.collectAsState()
    val history by vm.history.collectAsState()
    val activity by vm.activity.collectAsState()
    val foods by vm.foods.collectAsState()

    val pendingCameraUri = remember { mutableStateOf<Uri?>(null) }

    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { vm.analyze(it) } }

    val pickHealth = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { vm.importHealth(it) } }

    fun onImportHealth() {
        pickHealth.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) pendingCameraUri.value?.let { vm.analyze(it) }
    }

    fun launchCamera() {
        val uri = createImageUri(context)
        pendingCameraUri.value = uri
        takePicture.launch(uri)
    }

    val requestCamera = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) launchCamera() }

    fun onCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) launchCamera() else requestCamera.launch(Manifest.permission.CAMERA)
    }

    fun onGallery() {
        pickMedia.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun exportPdf(result: NutritionResult) {
        scope.launch {
            val uri = withContext(Dispatchers.IO) { PdfExporter.export(context, result) }
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(share, "Share NutriLens report"))
        }
    }

    fun exportAnalyticsPdf(periodLabel: String, days: List<Analytics.DayTotal>) {
        scope.launch {
            val uri = withContext(Dispatchers.IO) { PdfExporter.exportAnalytics(context, periodLabel, days) }
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(share, "Share analytics report"))
        }
    }

    // Hardware back returns to Home from any sub-screen.
    BackHandler(enabled = screen !is Screen.Home) { vm.goHome() }

    when (val s = screen) {
        is Screen.Home -> HomeScreen(
            history = history,
            activity = activity,
            apiKeyMissing = BuildConfig.ANTHROPIC_API_KEY.isBlank(),
            onCamera = ::onCamera,
            onGallery = ::onGallery,
            onDescribe = { vm.goEntry() },
            onAnalytics = { vm.goAnalytics() },
            onImportHealth = ::onImportHealth,
            onSearchFood = { vm.goFoodSearch() },
            onOpen = { vm.openResult(it) }
        )
        is Screen.Entry -> EntryScreen(
            onBack = { vm.goHome() },
            onAnalyze = { vm.analyzeText(it) }
        )
        is Screen.FoodSearch -> FoodSearchScreen(
            foods = foods,
            onBack = { vm.goHome() },
            onLog = { vm.logResult(it) }
        )
        is Screen.Analytics -> AnalyticsScreen(
            history = history,
            onBack = { vm.goHome() },
            onExportPdf = { label, days -> exportAnalyticsPdf(label, days) }
        )
        is Screen.Analyzing -> AnalyzingScreen(imageUri = s.imageUri, label = s.label)
        is Screen.Result -> ResultScreen(
            result = s.result,
            onBack = { vm.goHome() },
            onExportPdf = { exportPdf(s.result) }
        )
        is Screen.Error -> ErrorScreen(message = s.message, onBack = { vm.goHome() })
    }
}

@Composable
private fun ErrorScreen(message: String, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.ErrorOutline, null, tint = Brand.Rose, modifier = Modifier.size(56.dp))
        Column(Modifier.padding(top = 20.dp)) {
            GlassCard {
                Text(message, color = Brand.Text, fontSize = 14.sp)
            }
        }
        Box(
            Modifier
                .padding(top = 24.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brand.accentGradient())
                .clickable(onClick = onBack)
                .padding(horizontal = 28.dp, vertical = 14.dp)
        ) {
            Text("Back to home", color = Color(0xFF04120C), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun createImageUri(context: Context): Uri {
    val dir = File(context.getExternalFilesDir(null), "images").apply { mkdirs() }
    val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
