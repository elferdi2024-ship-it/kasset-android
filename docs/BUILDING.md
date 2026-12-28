# Build KASSET from source

Most users should install the signed APK from [GitHub Releases](https://github.com/elferdi2024-ship-it/kasset-android/releases/latest).

## Requirements

- JDK 21
- Android SDK Platform 37 and Build Tools 36.0.0 or newer
- Android NDK 27.0.12077973 and CMake 3.22.1
- Internet connection on the first build (CMake fetches Oboe and libusb pinned by SHA-256)

Native components include AutoMix's analyser/loop mixer (`native/analyzer`, `native/loopmix`) and bit-perfect USB output (`app/src/main/cpp`).

Firebase is omitted by default (do not commit `app/google-services.json`). Live listener telemetry is disabled by default (`meloStatsEndpoint` empty).

## Build and test

```sh
./gradlew :sharedUi:testDebugUnitTest :app:testPhoneDebugUnitTest :app:lintPhoneDebug
```

## Signed Release (CI)

Releases are assembled automatically on `main` by [`.github/workflows/build.yml`](../.github/workflows/build.yml) with ABI splits (`arm64-v8a`, `armeabi-v7a`, universal), `apksigner` verification and our GitHub Secrets keystore:

- `KASSET_KEYSTORE_BASE64`
- `KASSET_KEYSTORE_PASSWORD`
- `KASSET_KEY_ALIAS`
- `KASSET_KEY_PASSWORD`

To build a signed release locally on Windows:

```powershell
.\gradlew.bat :app:assemblePhoneRelease -PmeloAbiSplits -PmeloUpdateRepository=elferdi2024-ship-it/kasset-android
```

Never commit `.jks` keystores, passwords, or `google-services.json`.
