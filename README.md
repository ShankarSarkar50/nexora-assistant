# Personal Voice Assistant — Free PWA

This repository contains a voice-first installable web app for Android using GitHub Pages.

## Install on Android
1. Open the published GitHub Pages URL in Google Chrome.
2. Tap Chrome menu (three dots) > Install app or Add to Home screen.
3. Confirm. Launch it from the new home-screen icon.

## First version
- Bengali voice input using browser SpeechRecognition where supported.
- Spoken responses using browser Text-to-Speech where available.
- Opens YouTube, WhatsApp, Gmail, Maps and Calendar.
- Google web search.
- Starts phone dialer and SMS composer using Android links.
- App shell can cache for offline loading.

## Important limits
- No paid account, API key or subscription is needed for this first version.
- Speech recognition may use the browser's online service and may not work offline.
- This is not yet a general-purpose AI reasoning agent; it executes a small set of explicit commands.
- A webpage cannot freely control every Android app, read all notifications, or listen in the background. Those require native Android capabilities and explicit permissions.
- Never put private API keys in this public repository.

## Hosting
Enable GitHub Pages:
Repository Settings > Pages > Build and deployment > Deploy from a branch > main > /(root) > Save.

Expected URL:
https://shankarsarkar50.github.io/nexora-assistant/
