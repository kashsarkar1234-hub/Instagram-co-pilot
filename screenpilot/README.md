# ScreenPilot AI — Android prototype

This is a native Android starter app for permission-based device assistance.

## Current prototype scope
- Android Accessibility Service setup screen.
- Basic coordinate commands: `tap X Y`, `swipe X1 Y1 X2 Y2`, `back`, `home`.
- User must explicitly enable the service in Android Settings.

## Not implemented yet
- AI model / vision endpoint that interprets natural-language instructions.
- Screen-image capture and sending to a vision model.
- Reliable app-specific workflows, voice input, action confirmation loop, and recovery.
- Production hardening and device testing.

Do not treat this prototype as a complete AI agent. Coordinate actions are low-level and depend on screen size and current UI.

## Build debug APK
Open this folder in Android Studio (JDK 17, Android SDK 35), sync Gradle, then run **Build > Build APK(s)**. The APK should appear under `app/build/outputs/apk/debug/`.

You can also use the repository workflow at `.github/workflows/screenpilot-apk.yml` to build an APK artifact on GitHub Actions.
