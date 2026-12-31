# Neon City: After Hours

**TTE Interactive · Free browser game · Mobile-friendly · Offline-ready PWA**

A neon-styled 2D top-down action-survival game. The project uses HTML5 Canvas and vanilla JavaScript; it does not require a paid engine, external game assets, a login, or a runtime server.

## Play it

- **GitHub preview:** open [index.html](./index.html) and use GitHub's **Raw** view only for source—not gameplay. GitHub does not execute HTML in the code viewer.
- **Run locally:** download this folder (or the repository ZIP), extract it, and open `index.html` in a modern browser. The core game runs directly from the file.
- **Install on Android:** host the folder on HTTPS (GitHub Pages works after the workflow is enabled), open the game URL in Chrome, then choose **Install app** / **Add to Home screen**. The install prompt is browser-dependent.
- **Offline:** after the hosted game has loaded once and the service worker has cached its files, it is designed to launch offline.

## Controls

| Action | Desktop | Touch |
|---|---|---|
| Move | WASD / arrow keys | Left virtual joystick |
| Fire | Mouse click or Space | FIRE button |
| Dash | Shift | DASH button |

## Current gameplay

- Neon city map with camera follow and glowing visual effects
- Multiple enemy types, progressively harder sectors and a Warden boss fight every fifth sector
- Auto-targeting when not aiming with the mouse
- Shooting, health, dash, XP, credits, level-ups and energy drops
- Responsive touch controls for phones
- PWA manifest, app icon and service-worker cache for offline launch
- Best-kill score saved locally in the browser when storage is available

## Deploy with GitHub Pages

The repository includes `.github/workflows/deploy-neon-city.yml`. Merge this branch into the repository's default branch, then in **Settings → Pages** choose **GitHub Actions** as the build/deployment source. The workflow uploads `games/neon-city` as the Pages site. You can also run it manually from **Actions** after the workflow exists on the default branch.

## Project status / honest scope

This is a **2D browser game**, not a realistic 3D game and not an APK. It has not yet been verified through a full browser/device QA pass. Before calling it release-ready, test desktop keyboard/mouse, Android touch controls, offline launch, screen rotations, and performance on the target phone. An APK would require a separate Android wrapper/build step.
