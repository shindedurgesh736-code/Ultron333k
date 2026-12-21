package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OfflineReminderEntity
import com.example.ui.theme.UltronBlack
import com.example.ui.theme.UltronCardBorder
import com.example.ui.theme.UltronGreenOnline
import com.example.ui.theme.UltronOrangeWarning
import com.example.ui.theme.UltronRedBright
import com.example.ui.theme.UltronRedPrimary
import com.example.ui.theme.UltronSurface
import com.example.ui.theme.UltronTextMuted
import com.example.ui.theme.UltronTextPrimary
import com.example.ui.theme.UltronTextSecondary
import com.example.viewmodel.UltronScreen
import com.example.viewmodel.UltronViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OfflineToolsScreen(
    viewModel: UltronViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reminders by viewModel.offlineReminders.collectAsState()

    var newReminderText by remember { mutableStateOf("") }
    var newReminderDetails by remember { mutableStateOf("") }

    // Read current battery level
    val batteryStatus: Intent? = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 100
    val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UltronBlack)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Header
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
                    text = "OFFLINE SYSTEM MODULES",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = UltronRedBright,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Zero Network Dependency • 100% Local Execution",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltronGreenOnline
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Device Telemetry Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Battery Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = UltronSurface),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, UltronCardBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = UltronGreenOnline, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Battery Power", style = MaterialTheme.typography.labelMedium, color = UltronTextSecondary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("$batteryPct%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = UltronTextPrimary)
                    }
                }

                // Clock Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = UltronSurface),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, UltronCardBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = UltronRedBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("System Time", style = MaterialTheme.typography.labelMedium, color = UltronTextSecondary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(currentTime, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = UltronTextPrimary)
                    }
                }
            }

            // 2. Hardware Control: Flashlight Toggle
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = UltronSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, UltronCardBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(UltronRedPrimary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.FlashlightOn, contentDescription = null, tint = UltronRedBright, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Tactical Flashlight", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = UltronTextPrimary)
                            Text("Direct hardware torch control", style = MaterialTheme.typography.bodySmall, color = UltronTextMuted)
                        }
                    }

                    Row {
                        Button(
                            onClick = { viewModel.sendMessage("Turn on flashlight", isVoice = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = UltronRedPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("ON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = { viewModel.sendMessage("Turn off flashlight", isVoice = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF261218)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("OFF", fontSize = 12.sp, color = UltronTextSecondary)
                        }
                    }
                }
            }

            // 3. Offline App Launchers
            Text(
                text = "OFFLINE APP LAUNCHERS",
                style = MaterialTheme.typography.labelSmall,
                color = UltronTextMuted,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppShortcutButton("YouTube", Icons.Default.Videocam, Modifier.weight(1f)) {
                    viewModel.sendMessage("Open YouTube", isVoice = false)
                }
                AppShortcutButton("Camera", Icons.Default.CameraAlt, Modifier.weight(1f)) {
                    viewModel.sendMessage("Open Camera", isVoice = false)
                }
                AppShortcutButton("Settings", Icons.Default.Settings, Modifier.weight(1f)) {
                    viewModel.sendMessage("Open Settings", isVoice = false)
                }
                AppShortcutButton("Browser", Icons.Default.Language, Modifier.weight(1f)) {
                    viewModel.sendMessage("Open Chrome", isVoice = false)
                }
            }

            // 4. Offline Notes & Reminders (Persisted in Room)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = UltronSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, UltronCardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Local Directives & Reminders",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = UltronTextPrimary
                    )
                    Text(
                        text = "Encrypted in local Room SQLite database",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltronTextMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newReminderText,
                            onValueChange = { newReminderText = it },
                            placeholder = { Text("New task or reminder...", color = UltronTextMuted, fontSize = 13.sp) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = UltronRedPrimary,
                                unfocusedBorderColor = UltronCardBorder,
                                focusedTextColor = UltronTextPrimary,
                                unfocusedTextColor = UltronTextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (newReminderText.isNotBlank()) {
                                    viewModel.addOfflineReminder(newReminderText, newReminderDetails)
                                    newReminderText = ""
                                    newReminderDetails = ""
                                }
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .background(UltronRedPrimary, RoundedCornerShape(10.dp))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (reminders.isEmpty()) {
                        Text(
                            text = "No offline directives recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = UltronTextMuted,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        reminders.forEach { reminder ->
                            ReminderItemRow(
                                reminder = reminder,
                                onToggle = { viewModel.toggleReminderCompleted(reminder) },
                                onDelete = { viewModel.deleteReminder(reminder) }
                            )
                        }
                    }
                }
            }

            // 5. Online vs Offline Capability Matrix
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = UltronSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, UltronCardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SYSTEM CAPABILITY MATRIX",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = UltronRedBright
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    CapabilityRow("Deep Male Voice Synthesizer (TTS)", isOnlineOnly = false)
                    CapabilityRow("App Launching & YouTube Query", isOnlineOnly = false)
                    CapabilityRow("Tactical Torch & Sensors", isOnlineOnly = false)
                    CapabilityRow("Local SQLite Notes & Reminders", isOnlineOnly = false)
                    CapabilityRow("Keystore AES-256 Key Encryption", isOnlineOnly = false)
                    CapabilityRow("Gemini 2.0 / 1.5 Cloud Reasoning", isOnlineOnly = true)
                    CapabilityRow("Multimodal Screen Understanding", isOnlineOnly = true)
                    CapabilityRow("Complex Programming Generation", isOnlineOnly = true)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AppShortcutButton(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = UltronSurface,
        modifier = modifier
            .border(1.dp, UltronCardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = UltronRedBright, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = UltronTextPrimary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ReminderItemRow(
    reminder: OfflineReminderEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color(0xFF13121F), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggle, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = if (reminder.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (reminder.isCompleted) UltronGreenOnline else UltronTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = reminder.title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (reminder.isCompleted) UltronTextMuted else UltronTextPrimary,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = UltronRedBright,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CapabilityRow(title: String, isOnlineOnly: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodySmall, color = UltronTextSecondary)
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = if (isOnlineOnly) Color(0xFF261019) else Color(0xFF0F2615)
        ) {
            Text(
                text = if (isOnlineOnly) "GEMINI CLOUD" else "OFFLINE READY",
                style = MaterialTheme.typography.labelSmall,
                color = if (isOnlineOnly) UltronRedBright else UltronGreenOnline,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
