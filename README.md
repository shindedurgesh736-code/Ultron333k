# ULTRON AI – Advanced Android AI Assistant

ULTRON AI is a high-performance Android AI assistant powered by Google Gemini, built using Kotlin and Jetpack Compose. It features a futuristic cybernetic interface with an animated arc reactor core, multilingual support (English, Hindi, and Hinglish), voice synthesis, local device control commands, live screen understanding via MediaProjection, and offline capabilities.

---

## ⚡ Core Features

1. **Gemini AI Brain Integration**
   - Direct integration with Google Gemini (`gemini-2.0-flash`, `gemini-1.5-flash`, `gemini-1.5-pro`, `gemini-2.5-flash`).
   - Hardware-backed local key encryption via **Android Keystore (AES-256-GCM)**.
   - Dedicated Settings screen: **Settings → Gemini AI Brain**.
   - Attach, view, hide, test latency, validate, and purge API keys anytime.
   - Optional custom backend proxy URL for enterprise or production gateways.
   - Robust error handling for HTTP 400, 401, 403, 429, and 503.

2. **Futuristic Cybernetic Design**
   - Pure black background with neon crimson and red lighting.
   - Interactive animated 3D AI Reactor Core (segmented rotating metallic rings, pulsating core glow, particle sparks, and sound-wave reactive bars).
   - Glassmorphic translucent surfaces and smooth transitions.

3. **Multilingual Voice & Chat**
   - Natural support for **English**, **Hindi (हिंदी)**, and **Hinglish** with automatic language detection.
   - Deep male voice synthesis configured via Android TextToSpeech.
   - Speech-to-text voice directives and hands-free chat.
   - Code formatting with syntax highlighting, language badges, and one-tap copy.
   - Context-aware conversation history stored in Room SQLite.

4. **Voice & Device Commands**
   - App launcher: "Open YouTube", "Open WhatsApp", "Open Camera", "Open Settings", "Open Chrome".
   - Search: "Search YouTube for [topic]".
   - Hardware controls: "Turn on flashlight", "Turn off flashlight", "Battery level", "Current time".
   - Audio controls: "Stop talking", "Mute", "Unmute".

5. **Screen Sense (Live Screen Understanding)**
   - MediaProjection integration with explicit user consent.
   - Captures screen frames on demand and sends them to Gemini for visual analysis.

6. **Offline Mode**
   - Functions immediately upon install without requiring an API key.
   - Local chat storage and offline directives.
   - Offline device control and flashlight toggle.
   - Local task and reminder manager backed by Room.
   - Clear visual indicators distinguishing Online (Gemini) vs. Offline capabilities.

---

## 🔑 Gemini API Setup Guide

Users can attach their own Gemini API key **after installing the APK**:

1. Launch **ULTRON AI**.
2. On first launch, select **Connect Gemini API Key** (or tap the **Settings** gear icon in the top right corner).
3. Navigate to **Settings → Gemini AI Brain**.
4. Paste your Google Gemini API key (starts with `AIzaSy...`). You can obtain a free key from [Google AI Studio](https://aistudio.google.com/).
5. Tap **Save & Connect**.
6. Tap **Test Ping** to verify connectivity and view round-trip latency.
7. Your key is encrypted into device hardware using Android Keystore and never leaves your phone.

---

## 🛠️ Building the APK

### Prerequisites
- JDK 17
- Android SDK (API 34+)

### Build Debug APK
```bash
./gradlew assembleDebug
```
The generated APK will be at:
`app/build/outputs/apk/debug/app-debug.apk`

### Build Release APK
```bash
./gradlew assembleRelease
```
The generated APK will be at:
`app/build/outputs/apk/release/app-release-unsigned.apk`

---

## 🚀 GitHub Actions CI/CD

This repository includes an automated GitHub Actions workflow (`.github/workflows/build-apk.yml`). Whenever code is pushed to `main` or a pull request is created:
1. The workflow checks out the repository.
2. It sets up JDK 17.
3. It builds both the Debug and Release APKs.
4. It uploads the APKs as artifacts available for download under the GitHub Actions run summary.
