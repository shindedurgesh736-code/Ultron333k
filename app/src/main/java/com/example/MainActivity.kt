package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.FirstRunDialog
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.GeminiSettingsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OfflineToolsScreen
import com.example.ui.theme.UltronBlack
import com.example.ui.theme.UltronTheme
import com.example.viewmodel.UltronScreen
import com.example.viewmodel.UltronViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            UltronTheme {
                UltronApp()
            }
        }
    }
}

@Composable
fun UltronApp(
    viewModel: UltronViewModel = viewModel()
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val showFirstRunDialog by viewModel.showFirstRunDialog.collectAsState()

    // Permissions launcher
    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    LaunchedEffect(Unit) {
        val permissions = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CAMERA
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionsLauncher.launch(permissions.toTypedArray())
    }

    // Speech-to-Text launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.setListening(false)
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val spokenMatches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = spokenMatches?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                viewModel.navigateTo(UltronScreen.CHAT)
                viewModel.sendMessage(spokenText, isVoice = true)
            }
        }
    }

    fun startVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a directive or question...")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            viewModel.setListening(true)
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            viewModel.setListening(false)
        }
    }

    // Screen Capture MediaProjection launcher
    val screenCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            viewModel.screenCaptureManager.onProjectionResult(result.resultCode, result.data!!)
            viewModel.navigateTo(UltronScreen.CHAT)
            viewModel.sendMessage("Analyze my current screen content.", isVoice = false, includeScreenSense = true)
        }
    }

    fun requestScreenCapture() {
        val isSharing = viewModel.screenCaptureManager.isScreenSharing.value
        if (isSharing) {
            viewModel.screenCaptureManager.stopScreenCapture()
        } else {
            val captureIntent = viewModel.screenCaptureManager.createScreenCaptureIntent()
            screenCaptureLauncher.launch(captureIntent)
        }
    }

    // Back handling
    BackHandler(enabled = currentScreen != UltronScreen.HOME) {
        viewModel.navigateTo(UltronScreen.HOME)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(UltronBlack)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                UltronScreen.HOME -> HomeScreen(
                    viewModel = viewModel,
                    onStartVoiceInput = { startVoiceInput() },
                    onRequestScreenCapture = { requestScreenCapture() }
                )
                UltronScreen.CHAT -> ChatScreen(
                    viewModel = viewModel,
                    onStartVoiceInput = { startVoiceInput() }
                )
                UltronScreen.SETTINGS -> GeminiSettingsScreen(
                    viewModel = viewModel
                )
                UltronScreen.OFFLINE_TOOLS -> OfflineToolsScreen(
                    viewModel = viewModel
                )
            }

            if (showFirstRunDialog) {
                FirstRunDialog(
                    onConnectApi = { viewModel.completeFirstRun(goToSettings = true) },
                    onContinueOffline = { viewModel.completeFirstRun(goToSettings = false) }
                )
            }
        }
    }
}
