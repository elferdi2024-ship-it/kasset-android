# KASSET for Android (Native)

**KASSET — Play Your Side** native Android music player, built as a rebranded **GPL-3.0** fork of **[Melo v1.6.0](https://github.com/aarush-io/melo/releases/tag/v1.6.0)** (Kotlin, Jetpack Compose, Media3 / ExoPlayer, InnerTubeX, NewPipeResolver, BotGuard PoToken WebView, bit-perfect USB audio).

- **Web / PWA (iOS, Desktop & Browser)**: https://kasset.party
- **Android Native APK Releases**: https://github.com/elferdi2024-ship-it/kasset-android/releases/latest
- **Package ID**: `party.kasset.app`

## Key Capabilities (Native, No Web Proxy Limits)
- Direct native YouTube Music streaming & full offline downloads (no 1 MB browser CDN cap)
- Spotify library & playlist sync
- Add-ons (Muzo lossless, JioSaavn, custom Melo-compatible add-ons)
- Podcasts & LibriVox audiobooks
- Word-by-word synced lyrics & translation
- 10-band ISO graphic equalizer & USB bit-perfect output
- Together live listening rooms (NTP-synced WebSockets)
- Listening stats, Liquid Glass looks & in-app updates

## License & Attribution
This repository is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).

KASSET for Android is derived from **Melo** (`v1.6.0`), Copyright (C) 2026 **Melo Project** (`https://github.com/aarush-io/melo`). All original copyright notices and license terms are preserved.

### Changes from upstream `aarush-io/melo` `v1.6.0`
- Rebranded application name (`KASSET`), launcher icons (`mipmap-*/ic_launcher_foreground.png`), and launcher background (`#FF0A0B0F`).
- Changed `applicationId` to `party.kasset.app`, `versionCode` to `23`, `versionName` to `1.7.0`.
- Pointed `meloUpdateRepository` to `elferdi2024-ship-it/kasset-android`.
- Disabled upstream presence telemetry (`meloStatsEndpoint` set to `""`).
- Updated GitHub Actions workflow to publish `KASSET-native-v1.7.0.apk` directly to GitHub Releases.
