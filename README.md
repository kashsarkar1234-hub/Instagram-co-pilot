# Instagram Growth AI — Android starter

A premium dark-themed Android app built with Kotlin + Jetpack Compose.

## Current prototype status

- Creator idea/hook/caption screens and manual reel metrics are present in the starter UI.
- The current source still uses Pollinations endpoints for some text/image features and includes a Pollinations-based photo-edit attempt. It is **not yet** the requested no-third-party-hosted-inference architecture.
- Offline image generation, Hindi speech recognition and Hindi speech synthesis are **not implemented or verified** yet.
- Do not assume an APK build or feature is working until CI succeeds and it is tested on a physical Android device.

## Target architecture

See [ARCHITECTURE.md](ARCHITECTURE.md) for the planned hybrid design:
- optional on-device image model packs;
- realistic image generation and uploaded-photo editing on an owner-controlled GPU server;
- offline Hindi voice and owner-server Hindi voice;
- no third-party hosted inference APIs;
- hardware, storage, privacy, licensing and verification requirements.

## Build an installable APK from your Android phone

1. Open this repository on GitHub.
2. Go to **Actions** and open **Build Android APK**.
3. If GitHub asks, enable Actions for the repository.
4. Run the workflow using **Run workflow**.
5. Wait until the run finishes successfully (green check).
6. Open that run, scroll to **Artifacts**, and download **InstagramGrowthAI-debug-apk**.
7. Extract the ZIP on your phone and tap the APK. If Android asks, allow your browser/file manager to install unknown apps for this install, then install it.

A successful CI build verifies compilation only; it does not prove model inference, photo editing or voice features work. Those require model/runtime setup and device testing.
