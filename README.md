# Yasmin AI — Android AI Voice Assistant (Kotlin + Jetpack Compose + Gemini)

Hindi / Hinglish / English voice assistant with a futuristic Jarvis-style UI.

## Features
- Gemini-powered chat with conversation context (last 30 messages are sent each time)
- Voice input (Android SpeechRecognizer) and voice output (TextToSpeech, female-preferred voice, speed/pitch/voice picker)
- Animated holographic female avatar + live voice waveform + floating mic button
- "Open app", "YouTube search / play music", "Back/Home/Recents/Notifications" — **always after you tap Allow**
- App launcher grid, conversation history (stored on device), permission manager, settings dashboard
- Coding help with copyable code blocks
- API key stored encrypted on device (EncryptedSharedPreferences)

## Privacy rules built into the app
- Yasmin never acts silently: each action shows an Allow / No dialog.
- The Accessibility Service has `canRetrieveWindowContent=false` and ignores every event -> it cannot read your screen, passwords or OTPs.
  It only exposes 4 global actions (Back, Home, Recents, Notifications), and only if you enabled both the system service and the in-app consent switch.
- The system prompt forbids asking for passwords/OTPs.

## Gemini API setup
1. Open https://aistudio.google.com/apikey and create an API key (free tier available).
2. App -> **Settings** -> paste the key -> **Save** -> **Test**.
3. Model defaults to `gemini-flash-latest`. Tap **Models** to list the models your key can use and pick one.

## Build option A — Android Studio (PC)
File -> Open -> select this folder -> let Gradle sync -> Run. (JDK 17, Android SDK 34.)

## Build option B — Termux (on the phone)
```
pkg install -y unzip
termux-setup-storage                      # allow storage once
cd ~ && unzip ~/storage/downloads/YasminAI.zip && cd YasminAI
bash termux-setup.sh                      # one time, downloads ~1 GB
bash build.sh                             # builds app-debug.apk, copies to Downloads
```
Install: open Downloads/YasminAI.apk in a file manager (allow "install unknown apps").
Needs ~3 GB free RAM/storage; first build takes 10-25 min. If it is killed (out of memory), close other apps and re-run.

## Build option C — GitHub Actions (no PC, no Termux build)
Push this folder to a GitHub repo -> Actions tab -> "Build APK" -> Run workflow -> download the `YasminAI-debug-apk` artifact.

## Using it
- Tap the mic (bottom right), speak, Yasmin answers (and speaks).
- Try: "YouTube par Arijit Singh ke gaane chalao", "WhatsApp kholo", "Kotlin me list sort kaise karte hain?"
- For Back/Home actions: Access tab -> enable Accessibility Service in Android settings (on Android 13+ sideloaded apps may need
  App info -> ⋮ -> "Allow restricted settings" first), then switch ON "Screen actions allow".

## Notes
- Female voice depends on the phone's TTS engine. Use Settings -> Voice chuno, or install more voices from the TTS settings.
- Hindi speech recognition needs Google Speech Services and internet.
