# Instagram Growth AI — Android starter

A premium dark-themed Android app built with Kotlin + Jetpack Compose.

## Features in this starter
- Content idea generator for several niches
- Hook and caption generator in Hindi/Hinglish or English
- Manual reel metrics and estimated engagement rate
- Hindi text-based creator assistant

## Important limitations
This is a starter app, not a connected AI service. The idea/hook/assistant responses are local rule-based examples. It does not log into Instagram, import analytics, guarantee virality, or include actual voice input/output. No API keys are required.

## Build an installable APK from your Android phone
1. Open this repository on GitHub.
2. Go to **Actions** and open **Build Android APK**.
3. If GitHub asks, enable Actions for the repository.
4. Run the workflow using **Run workflow**.
5. Wait until the run finishes successfully (green check).
6. Open that run, scroll to **Artifacts**, and download **InstagramGrowthAI-debug-apk**.
7. Extract the ZIP on your phone and tap the APK. If Android asks, allow your browser/file manager to install unknown apps for this install, then install it.

If the build fails, open the workflow log and check the first Gradle error. This repository has not been device-tested yet; a successful CI build is needed before calling the APK build verified.
