# Rhythm Garden 🥁

[![CI](https://github.com/euler2dot7/rhythm-garden/actions/workflows/ci.yml/badge.svg)](https://github.com/euler2dot7/rhythm-garden/actions/workflows/ci.yml)
[![Pages](https://github.com/euler2dot7/rhythm-garden/actions/workflows/pages.yml/badge.svg)](https://euler2dot7.github.io/rhythm-garden/)
[![Release](https://img.shields.io/github/v/release/euler2dot7/rhythm-garden)](https://github.com/euler2dot7/rhythm-garden/releases/latest)
[![License: GPL v3+](https://img.shields.io/badge/license-GPL--3.0--or--later-blue.svg)](LICENSE)

A rhythm game for children of about five: four painted wooden blocks, each one beat.

| Block  | Notes                | Said        |
|--------|----------------------|-------------|
| red    | one quarter note     | ta          |
| green  | two eighth notes     | ti-ti       |
| blue   | four sixteenth notes | tiri-tiri   |
| purple | quarter rest         | sh          |

Five screens, in the usual order for teaching rhythm (hear, recognise, write down, invent, perform):
**Learn**, **Listen**, **Echo** (rhythm dictation), **Create** and **Clap** (with the microphone).
Two speeds: turtle 50 beats per minute, rabbit 60.

**Play it in the browser:** https://euler2dot7.github.io/rhythm-garden/

| Learn | Listen | Echo | Create |
|---|---|---|---|
| ![Learn](docs/img/learn.png) | ![Listen](docs/img/listen.png) | ![Echo](docs/img/echo.png) | ![Create](docs/img/create.png) |

## Repository layout

| Folder | What |
|---|---|
| [`web/`](web/) | Browser version: one HTML file, no dependencies, works offline (open `web/index.html`). |
| [`android/`](android/) | Android app for phones, tablets and Android TV: no libraries, every sound synthesized. See its [README](android/README.md). |

Both versions have the same screens, levels and rules.

## Build

```sh
cd android
./gradlew assembleDebug    # app/build/outputs/apk/debug/app-debug.apk
```

Needs JDK 17 and the Android SDK 36. Every push to `main` deploys `web/` to GitHub Pages.

The microphone (Clap) works in the browser only from `https://` or `http://localhost`; sound is analysed on the
device and never stored or sent.

## Licence

[GPL-3.0-or-later](LICENSE).

## Releases

Pushing a tag `v*` (for example `git tag v1.1 && git push origin v1.1`) builds the signed APK on GitHub and
publishes it on the [Releases](../../releases) page. The signing key is kept in the repository secrets
(`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`), never in the code.
Raise `versionCode` and `versionName` in `android/app/build.gradle*` before each new release.
