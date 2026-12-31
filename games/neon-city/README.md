# Neon City: After Hours — 3D Survival Shooter

**TTE Interactive · Three.js WebGL · Android WebView wrapper · Mobile controls**

A lightweight, procedural 3D arena-survival shooter. The scene is built from geometry at runtime (neon city blocks, roads, combat rig, drones, projectiles and pickups) so the repo does not need large binary art packs. The browser preview loads Three.js from jsDelivr and needs internet. The Android build downloads Three.js during CI and bundles it inside the APK, so gameplay itself can run offline.

## Gameplay
- Third-person follow camera and a real WebGL 3D scene
- Touch joystick, FIRE and DASH controls; keyboard WASD/arrows and Space on desktop
- Auto-target combat, enemy projectiles, elites, boss-style enemies, XP and upgrades
- Health pickups, credits, increasing difficulty and saved best run where browser storage is available
- Mobile rendering capped at 1.35× device pixel ratio and no real-time shadow maps to help mid-range phones

## Run
Open `index.html` from a local web server or host this folder on HTTPS. For Android, build the project in `android/` using the GitHub Actions workflow. The APK wrapper requires internet access to download the Three.js module at launch. This build is not offline-first while the engine is hosted remotely.

## Controls
- **Move:** left on-screen joystick, or WASD / arrow keys
- **Fire:** hold FIRE, or Space
- **Dash:** DASH button, or Shift
- **Upgrade:** choose one of the three upgrades after a level-up / boss reward

## Build / testing status
GitHub Actions builds the Android debug APK. A successful Gradle build verifies packaging, not real-device frame rate or full gameplay. Test on the target Android phone and keep the device in landscape for the intended layout. This is a stylized low-poly 3D arcade game, not photorealistic AAA graphics.
