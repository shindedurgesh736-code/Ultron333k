package com.example.voice

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.Settings
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VoiceCommandHandler(private val context: Context) {

    companion object {
        private const val TAG = "VoiceCommandHandler"
    }

    data class CommandResult(
        val isHandledLocally: Boolean,
        val feedbackMessage: String,
        val actionTaken: String? = null
    )

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private var isTorchOn = false

    /**
     * Inspects user input for device actions. If matched, executes action and returns feedback.
     * Returns isHandledLocally = false if the request should be delegated to Gemini AI.
     */
    fun processCommand(query: String, voiceManager: UltronVoiceManager? = null): CommandResult {
        val q = query.trim().lowercase()

        // 1. Mute / Stop Talking Commands
        if (q in listOf("stop talking", "shut up", "be quiet", "stop speaking", "hush", "stop voice")) {
            voiceManager?.stopSpeaking()
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = "Voice output paused.",
                actionTaken = "STOP_TTS"
            )
        }

        if (q in listOf("mute", "mute audio", "mute yourself", "mute voice")) {
            voiceManager?.setMute(true)
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = "Voice output muted.",
                actionTaken = "MUTE"
            )
        }

        if (q in listOf("unmute", "unmute audio", "speak again")) {
            voiceManager?.setMute(false)
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = "Voice output unmuted.",
                actionTaken = "UNMUTE"
            )
        }

        // 2. Flashlight / Torch
        if (q.contains("turn on flashlight") || q.contains("flashlight on") || q.contains("torch on")) {
            val success = toggleFlashlight(true)
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = if (success) "Flashlight turned on." else "Camera flash unavailable.",
                actionTaken = "TORCH_ON"
            )
        }

        if (q.contains("turn off flashlight") || q.contains("flashlight off") || q.contains("torch off")) {
            val success = toggleFlashlight(false)
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = if (success) "Flashlight turned off." else "Flashlight already off.",
                actionTaken = "TORCH_OFF"
            )
        }

        // 3. YouTube Search
        val ytSearchMatch = Regex("(?:search|find)\\s+(?:on\\s+)?(?:youtube)\\s+(?:for\\s+)?(.*)").find(q)
            ?: Regex("youtube\\s+(?:search|pe)\\s+(.*)").find(q)

        if (ytSearchMatch != null) {
            val searchParam = ytSearchMatch.groupValues[1].trim()
            if (searchParam.isNotBlank()) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(searchParam))).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                val launched = safeStartActivity(intent)
                return CommandResult(
                    isHandledLocally = true,
                    feedbackMessage = if (launched) "Searching YouTube for: $searchParam" else "Unable to launch YouTube.",
                    actionTaken = "SEARCH_YOUTUBE"
                )
            }
        }

        // 4. Open YouTube
        if (q == "open youtube" || q == "launch youtube" || q == "youtube chalao" || q == "youtube kholo") {
            val launched = launchAppByPackage("com.google.android.youtube") ||
                    safeStartActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK })
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = if (launched) "Opening YouTube." else "YouTube application not found.",
                actionTaken = "OPEN_YOUTUBE"
            )
        }

        // 5. Open WhatsApp
        if (q == "open whatsapp" || q == "launch whatsapp" || q == "whatsapp kholo") {
            val launched = launchAppByPackage("com.whatsapp")
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = if (launched) "Opening WhatsApp." else "WhatsApp is not installed.",
                actionTaken = "OPEN_WHATSAPP"
            )
        }

        // 6. Open Camera
        if (q == "open camera" || q == "launch camera" || q == "camera chalu karo" || q == "camera kholo") {
            val intent = Intent("android.media.action.IMAGE_CAPTURE").apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
            val launched = safeStartActivity(intent)
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = if (launched) "Opening Camera." else "Camera unavailable.",
                actionTaken = "OPEN_CAMERA"
            )
        }

        // 7. Open Settings
        if (q == "open settings" || q == "phone settings" || q == "device settings") {
            val intent = Intent(Settings.ACTION_SETTINGS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
            val launched = safeStartActivity(intent)
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = if (launched) "Opening Settings." else "Could not open Settings.",
                actionTaken = "OPEN_SETTINGS"
            )
        }

        // 8. Open Chrome / Browser
        if (q == "open chrome" || q == "open browser" || q == "launch browser") {
            val launched = launchAppByPackage("com.android.chrome") ||
                    safeStartActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK })
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = if (launched) "Opening web browser." else "Browser unavailable.",
                actionTaken = "OPEN_BROWSER"
            )
        }

        // 9. Battery Level
        if (q.contains("battery") || q.contains("power level") || q.contains("charge")) {
            val batteryStatus: Intent? = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = if (batteryPct >= 0) "Battery is at $batteryPct%." else "Battery information unavailable.",
                actionTaken = "BATTERY_CHECK"
            )
        }

        // 10. Time and Date
        if (q.contains("what time") || q.contains("current time") || q.contains("samay kya hai") || q == "time") {
            val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = "The time is $time.",
                actionTaken = "TIME_CHECK"
            )
        }

        if (q.contains("what is the date") || q.contains("today's date") || q.contains("aaj ka date")) {
            val date = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault()).format(Date())
            return CommandResult(
                isHandledLocally = true,
                feedbackMessage = "Today is $date.",
                actionTaken = "DATE_CHECK"
            )
        }

        // 11. Generic App Opener: "open [app]" or "launch [app]"
        val openAppMatch = Regex("(?:open|launch)\\s+([a-zA-Z0-9\\s]+)").find(q)
        if (openAppMatch != null) {
            val targetAppName = openAppMatch.groupValues[1].trim()
            val launched = findAndLaunchAppByName(targetAppName)
            if (launched) {
                return CommandResult(
                    isHandledLocally = true,
                    feedbackMessage = "Executing package $targetAppName.",
                    actionTaken = "OPEN_APP_GENERIC"
                )
            }
        }

        return CommandResult(
            isHandledLocally = false,
            feedbackMessage = "",
            actionTaken = null
        )
    }

    private fun toggleFlashlight(on: Boolean): Boolean {
        return try {
            val cam = cameraManager ?: return false
            val cameraId = cam.cameraIdList.firstOrNull { id ->
                val chars = cam.getCameraCharacteristics(id)
                chars.get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            cam.setTorchMode(cameraId, on)
            isTorchOn = on
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed toggling flashlight", e)
            false
        }
    }

    private fun launchAppByPackage(packageName: String): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error launching package: $packageName", e)
            false
        }
    }

    private fun findAndLaunchAppByName(appNameQuery: String): Boolean {
        return try {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolvedApps = pm.queryIntentActivities(mainIntent, 0)
            val matchedApp = resolvedApps.firstOrNull {
                val label = it.loadLabel(pm).toString().lowercase()
                label.contains(appNameQuery) || appNameQuery.contains(label)
            }

            if (matchedApp != null) {
                val intent = pm.getLaunchIntentForPackage(matchedApp.activityInfo.packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (intent != null) {
                    context.startActivity(intent)
                    return true
                }
            }
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error querying apps for: $appNameQuery", e)
            false
        }
    }

    private fun safeStartActivity(intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start activity", e)
            false
        }
    }
}
