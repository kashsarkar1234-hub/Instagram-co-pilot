# ScreenPilot AI — Android prototype

A permission-based Android copilot starter project. It can read text exposed by the active app's Android accessibility tree and perform explicitly submitted actions.

## Included
- Dark, mobile-first Android UI
- Voice dictation via Android speech recognition, when available
- Read accessible text from the active screen
- Tap a visible text label, tap screen coordinates, swipe, scroll up/down, enter text into a focused field, Back/Home, and launch an installed app by name
- Android Accessibility Service permission is granted manually by the user
- GitHub Actions workflow builds a debug APK and uploads it as an artifact

## Important limits
This is **not yet a full autonomous AI vision agent**. There is no connected LLM, cloud backend, image-understanding model, or universal app automation. The screen inspection reads accessible UI text; image-only content and apps that restrict accessibility may not be understood. Commands use a small local parser. Review commands before running them.

## Build
Open this folder in Android Studio (Giraffe or newer) or run:
```bash
gradle assembleDebug
```
The APK output is `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions
Open the repository Actions tab and run **Build ScreenPilot Android APK**. On success, download the `screenpilot-debug-apk` artifact ZIP and extract the APK.

## First launch
1. Install the debug APK.
2. Open ScreenPilot AI.
3. Tap **Enable Accessibility permission** and enable ScreenPilot AI in Android Settings.
4. Open the app you want to operate.
5. Return to ScreenPilot, enter an instruction and press Run. For example: `scan screen`, `tap Search`, `type hello`, `scroll down`, `back`.
6. For voice, tap **Speak instruction**, review the recognized phrase, then run it.

Accessibility permission is powerful. Only enable it for software you trust. ScreenPilot does not silently enable this permission.
