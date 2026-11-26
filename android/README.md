# Rhythm Garden (Android)

A rhythm game for children of about five, for phones, tablets and Android TV.
The child learns four beats, each shown as a painted wooden block:

| Block  | Notes                | Said        |
|--------|----------------------|-------------|
| red    | one quarter note     | ta          |
| green  | two eighth notes     | ti-ti       |
| blue   | four sixteenth notes | tiri-tiri   |
| purple | quarter rest         | sh          |

A browser version with the same screens is in `../web`.

Five screens, following the usual order for teaching rhythm (hear, recognise,
write down, invent, perform):

- **Learn**: tap a block, hear it.
- **Listen**: hear a rhythm, pick its picture.
- **Echo**: hear a hidden rhythm and rebuild it from memory with blocks
  (rhythm dictation). Wrong blocks are taken away and right ones stay, so
  every attempt gets closer. Starts at two beats, grows to four.
- **Create**: build a rhythm, or clap one in.
- **Clap**: clap the rhythm shown; the app shows what it heard.

Free software under the GNU General Public License, version 3 or (at your
option) any later version (see `../LICENSE`). No ads, no tracking, no network
access. The only permission is the microphone, asked for when a
clapping feature is first used; sound is analysed on the device and never
stored.

## Build

Requires JDK 17 or newer and the Android SDK (platform 36).

    ./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
    ./gradlew assembleRelease    # minified, unsigned, about 45 KB

The app has **no library dependencies**: no AndroidX, no Kotlin runtime, only
the Android SDK. The Android Gradle plugin is the single build-time
dependency. There are no image or sound files either: graphics are drawn in
code or are small vector XML, and every sound is synthesized.

Minimum Android version: 6.0 (API 23).

## Architecture

Dependencies point inwards only: `ui`, `audio`, `data` → `presentation` →
`domain`. Nothing in `domain` or `presentation` imports an Android class.

    org.rhythmgarden
    ├── domain            pure Java, the rules
    │   ├── model         Beat, Rhythm, Tempo
    │   ├── game          QuizGame, EchoGame, ClapGame, Composition, Scoreboard, RhythmGenerator
    │   ├── hearing       OnsetDetector (what is a clap), ClapTranscriber (claps → rhythm)
    │   └── port          interfaces the rules need from outside:
    │                     RhythmPlayer, ClapRecorder, SoundEffects, ProgressStore,
    │                     Scheduler, MicAccess
    ├── presentation      one presenter per screen (MVP); each declares the View
    │                     interface it talks to
    ├── audio             implements the sound ports: WoodSynth, AudioTrack player,
    │                     microphone recorder
    ├── data              implements ProgressStore with SharedPreferences
    ├── ui                MainActivity, screens (implement the presenters' View
    │   ├── screen        interfaces), custom widgets, drawing
    │   ├── widget
    │   └── draw
    ├── dsp               Biquad filter, shared by synthesis and clap detection
    └── app               App + AppContainer: the composition root, the only place
                          that chooses a concrete class for each interface

Where to make common changes:

- **A new kind of beat**: add a value to `Beat`, a sound in `WoodSynth.block`,
  a picture in `BeatArts`, a colour in `Palette` and a syllable in `BeatNames`.
- **Different sounds**: `audio/WoodSynth.java` only.
- **Clap sensitivity**: constants at the top of `domain/hearing/OnsetDetector.java`;
  timing tolerance in `ClapTranscriber.EARLY_SECONDS`.
- **Game difficulty**: `QuizLevel`, `EchoLevel`, `ClapLevel`, and the `STREAK_TO_PROMOTE` constants.
- **A new screen**: a game class in `domain/game`, a presenter, a screen, and one
  `case` in `MainActivity.createScreen` plus a line in `AppContainer`.
- **Translations**: add `res/values-xx/strings.xml`.

## Devices

- **Phones and tablets**: touch; layouts adapt to portrait and landscape.
- **Android TV**: listed in the TV launcher, fully usable with the remote
  (D-pad and OK). Back must be pressed twice to leave, so a child does not
  exit by accident. Clapping features appear when the audio system reports a
  sound input, even if the TV does not declare the "microphone" feature;
  devices with no input at all do not show them.

## Testing status

Exercised on Android 14 emulators: phone (portrait and landscape), a
tablet-sized display, and Android TV with remote keys only, using the
minified release build on TV, and on a real Mi TV (Android 10) where the
microphone was confirmed to deliver sound to the app. Clap recognition was
checked off-device with synthetic claps; scoring of real clapping by a child
has not been observed yet. There are no automated tests in the repository yet.

## Licence

Copyright (C) 2026 Rhythm Garden contributors

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, either version 3 of the License, or (at your option) any later
version.

This program is distributed in the hope that it will be useful, but WITHOUT
ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
FOR A PARTICULAR PURPOSE. See the GNU General Public License in `../LICENSE` for
more details.

SPDX-License-Identifier: GPL-3.0-or-later
