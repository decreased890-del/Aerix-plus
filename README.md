# Aerix Plus

Aerix Plus is a branded Android build of [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher), a Minecraft: Java Edition launcher for Android. The MojoLauncher source and its pinned native-source dependencies are included in this repository; opening the installed app launches the native launcher UI (not a web page).

## Branding

- Android application ID (release and debug builds): `as.aerixplus.net`
- App name: **Aerix Plus**
- App icon and store artwork: `branding/aerix-plus-logo.webp`
- MojoLauncher source revision: [`39baabb80d1c57ef0a45caec62a09c1292e0da16`](https://github.com/MojoLauncher/MojoLauncher/commit/39baabb80d1c57ef0a45caec62a09c1292e0da16)

The original MojoLauncher README is retained in [UPSTREAM_MOJO_README.md](UPSTREAM_MOJO_README.md) (and its Russian edition in [UPSTREAM_MOJO_README_RU.md](UPSTREAM_MOJO_README_RU.md)). The upstream LGPL-3.0 license and third-party notices are retained with the source. This project does **not** include Minecraft game files or a Java runtime; the launcher downloads the components it needs, and a Minecraft account/game license is required to play.

## Design build (landscape)

`prototype/` holds the complete AERIX launcher redesign as a dependency-free, interactive
landscape prototype — all 36 screens from the design set plus settings sub-pages, dialogs and
flows, built on the same dark-graphite / cream token set the Android resources use.

```sh
cd prototype && python3 -m http.server 3000
```

Open `http://localhost:3000`, press **I** for the screen index, and **← / →** to step through the
set. See [prototype/README.md](prototype/README.md) for the screen map, tokens and the mapping onto
the existing Java fragments and preference screens.

## Build the APK

Use JDK 17, Android SDK Platform 36, and Android NDK `29.0.14206865` (the Android Gradle Plugin can install the SDK/NDK components when accepted in your environment). From the repository root:

```sh
./gradlew :app_mojo:assembleFullDebug
```

The installable debug APK is created at:

```text
app_mojo/build/outputs/apk/full/debug/app_mojo-full-debug.apk
```

The debug APK is signed with Android's development key. For a public release, build the `fullRelease` variant and sign it with a private release key that you control; no upstream signing keys are included in this repository. A GitHub Actions workflow builds both full-runtime and no-runtime debug APK artifacts.

To build without the bundled runtime support, use `./gradlew :app_mojo:assembleNoruntimeDebug`.
