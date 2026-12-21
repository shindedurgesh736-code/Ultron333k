package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.UltronReactorCore
import com.example.ui.theme.UltronBlack
import com.example.ui.theme.UltronCardBorder
import com.example.ui.theme.UltronGreenOnline
import com.example.ui.theme.UltronOrangeWarning
import com.example.ui.theme.UltronRedBright
import com.example.ui.theme.UltronRedGlow
import com.example.ui.theme.UltronRedPrimary
import com.example.ui.theme.UltronSurface
import com.example.ui.theme.UltronTextMuted
import com.example.ui.theme.UltronTextPrimary
import com.example.ui.theme.UltronTextSecondary
import com.example.viewmodel.UltronScreen
import com.example.viewmodel.UltronViewModel

@Composable
fun HomeScreen(
    viewModel: UltronViewModel,
    onStartVoiceInput: () -> Unit,
    onRequestScreenCapture: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasKey by viewModel.hasApiKey.collectAsState()
    val modelId by viewModel.selectedModel.collectAsState()
    val isSpeaking by viewModel.voiceManager.isSpeaking.collectAsState()
    val isMuted by viewModel.voiceManager.isMuted.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val isScreenSharing by viewModel.screenCaptureManager.isScreenSharing.collectAsState()

    val quickCommands = listOf(
        "Open YouTube",
        "Turn on flashlight",
        "Battery status",
        "Search YouTube for Android Kotlin",
        "Current time",
        "Open Camera",
        "Write a Python script"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UltronBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ULTRON AI",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = UltronRedBright,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "ADVANCED INTELLIGENCE SYSTEM",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltronTextMuted,
                    letterSpacing = 1.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Voice Mute Toggle
                IconButton(
                    onClick = { viewModel.voiceManager.toggleMute() },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Toggle Mute",
                        tint = if (isMuted) UltronOrangeWarning else UltronTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Settings icon button
                IconButton(
                    onClick = { viewModel.navigateTo(UltronScreen.SETTINGS) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Gemini Settings",
                        tint = UltronTextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Connection Status Banner Pill
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF11101A),
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = if (hasKey) UltronGreenOnline.copy(alpha = 0.4f) else UltronOrangeWarning.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(20.dp)
                )
                .clickable { viewModel.navigateTo(UltronScreen.SETTINGS) }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (hasKey) UltronGreenOnline else UltronOrangeWarning)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasKey) "GEMINI CORE ONLINE ($modelId)" else "OFFLINE MODE (Tap to connect API)",
                    style = MaterialTheme.typography.labelMedium,
                    color = UltronTextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Center Animated Reactor Core
        Box(
            modifier = Modifier.size(250.dp),
            contentAlignment = Alignment.Center
        ) {
            UltronReactorCore(
                size = 240.dp,
                isSpeaking = isSpeaking,
                isListening = isListening,
                onClick = onStartVoiceInput
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Voice State and Stop Button
        if (isSpeaking) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color(0xFF220D12), RoundedCornerShape(12.dp))
                    .border(1.dp, UltronRedPrimary, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clickable { viewModel.voiceManager.stopSpeaking() }
            ) {
                Icon(
                    imageVector = Icons.Default.StopCircle,
                    contentDescription = "Stop Speech",
                    tint = UltronRedBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Vocalizing... Tap to silence",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UltronTextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        } else if (isListening) {
            Text(
                text = "LISTENING FOR DIRECTIVE...",
                style = MaterialTheme.typography.bodyMedium,
                color = UltronRedBright,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        } else {
            Text(
                text = "TAP CORE OR MIC FOR VOICE COMMAND",
                style = MaterialTheme.typography.labelMedium,
                color = UltronTextSecondary,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Quick Navigation Grid (2x2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "AI Chat",
                subtitle = "Multilingual & Code",
                icon = Icons.Default.Chat,
                accentColor = UltronRedPrimary,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.navigateTo(UltronScreen.CHAT) }
            )

            QuickActionCard(
                title = "Voice Directive",
                subtitle = "Deep Male Vocalizer",
                icon = Icons.Default.Mic,
                accentColor = UltronRedBright,
                modifier = Modifier.weight(1f),
                onClick = onStartVoiceInput
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Screen Sense",
                subtitle = if (isScreenSharing) "Active (Analyzing)" else "Live Multimodal",
                icon = Icons.Default.ScreenShare,
                accentColor = if (isScreenSharing) UltronGreenOnline else UltronRedPrimary,
                modifier = Modifier.weight(1f),
                onClick = onRequestScreenCapture
            )

            QuickActionCard(
                title = "Offline Modules",
                subtitle = "Apps, Torch, Tasks",
                icon = Icons.Default.OfflineBolt,
                accentColor = UltronOrangeWarning,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.navigateTo(UltronScreen.OFFLINE_TOOLS) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Directives Prompt Chips
        Text(
            text = "QUICK DIRECTIVES",
            style = MaterialTheme.typography.labelSmall,
            color = UltronTextMuted,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickCommands) { command ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = UltronSurface,
                    modifier = Modifier
                        .border(1.dp, UltronCardBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            viewModel.navigateTo(UltronScreen.CHAT)
                            viewModel.sendMessage(command, isVoice = false)
                        }
                ) {
                    Text(
                        text = command,
                        style = MaterialTheme.typography.bodySmall,
                        color = UltronTextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UltronSurface),
        modifier = modifier
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(accentColor.copy(alpha = 0.5f), UltronCardBorder)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = UltronTextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = UltronTextMuted
            )
        }
    }
}
