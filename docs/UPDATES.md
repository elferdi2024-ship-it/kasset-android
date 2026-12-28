# Application updates

KASSET builds check the latest public stable release of `elferdi2024-ship-it/kasset-android` (configured via `meloUpdateRepository` in `app/build.gradle.kts`) when the app opens or resumes, without blocking startup.

## Behavior

- Drafts and prereleases are excluded; versions are compared numerically.
- When a newer release is available, a dialog shows the version and release notes with **Later** (24-hour snooze) and **Update**.
- Manual checks via **Settings → Check for updates** bypass the 24-hour reminder delay.
- Downloads happen in-app via HTTPS from this repository, with progress and cancellation.
- Before offering **Install**, Android validates package ID (`party.kasset.app`), higher `versionCode`, matching release tag and matching RSA-4096 signing certificate.
- Accounts, settings, playlists and downloads are preserved across updates.

See [GitHub Releases](https://github.com/elferdi2024-ship-it/kasset-android/releases/latest) for the latest signed APKs.
