package com.example.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Handles AES-256-GCM encryption backed by AndroidKeyStore for secure storage
 * of user Gemini API keys without any hardcoded credentials.
 */
class UltronKeyStoreManager(private val context: Context) {

    private val keyStore: KeyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply {
        load(null)
    }

    private val sharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val TAG = "UltronKeyStore"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "UltronGeminiMasterKey"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_LENGTH = 128
        private const val PREFS_NAME = "ultron_secure_vault"

        private const val PREF_ENCRYPTED_API_KEY = "encrypted_gemini_api_key"
        private const val PREF_SELECTED_MODEL = "selected_gemini_model"
        private const val PREF_CUSTOM_BACKEND_URL = "custom_backend_url"
        private const val PREF_FIRST_RUN_DONE = "first_run_completed"
        private const val PREF_SPEECH_AUTO_PLAY = "speech_auto_play"
        private const val PREF_TTS_PITCH = "tts_pitch"
        private const val PREF_TTS_SPEED = "tts_speed"

        const val DEFAULT_MODEL = "gemini-2.0-flash"
        val SUPPORTED_MODELS = listOf(
            ModelInfo("gemini-2.0-flash", "Gemini 2.0 Flash", "Ultra-fast response, next-gen reasoning (Recommended)"),
            ModelInfo("gemini-1.5-flash", "Gemini 1.5 Flash", "Lightweight, highly optimized for general assistance"),
            ModelInfo("gemini-1.5-pro", "Gemini 1.5 Pro", "Complex reasoning, coding & deep multimodal analysis"),
            ModelInfo("gemini-2.5-flash", "Gemini 2.5 Flash", "Latest preview model for bleeding-edge intelligence")
        )
    }

    data class ModelInfo(val id: String, val displayName: String, val description: String)

    init {
        getOrCreateSecretKey()
    }

    @Synchronized
    private fun getOrCreateSecretKey(): SecretKey {
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE_PROVIDER
            )
            val parameterSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()

            keyGenerator.init(parameterSpec)
            keyGenerator.generateKey()
            Log.d(TAG, "Generated hardware-backed AES key in AndroidKeyStore: $KEY_ALIAS")
        }
        val entry = keyStore.getEntry(KEY_ALIAS, null) as KeyStore.SecretKeyEntry
        return entry.secretKey
    }

    /**
     * Encrypts plaintext using AES-256-GCM and returns IV + ciphertext encoded as Base64.
     */
    fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        // Prepend IV (12 bytes) to ciphertext
        val combined = ByteArray(iv.size + encryptedBytes.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)

        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    /**
     * Decrypts Base64 payload containing IV + ciphertext using AndroidKeyStore.
     */
    fun decrypt(encryptedBase64: String): String {
        if (encryptedBase64.isEmpty()) return ""
        return try {
            val combined = Base64.decode(encryptedBase64, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_LENGTH) return ""

            val iv = ByteArray(GCM_IV_LENGTH)
            val cipherText = ByteArray(combined.size - GCM_IV_LENGTH)
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH)
            System.arraycopy(combined, GCM_IV_LENGTH, cipherText, 0, cipherText.size)

            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), spec)
            val decryptedBytes = cipher.doFinal(cipherText)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decrypt API key from AndroidKeyStore", e)
            ""
        }
    }

    // --- Public API Key Management ---

    fun saveApiKey(rawKey: String) {
        val trimmed = rawKey.trim()
        if (trimmed.isEmpty()) {
            removeApiKey()
            return
        }
        val encrypted = encrypt(trimmed)
        sharedPreferences.edit().putString(PREF_ENCRYPTED_API_KEY, encrypted).apply()
        Log.i(TAG, "API key encrypted and stored safely via AndroidKeyStore.")
    }

    fun getApiKey(): String {
        val storedEncrypted = sharedPreferences.getString(PREF_ENCRYPTED_API_KEY, null)
        if (!storedEncrypted.isNullOrEmpty()) {
            val decrypted = decrypt(storedEncrypted)
            if (decrypted.isNotEmpty()) return decrypted
        }
        // Fallback to BuildConfig if provided in environment/secrets
        return try {
            val buildConfigKey = BuildConfig::class.java.getField("GEMINI_API_KEY").get(null) as? String
            buildConfigKey?.takeIf { it.isNotBlank() && it != "MY_GEMINI_API_KEY" } ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    fun hasApiKey(): Boolean {
        return getApiKey().isNotBlank()
    }

    fun removeApiKey() {
        sharedPreferences.edit().remove(PREF_ENCRYPTED_API_KEY).apply()
    }

    // --- Model Selection ---

    fun getSelectedModel(): String {
        return sharedPreferences.getString(PREF_SELECTED_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
    }

    fun setSelectedModel(modelId: String) {
        sharedPreferences.edit().putString(PREF_SELECTED_MODEL, modelId).apply()
    }

    // --- Backend Proxy (Optional for Production Deployments) ---

    fun getCustomBackendUrl(): String {
        return sharedPreferences.getString(PREF_CUSTOM_BACKEND_URL, "") ?: ""
    }

    fun setCustomBackendUrl(url: String) {
        sharedPreferences.edit().putString(PREF_CUSTOM_BACKEND_URL, url.trim()).apply()
    }

    // --- First Launch Onboarding ---

    fun isFirstRunCompleted(): Boolean {
        return sharedPreferences.getBoolean(PREF_FIRST_RUN_DONE, false)
    }

    fun setFirstRunCompleted(completed: Boolean) {
        sharedPreferences.edit().putBoolean(PREF_FIRST_RUN_DONE, completed).apply()
    }

    // --- Speech & Audio Preferences ---

    fun isSpeechAutoPlayEnabled(): Boolean {
        return sharedPreferences.getBoolean(PREF_SPEECH_AUTO_PLAY, true)
    }

    fun setSpeechAutoPlayEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(PREF_SPEECH_AUTO_PLAY, enabled).apply()
    }

    fun getTtsPitch(): Float {
        return sharedPreferences.getFloat(PREF_TTS_PITCH, 0.78f) // Deep Ultron voice pitch
    }

    fun setTtsPitch(pitch: Float) {
        sharedPreferences.edit().putFloat(PREF_TTS_PITCH, pitch).apply()
    }

    fun getTtsSpeed(): Float {
        return sharedPreferences.getFloat(PREF_TTS_SPEED, 0.95f)
    }

    fun setTtsSpeed(speed: Float) {
        sharedPreferences.edit().putFloat(PREF_TTS_SPEED, speed).apply()
    }
}
