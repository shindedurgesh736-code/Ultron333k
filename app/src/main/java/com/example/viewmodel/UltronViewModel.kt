package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiApiClient
import com.example.ai.LanguageDetector
import com.example.data.ChatMessageEntity
import com.example.data.OfflineReminderEntity
import com.example.data.UltronDatabase
import com.example.screen.ScreenCaptureManager
import com.example.security.UltronKeyStoreManager
import com.example.voice.UltronVoiceManager
import com.example.voice.VoiceCommandHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UltronScreen {
    HOME,
    CHAT,
    SETTINGS,
    OFFLINE_TOOLS
}

enum class ConnectionState {
    DISCONNECTED,
    CONNECTED,
    TESTING,
    ERROR
}

class UltronViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "UltronViewModel"
    }

    val keyStoreManager = UltronKeyStoreManager(application)
    private val database = UltronDatabase.getDatabase(application)
    private val chatDao = database.chatMessageDao()
    private val reminderDao = database.offlineReminderDao()

    val geminiApiClient = GeminiApiClient()
    val voiceManager = UltronVoiceManager(application, keyStoreManager)
    val commandHandler = VoiceCommandHandler(application)
    val screenCaptureManager = ScreenCaptureManager(application)

    // Navigation
    private val _currentScreen = MutableStateFlow(UltronScreen.HOME)
    val currentScreen: StateFlow<UltronScreen> = _currentScreen.asStateFlow()

    // API Key & Model State
    private val _apiKey = MutableStateFlow(keyStoreManager.getApiKey())
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _hasApiKey = MutableStateFlow(keyStoreManager.hasApiKey())
    val hasApiKey: StateFlow<Boolean> = _hasApiKey.asStateFlow()

    private val _selectedModel = MutableStateFlow(keyStoreManager.getSelectedModel())
    val selectedModel: StateFlow<String> = _selectedModel.asStateFlow()

    private val _customProxyUrl = MutableStateFlow(keyStoreManager.getCustomBackendUrl())
    val customProxyUrl: StateFlow<String> = _customProxyUrl.asStateFlow()

    private val _connectionState = MutableStateFlow(
        if (keyStoreManager.hasApiKey()) ConnectionState.CONNECTED else ConnectionState.DISCONNECTED
    )
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _connectionLatency = MutableStateFlow<Long?>(null)
    val connectionLatency: StateFlow<Long?> = _connectionLatency.asStateFlow()

    private val _connectionErrorMsg = MutableStateFlow<String?>(null)
    val connectionErrorMsg: StateFlow<String?> = _connectionErrorMsg.asStateFlow()

    // Chat History from Room
    val chatMessages: StateFlow<List<ChatMessageEntity>> = chatDao.getAllMessages()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Offline Reminders from Room
    val offlineReminders: StateFlow<List<OfflineReminderEntity>> = reminderDao.getAllReminders()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Generation state
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    // First run dialog
    private val _showFirstRunDialog = MutableStateFlow(!keyStoreManager.isFirstRunCompleted())
    val showFirstRunDialog: StateFlow<Boolean> = _showFirstRunDialog.asStateFlow()

    init {
        // Initial welcome message if chat database is completely empty
        viewModelScope.launch {
            val count = chatDao.getRecentMessages(1)
            if (count.isEmpty()) {
                chatDao.insertMessage(
                    ChatMessageEntity(
                        role = "model",
                        content = "Hello! I am Ultron AI, your smart personal assistant. Connect your Gemini API key in Settings, or use voice commands and offline tools.",
                        language = "English"
                    )
                )
            }
        }
    }

    fun navigateTo(screen: UltronScreen) {
        _currentScreen.value = screen
    }

    fun completeFirstRun(goToSettings: Boolean) {
        keyStoreManager.setFirstRunCompleted(true)
        _showFirstRunDialog.value = false
        if (goToSettings) {
            _currentScreen.value = UltronScreen.SETTINGS
        }
    }

    // --- Gemini Settings Actions ---

    fun saveApiKey(newKey: String) {
        keyStoreManager.saveApiKey(newKey)
        _apiKey.value = keyStoreManager.getApiKey()
        _hasApiKey.value = keyStoreManager.hasApiKey()
        _connectionState.value = if (_hasApiKey.value) ConnectionState.CONNECTED else ConnectionState.DISCONNECTED
        _connectionErrorMsg.value = null
    }

    fun removeApiKey() {
        keyStoreManager.removeApiKey()
        _apiKey.value = ""
        _hasApiKey.value = false
        _connectionState.value = ConnectionState.DISCONNECTED
        _connectionLatency.value = null
        _connectionErrorMsg.value = null
    }

    fun setModel(modelId: String) {
        keyStoreManager.setSelectedModel(modelId)
        _selectedModel.value = modelId
    }

    fun setProxyUrl(url: String) {
        keyStoreManager.setCustomBackendUrl(url)
        _customProxyUrl.value = url
    }

    fun testApiConnection() {
        val key = _apiKey.value
        if (key.isBlank()) {
            _connectionState.value = ConnectionState.ERROR
            _connectionErrorMsg.value = "Cannot test: No API key provided."
            return
        }

        viewModelScope.launch {
            _connectionState.value = ConnectionState.TESTING
            _connectionErrorMsg.value = null
            val result = geminiApiClient.testConnection(key, _selectedModel.value, _customProxyUrl.value)
            result.fold(
                onSuccess = { latency ->
                    _connectionState.value = ConnectionState.CONNECTED
                    _connectionLatency.value = latency
                    _connectionErrorMsg.value = null
                },
                onFailure = { err ->
                    _connectionState.value = ConnectionState.ERROR
                    _connectionErrorMsg.value = err.message
                }
            )
        }
    }

    // --- Message & Prompt Processing ---

    fun sendMessage(prompt: String, isVoice: Boolean = false, includeScreenSense: Boolean = false) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            // 1. Insert user message to Room
            val userMsg = ChatMessageEntity(
                role = "user",
                content = trimmed,
                isVoice = isVoice,
                hasScreenData = includeScreenSense
            )
            chatDao.insertMessage(userMsg)

            // 2. Check local voice & device commands first
            val cmdResult = commandHandler.processCommand(trimmed, voiceManager)
            if (cmdResult.isHandledLocally) {
                val modelMsg = ChatMessageEntity(
                    role = "model",
                    content = cmdResult.feedbackMessage,
                    isVoice = isVoice,
                    language = "English"
                )
                chatDao.insertMessage(modelMsg)
                voiceManager.speak(cmdResult.feedbackMessage)
                return@launch
            }

            // 3. Check for API key
            val currentKey = _apiKey.value
            if (currentKey.isBlank()) {
                val offlineMsg = "ULTRON Intelligence Core is in Offline Mode. Connect your Gemini API Key in Settings → Gemini AI Brain to unlock cloud reasoning, or use offline device commands like 'Open YouTube', 'Flashlight on', or 'Battery'."
                chatDao.insertMessage(
                    ChatMessageEntity(
                        role = "model",
                        content = offlineMsg,
                        isVoice = isVoice,
                        language = "English"
                    )
                )
                voiceManager.speak(offlineMsg)
                return@launch
            }

            // 4. Send to Gemini
            _isGenerating.value = true
            var screenBase64: String? = null
            if (includeScreenSense) {
                val bmp = screenCaptureManager.captureFrame()
                screenBase64 = screenCaptureManager.getBase64Jpeg(bmp)
            }

            // Gather recent history for conversation context
            val recentEntities = chatDao.getRecentMessages(8)
            val history = recentEntities.reversed().map { it.role to it.content }

            val response = geminiApiClient.generateContent(
                apiKey = currentKey,
                model = _selectedModel.value,
                prompt = trimmed,
                history = history,
                imageBase64Jpeg = screenBase64,
                customProxyUrl = _customProxyUrl.value
            )

            _isGenerating.value = false

            when (response) {
                is GeminiApiClient.ApiResponse.Success -> {
                    val lang = LanguageDetector.detect(response.text).label
                    val hasCode = response.text.contains("```")
                    val modelMsg = ChatMessageEntity(
                        role = "model",
                        content = response.text,
                        modelUsed = _selectedModel.value,
                        language = lang,
                        isVoice = isVoice,
                        isCodeBlock = hasCode,
                        hasScreenData = includeScreenSense
                    )
                    chatDao.insertMessage(modelMsg)
                    voiceManager.speak(response.text)
                }
                is GeminiApiClient.ApiResponse.Error -> {
                    if (response.statusCode in listOf(401, 403)) {
                        _connectionState.value = ConnectionState.ERROR
                        _connectionErrorMsg.value = response.userMessage
                    }
                    val errorMsg = ChatMessageEntity(
                        role = "model",
                        content = "⚠️ ${response.userMessage}",
                        language = "English"
                    )
                    chatDao.insertMessage(errorMsg)
                    voiceManager.speak("System alert: ${response.userMessage}")
                }
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            chatDao.clearAll()
            chatDao.insertMessage(
                ChatMessageEntity(
                    role = "model",
                    content = "Chat history cleared.",
                    language = "English"
                )
            )
        }
    }

    // --- Offline Reminders ---

    fun addOfflineReminder(title: String, details: String, category: String = "Task") {
        viewModelScope.launch {
            reminderDao.insertReminder(
                OfflineReminderEntity(
                    title = title.trim(),
                    details = details.trim(),
                    category = category
                )
            )
        }
    }

    fun toggleReminderCompleted(reminder: OfflineReminderEntity) {
        viewModelScope.launch {
            reminderDao.updateReminder(reminder.copy(isCompleted = !reminder.isCompleted))
        }
    }

    fun deleteReminder(reminder: OfflineReminderEntity) {
        viewModelScope.launch {
            reminderDao.deleteReminder(reminder)
        }
    }

    fun setListening(listening: Boolean) {
        _isListening.value = listening
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.shutdown()
        screenCaptureManager.stopScreenCapture()
    }
}
