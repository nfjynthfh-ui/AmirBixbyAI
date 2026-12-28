# AmirBixbyAI — rebuild-v1

A Persian-first Android assistant project. The previous prototype remains on `main`; active reconstruction happens on the isolated `rebuild-v1` branch so the old baseline is preserved.

## Product contract

- The wake phrase must be at the very beginning: `Bixby, ...` or `بیکس‌بی ...`.
- Without the wake phrase, do not respond and do not execute actions.
- Spoken English or Persian requests receive Persian responses.
- When locked, allow only the wake acknowledgement; block answers, personal data, and all device actions.
- Background microphone use must be explicit, visible, user-toggleable, and permission-gated.
- Never embed API keys or other secrets in the APK. Online model access requires a secure backend and age-appropriate account authorization.
- Third-party call controls (including Rubika mute) are best-effort only where Android and the app expose a supported control path.

## Rebuild milestones

1. **Core rules and tests:** wake phrase prefix parser, lock-state action gate, battery alert policy.
2. **Android service foundation:** explicit on/off, notification, correct foreground-service type and lifecycle.
3. **Wake-word engine:** offline, low-power Persian/English wake phrase detection; test false accepts and missed detections.
4. **Speech pipeline:** speech-to-text, language normalization, Persian text-to-speech.
5. **Secure online brain:** backend authentication, request limits, structured tool calls, no client secrets.
6. **Action bridge:** flashlight, volume, app launch, permitted intents, and confirmation for sensitive actions.
7. **Overlay and integrations:** optional overlay, Accessibility/notification integrations only with explicit consent.
8. **Device validation:** Android 16/OEM battery restrictions, lock-screen privacy, reconnect/reboot behavior, battery use.
9. **Release:** signed release build, reproducible CI, installation and regression tests.

## Current verified scope

The rebuild branch currently contains pure Kotlin unit-testable rules for wake phrase position, locked-device privacy, and the 90% charging alert policy. The Android app currently hosts the battery-alert foreground service. It does **not** yet contain continuous wake-word detection, a ChatGPT backend, the overlay, or Rubika call controls. A successful compile is not proof of device-level behavior.

## Build

CI runs unit tests first and then assembles a debug APK. Installable builds are development artifacts until they pass real-device testing. Do not treat a debug APK as a finished release.

## Platform and privacy limits

Android may restrict microphone foreground services, background startup, overlays, and third-party app automation. Force-stop, reboot, OEM power management, and app-specific protections can affect availability. The assistant must never bypass the phone lock or silently access private data.
