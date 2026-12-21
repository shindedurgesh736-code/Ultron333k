package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.UltronKeyStoreManager
import com.example.ui.theme.UltronBlack
import com.example.ui.theme.UltronCardBorder
import com.example.ui.theme.UltronGreenOnline
import com.example.ui.theme.UltronOrangeWarning
import com.example.ui.theme.UltronRedBright
import com.example.ui.theme.UltronRedPrimary
import com.example.ui.theme.UltronSurface
import com.example.ui.theme.UltronSurfaceVariant
import com.example.ui.theme.UltronTextMuted
import com.example.ui.theme.UltronTextPrimary
import com.example.ui.theme.UltronTextSecondary
import com.example.viewmodel.ConnectionState
import com.example.viewmodel.UltronScreen
import com.example.viewmodel.UltronViewModel

@Composable
fun GeminiSettingsScreen(
    viewModel: UltronViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentApiKey by viewModel.apiKey.collectAsState()
    val hasApiKey by viewModel.hasApiKey.collectAsState()
    val selectedModel by viewModel.selectedModel.collectAsState()
    val customProxyUrl by viewModel.customProxyUrl.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()
    val connectionLatency by viewModel.connectionLatency.collectAsState()
    val connectionErrorMsg by viewModel.connectionErrorMsg.collectAsState()

    var inputKey by remember(currentApiKey) { mutableStateOf(currentApiKey) }
    var inputProxy by remember(customProxyUrl) { mutableStateOf(customProxyUrl) }
    var showKeyText by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    var ttsPitch by remember { mutableFloatStateOf(viewModel.keyStoreManager.getTtsPitch()) }
    var ttsSpeed by remember { mutableFloatStateOf(viewModel.keyStoreManager.getTtsSpeed()) }
    var autoSpeak by remember { mutableStateOf(viewModel.keyStoreManager.isSpeechAutoPlayEnabled()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UltronBlack)
            .verticalScroll(rememberScrollState())
    ) {
        // Settings Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(UltronSurface)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(UltronScreen.HOME) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = UltronTextPrimary
                )
            }
            Column {
                Text(
                    text = "SETTINGS → GEMINI AI BRAIN",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = UltronRedBright,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Android Keystore Encrypted Local Vault",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltronTextMuted
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Connection Status Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = UltronSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        when (connectionState) {
                            ConnectionState.CONNECTED -> UltronGreenOnline.copy(alpha = 0.5f)
                            ConnectionState.TESTING -> UltronRedBright.copy(alpha = 0.5f)
                            ConnectionState.ERROR -> UltronRedPrimary
                            ConnectionState.DISCONNECTED -> UltronOrangeWarning.copy(alpha = 0.4f)
                        },
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(
                                when (connectionState) {
                                    ConnectionState.CONNECTED -> UltronGreenOnline
                                    ConnectionState.TESTING -> UltronRedBright
                                    ConnectionState.ERROR -> UltronRedPrimary
                                    ConnectionState.DISCONNECTED -> UltronOrangeWarning
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (connectionState) {
                                ConnectionState.CONNECTED -> "CONNECTED: GEMINI ONLINE"
                                ConnectionState.TESTING -> "TESTING CONNECTION..."
                                ConnectionState.ERROR -> "CONNECTION ANOMALY"
                                ConnectionState.DISCONNECTED -> "DISCONNECTED (OFFLINE MODE)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = UltronTextPrimary
                        )

                        if (connectionLatency != null && connectionState == ConnectionState.CONNECTED) {
                            Text(
                                text = "Latency: ${connectionLatency}ms • Model: $selectedModel",
                                style = MaterialTheme.typography.bodySmall,
                                color = UltronGreenOnline
                            )
                        } else if (connectionErrorMsg != null) {
                            Text(
                                text = connectionErrorMsg ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = UltronRedBright
                            )
                        } else {
                            Text(
                                text = if (hasApiKey) "Key verified & ready" else "Attach a Gemini API Key below",
                                style = MaterialTheme.typography.bodySmall,
                                color = UltronTextMuted
                            )
                        }
                    }
                }
            }

            // 2. Gemini API Key Input Section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = UltronSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, UltronCardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = UltronRedBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Gemini API Key",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = UltronTextPrimary
                            )
                        }

                        // Paste from Clipboard Button
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
                                if (!clip.isNullOrBlank()) {
                                    inputKey = clip.trim()
                                    Toast.makeText(context, "API Key pasted from clipboard", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = "Paste",
                                tint = UltronTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Paste", fontSize = 12.sp, color = UltronTextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inputKey,
                        onValueChange = { inputKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("AIzaSy...", color = UltronTextMuted) },
                        visualTransformation = if (showKeyText) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showKeyText = !showKeyText }) {
                                Icon(
                                    imageVector = if (showKeyText) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showKeyText) "Hide Key" else "Show Key",
                                    tint = UltronTextSecondary
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = UltronRedPrimary,
                            unfocusedBorderColor = UltronCardBorder,
                            focusedTextColor = UltronTextPrimary,
                            unfocusedTextColor = UltronTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action Buttons Row: Save & Connect, Test, Remove
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.saveApiKey(inputKey)
                                viewModel.testApiConnection()
                                Toast.makeText(context, "API Key saved and encrypted", Toast.LENGTH_SHORT).show()
                            },
                            enabled = inputKey.isNotBlank(),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = UltronRedPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Save & Connect", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.testApiConnection() },
                            enabled = hasApiKey || inputKey.isNotBlank(),
                            modifier = Modifier.weight(0.9f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (connectionState == ConnectionState.TESTING) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = UltronRedBright, strokeWidth = 2.dp)
                            } else {
                                Text("Test Ping", color = UltronTextPrimary)
                            }
                        }

                        if (hasApiKey) {
                            IconButton(
                                onClick = { showDeleteConfirmDialog = true },
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(Color(0xFF260D12), RoundedCornerShape(10.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove Key",
                                    tint = UltronRedBright
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Hardware Keystore security note
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A0A10), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = UltronGreenOnline,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Secured with Android Keystore AES-256-GCM. Keys never leave this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = UltronTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 3. Supported Model Selector
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = UltronSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, UltronCardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = UltronRedBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Active Gemini Model",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = UltronTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    UltronKeyStoreManager.SUPPORTED_MODELS.forEach { model ->
                        val isSelected = model.id == selectedModel
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(0xFF200F17) else Color(0xFF12121C),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) UltronRedPrimary else UltronCardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    viewModel.setModel(model.id)
                                    viewModel.testApiConnection()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, if (isSelected) UltronRedBright else UltronTextMuted, CircleShape)
                                        .background(if (isSelected) UltronRedBright else Color.Transparent)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = model.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = UltronTextPrimary
                                    )
                                    Text(
                                        text = model.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UltronTextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Custom Backend Proxy (For Production Deployments)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = UltronSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, UltronCardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Custom Backend Proxy (Optional)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = UltronTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "For production proxies or private gateways. Leave blank for default Google Gemini endpoints.",
                        style = MaterialTheme.typography.bodySmall,
                        color = UltronTextMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = inputProxy,
                        onValueChange = {
                            inputProxy = it
                            viewModel.setProxyUrl(it)
                        },
                        placeholder = { Text("https://my-proxy.example.com/v1beta", color = UltronTextMuted, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = UltronRedPrimary,
                            unfocusedBorderColor = UltronCardBorder,
                            focusedTextColor = UltronTextPrimary,
                            unfocusedTextColor = UltronTextPrimary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // 5. Ultron Voice Synthesis Parameters
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = UltronSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, UltronCardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Auto-Speak Answers",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = UltronTextPrimary
                        )
                        Switch(
                            checked = autoSpeak,
                            onCheckedChange = {
                                autoSpeak = it
                                viewModel.keyStoreManager.setSpeechAutoPlayEnabled(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = UltronRedPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Deep Pitch: ${(ttsPitch * 100).toInt()}% (Lower = Deeper Ultron resonance)",
                        style = MaterialTheme.typography.bodySmall,
                        color = UltronTextSecondary
                    )
                    Slider(
                        value = ttsPitch,
                        onValueChange = {
                            ttsPitch = it
                            viewModel.keyStoreManager.setTtsPitch(it)
                            viewModel.voiceManager.configureUltronVoiceTone()
                        },
                        valueRange = 0.5f..1.2f,
                        colors = SliderDefaults.colors(
                            thumbColor = UltronRedBright,
                            activeTrackColor = UltronRedPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Vocal Rate: ${(ttsSpeed * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = UltronTextSecondary
                    )
                    Slider(
                        value = ttsSpeed,
                        onValueChange = {
                            ttsSpeed = it
                            viewModel.keyStoreManager.setTtsSpeed(it)
                            viewModel.voiceManager.configureUltronVoiceTone()
                        },
                        valueRange = 0.7f..1.3f,
                        colors = SliderDefaults.colors(
                            thumbColor = UltronRedBright,
                            activeTrackColor = UltronRedPrimary
                        )
                    )

                    OutlinedButton(
                        onClick = {
                            viewModel.voiceManager.speak("Ultron acoustic calibration verified. Intelligence core fully operational.", overrideMute = true)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Test Vocal Synthesizer", color = UltronTextPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Confirmation dialog for removing key
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Disconnect & Purge Key?", color = UltronTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will remove your encrypted Gemini API Key from the Android Keystore. Ultron will operate in local Offline Mode.",
                    color = UltronTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeApiKey()
                        inputKey = ""
                        showDeleteConfirmDialog = false
                        Toast.makeText(context, "API Key removed. Switched to Offline Mode.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UltronRedPrimary)
                ) {
                    Text("Purge Key")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel", color = UltronTextMuted)
                }
            },
            containerColor = Color(0xFF141320)
        )
    }
}
