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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessageEntity
import com.example.ui.components.CodeBlockView
import com.example.ui.theme.UltronBlack
import com.example.ui.theme.UltronCardBorder
import com.example.ui.theme.UltronGreenOnline
import com.example.ui.theme.UltronRedBright
import com.example.ui.theme.UltronRedPrimary
import com.example.ui.theme.UltronSurface
import com.example.ui.theme.UltronSurfaceVariant
import com.example.ui.theme.UltronTextMuted
import com.example.ui.theme.UltronTextPrimary
import com.example.ui.theme.UltronTextSecondary
import com.example.viewmodel.UltronScreen
import com.example.viewmodel.UltronViewModel

@Composable
fun ChatScreen(
    viewModel: UltronViewModel,
    onStartVoiceInput: () -> Unit,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.chatMessages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val isSpeaking by viewModel.voiceManager.isSpeaking.collectAsState()
    val isScreenSharing by viewModel.screenCaptureManager.isScreenSharing.collectAsState()
    val hasKey by viewModel.hasApiKey.collectAsState()

    var textInput by remember { mutableStateOf("") }
    var attachScreenData by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(messages.size, isGenerating) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UltronBlack)
            .imePadding()
    ) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(UltronSurface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(UltronScreen.HOME) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Home",
                    tint = UltronTextPrimary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ULTRON INTELLIGENCE",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = UltronRedBright
                )
                Text(
                    text = if (hasKey) "Context-Aware Neural Stream" else "Local Offline Directives",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltronTextMuted
                )
            }

            // Stop Speaking button if active
            if (isSpeaking) {
                IconButton(onClick = { viewModel.voiceManager.stopSpeaking() }) {
                    Icon(
                        imageVector = Icons.Default.StopCircle,
                        contentDescription = "Stop Speech",
                        tint = UltronRedBright
                    )
                }
            }

            // Clear chat button
            IconButton(onClick = { viewModel.clearChatHistory() }) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Clear History",
                    tint = UltronTextSecondary
                )
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            items(messages, key = { it.id }) { message ->
                ChatMessageItem(
                    message = message,
                    onSpeak = { viewModel.voiceManager.speak(message.content, overrideMute = true) }
                )
            }

            if (isGenerating) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = UltronRedPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Synthesizing response...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = UltronRedBright
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Screen Attachment Indicator if active
        if (attachScreenData) {
            Surface(
                color = Color(0xFF1B1422),
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ScreenShare,
                            contentDescription = null,
                            tint = UltronGreenOnline,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Screen Sense payload will be analyzed by Gemini",
                            style = MaterialTheme.typography.labelSmall,
                            color = UltronGreenOnline
                        )
                    }
                    Text(
                        text = "Remove",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltronTextMuted,
                        modifier = Modifier.clickable { attachScreenData = false }
                    )
                }
            }
        }

        // Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(UltronSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Screen attachment toggle button
            IconButton(
                onClick = { attachScreenData = !attachScreenData },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ScreenShare,
                    contentDescription = "Attach Screen Data",
                    tint = if (attachScreenData) UltronGreenOnline else UltronTextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = {
                    Text(
                        text = "Enter query or directive (EN / हिंदी / Hinglish)...",
                        color = UltronTextMuted,
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = UltronRedPrimary,
                    unfocusedBorderColor = UltronCardBorder,
                    focusedTextColor = UltronTextPrimary,
                    unfocusedTextColor = UltronTextPrimary,
                    cursorColor = UltronRedBright
                ),
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendMessage(textInput, isVoice = false, includeScreenSense = attachScreenData)
                            textInput = ""
                            attachScreenData = false
                            focusManager.clearFocus()
                        }
                    }
                ),
                maxLines = 4
            )

            if (textInput.isBlank()) {
                IconButton(
                    onClick = onStartVoiceInput,
                    modifier = Modifier
                        .size(44.dp)
                        .background(UltronRedPrimary.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice Input",
                        tint = UltronRedBright,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = {
                        viewModel.sendMessage(textInput, isVoice = false, includeScreenSense = attachScreenData)
                        textInput = ""
                        attachScreenData = false
                        focusManager.clearFocus()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(UltronRedPrimary, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Message",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageItem(
    message: ChatMessageEntity,
    onSpeak: () -> Unit
) {
    val isUser = message.role == "user"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        // Sender and Language pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (isUser) "YOU" else "ULTRON AI",
                style = MaterialTheme.typography.labelSmall,
                color = if (isUser) UltronTextMuted else UltronRedBright,
                fontWeight = FontWeight.Bold
            )

            if (!isUser && message.language.isNotBlank()) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF1E1118)
                ) {
                    Text(
                        text = message.language,
                        style = MaterialTheme.typography.labelSmall,
                        color = UltronRedBright,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }

        // Message Card
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) UltronSurfaceVariant else Color(0xFF100F1A),
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = if (isUser) UltronCardBorder else UltronRedPrimary.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // If message contains code blocks, render code blocks cleanly
                if (message.content.contains("```")) {
                    RenderFormattedContent(message.content)
                } else {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = UltronTextPrimary,
                        lineHeight = 22.sp
                    )
                }

                // AI Action row (Speak aloud button)
                if (!isUser) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = onSpeak,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Read Aloud",
                                tint = UltronTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderFormattedContent(content: String) {
    val parts = content.split("```")
    for (i in parts.indices) {
        val part = parts[i]
        if (i % 2 == 1) {
            // Code block
            val lines = part.trim().lines()
            val firstLine = lines.firstOrNull().orEmpty().trim()
            val lang = if (firstLine.isNotBlank() && firstLine.all { it.isLetter() }) firstLine else "Code"
            val codeBody = if (firstLine == lang) lines.drop(1).joinToString("\n") else part

            CodeBlockView(
                code = codeBody.trim(),
                language = lang,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        } else {
            // Text part
            if (part.trim().isNotEmpty()) {
                Text(
                    text = part.trim(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = UltronTextPrimary,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}
