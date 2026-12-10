# VERZU VOICE

Android voice-effects prototype built with Kotlin and Jetpack Compose.

## Current scope
- Voice-effects interface with preset selection and pitch/tone controls.
- Microphone permission and an in-app microphone monitor/test path.
- Project structure prepared for a native low-latency DSP engine.

## Important Android limitation
A normal third-party Android app cannot globally replace the microphone signal used by SIM calls, WhatsApp, or Telegram on an unrooted device. This project does not claim to bypass that restriction. The first milestone is an effects engine and in-app voice testing; support for external call apps would require a supported system/OEM or app-specific integration.

## Build
Open the project in Android Studio and run the `app` configuration. The GitHub Actions workflow builds the debug APK.

## Requirements
- Android 7.0 (API 24) or newer
- Android Studio with Android Gradle Plugin support
