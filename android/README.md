# Personal Voice Assistant for Android

A free, Bengali-first native Android starter app. It uses Android's installed speech-recognition service and built-in text-to-speech; no paid API key or subscription is required.

## Features
- Bengali voice input and spoken replies
- Opens YouTube, WhatsApp, Facebook, Instagram, Gmail, Maps and Calculator when installed
- Google search
- Opens the phone dialer with a number
- Opens WhatsApp/SMS/email composition screens where supported
- Saves, displays and clears local notes
- Speaks the current date and time

## Build an APK for free
The repository workflow **Build Android Assistant APK** runs on GitHub Actions after Android files change, or manually from the Actions tab using **Run workflow**. When successful, open that run and download the artifact named `personal-voice-assistant-debug-apk`.

## Install on Android
1. Download and extract the artifact ZIP.
2. Open `app-debug.apk` on the Android phone.
3. Allow installation from the browser or file manager if Android asks.
4. Open **Personal Voice Assistant** and allow microphone access.
5. Tap **কথা বলুন** and speak a command.

## Example commands
- YouTube খোলো
- WhatsApp খোলো
- Facebook খোলো
- Google Maps খোলো
- 017XXXXXXXX নম্বরে কল করো
- আজ কত তারিখ
- এখন কয়টা বাজে
- নোট লেখো বাজার করতে হবে
- নোট দেখাও
- গুগলে বাংলাদেশের আবহাওয়া খুঁজে দেখ

## Important Android limits
- Calling opens the dialer; it does not place a call automatically.
- WhatsApp, SMS and email are opened as drafts or app screens. The user must review and tap Send.
- Speech recognition depends on an installed Android speech service and may require internet.
- This app does not run an always-listening wake word in the background.
- This is a debug APK for personal testing, not a Play Store release.
