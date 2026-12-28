# Contributing to KASSET

Thanks for helping improve **KASSET**.

See [docs/BUILDING.md](docs/BUILDING.md) for Android SDK requirements and build instructions.

## Ways to help

- Report bugs with clear steps to reproduce.
- Test KASSET on different Android devices and versions.
- Improve playback, offline storage, library sync, performance or UI.
- Improve translations (`values-fr`, `values-de`, `values-es`, `values-it`, `values-pt-rBR`).
- Write or document add-ons using the [add-on developer guide](docs/ADDONS.md).

## Before opening an issue

Include:

- the KASSET version or commit;
- your Android version and device model;
- whether you installed a GitHub release, a CI artifact or your own build;
- steps to reproduce;
- relevant `adb logcat` output with **tokens, usernames and email addresses removed**.

## Pull requests

1. Keep the change focused and explain why it is needed.
2. Run `./gradlew :sharedUi:testDebugUnitTest :app:testPhoneDebugUnitTest :app:lintPhoneDebug`.
3. For audio changes, verify decoded audio after seeks and across track transitions.
4. Keep every translation resource in sync with `res/values/` so `TranslationsTest` passes.
5. Keep existing copyright and license headers intact per GPL-3.0.

## What will not be accepted

- Anything that bypasses service restrictions, shares accounts or leaks credentials/tokens.
- Committed signing keys, `google-services.json`, or personal account data.
