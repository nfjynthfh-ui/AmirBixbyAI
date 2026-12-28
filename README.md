# AmirBixbyAI

An Android voice-assistant project designed around a Persian-first ChatGPT brain and an explicit, privacy-aware Android action layer.

## Current status

**Bootstrap / foundation stage.** This repository currently contains the Android app shell, foreground-service foundation, and build workflow. It is not yet a complete always-listening assistant and does not include a production wake-word model, ChatGPT backend, floating overlay, or Rubika call controls.

## Core product rules

- The wake phrase must be at the **beginning** of a spoken request: Bixby, ... / بیکس‌بی ... .
- Without the wake phrase, the assistant must remain silent and take no action.
- Responses should be in Persian even when the request is spoken in English.
- A visible foreground notification and an in-app on/off switch are required for background microphone operation.
- While the phone is locked, the assistant is limited to a wake acknowledgement. No personal data or device actions are allowed until the user unlocks the phone.
- Sensitive actions must use Android permission prompts and confirmation UI.
- No API secret may be embedded in the APK. A secure backend is required for model access.

## Build

Open this repository in Android Studio (recent stable version), allow Gradle sync, then run the app configuration on an Android device.

The GitHub Actions workflow builds a debug APK and stores it as a workflow artifact when the Android project is buildable.

## Planned milestones

1. Android project foundation and permission UX.
2. Reliable offline wake-word detection for Persian/English wake phrase.
3. Wake phrase parser that only accepts the phrase at the start of speech.
4. Secure ChatGPT backend and structured tool/action protocol.
5. Explicitly permissioned Android actions.
6. Floating overlay and cross-app experience, subject to Android restrictions.
7. Accessibility/notification integrations only when explicitly enabled by the user.
8. Device testing, battery optimization, and signed release process.

## Privacy and platform limits

Android may restrict microphone foreground services, background startup, overlays, and access to other apps. Always-on operation cannot be guaranteed on every device or after force-stop/reboot. Controlling the microphone inside a third-party voice call app such as Rubika is not guaranteed; it depends on supported app controls or user-authorized UI automation.

## License

No license has been selected yet. All rights reserved by the repository owner unless a license is added.
