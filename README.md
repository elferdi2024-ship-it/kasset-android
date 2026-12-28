<div align="center">

<img src="docs/assets/img/readme/kasset-banner.png" width="100%" alt="KASSET — Play Your Side · Native Hi-Fi Music Player for Android" />

### Play Your Side.

A native Hi-Fi YouTube Music & Spotify client for Android with offline vault, synced lyrics, AutoMix, bit-perfect USB DAC output and four complete looks.

On the web or iOS? Use [**KASSET Web / PWA**](https://kasset.party) directly from any browser.

[![Latest release](https://img.shields.io/github/v/release/elferdi2024-ship-it/kasset-android?style=for-the-badge&label=release&color=6BF248&labelColor=0B0B0C)](https://github.com/elferdi2024-ship-it/kasset-android/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/elferdi2024-ship-it/kasset-android/total?style=for-the-badge&label=downloads&color=6BF248&labelColor=0B0B0C)](https://github.com/elferdi2024-ship-it/kasset-android/releases)
[![Web PWA](https://img.shields.io/badge/web%20%2F%20pwa-kasset.party-6BF248?style=for-the-badge&labelColor=0B0B0C)](https://kasset.party)
[![License](https://img.shields.io/badge/license-GPL--3.0-6BF248?style=for-the-badge&labelColor=0B0B0C)](LICENSE)

[**Web / PWA**](https://kasset.party) · [**How it works**](#how-it-works) · [**Download**](#download) · [**Features**](#features) · [**Build & Contribute**](#build-and-contribute) · [**Legal**](#disclaimer-and-legal)

</div>

> [!IMPORTANT]
> **KASSET** is an independent open-source project (`party.kasset.app`). It is not affiliated with, endorsed by or connected to Spotify, YouTube or Google.

---

## How it works

**KASSET** plays from YouTube Music first—signed in or not—and lets you bring your local files and compatible lossless add-ons. Connect your Spotify account to bring your saved songs, albums, artists, playlists and recommendations: when you play a Spotify track, KASSET matches and plays it from YouTube Music seamlessly.

| | YouTube Music | Spotify |
| --- | --- | --- |
| Playback and streams | ✅ Every song | — Matched to YouTube Music |
| Search | ✅ | ✅ |
| Library and playlists | ✅ | ✅ |
| Recommendations and mixes | ✅ | ✅ |
| Account needed | Optional | Optional, for your library |

---

## Download

<div align="center">

[<img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" alt="Get it on GitHub" height="80" />](https://github.com/elferdi2024-ship-it/kasset-android/releases/latest)
[<img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80" />](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/elferdi2024-ship-it/kasset-android)

</div>

<p align="center">On desktop, tablet or iPhone? Open <a href="https://kasset.party"><strong>kasset.party</strong></a> and install the Web / PWA app.</p>

<details>
<summary>Which APK should I pick, and how to install?</summary>

KASSET runs on **Android 8.0 and later**. Every [release](https://github.com/elferdi2024-ship-it/kasset-android/releases/latest) is signed with our persistent RSA-4096 release key and ships three APKs:

| File | For |
| --- | --- |
| `KASSET-native-vX.Y.Z-arm64-v8a.apk` | Most modern Android phones (64-bit ARM). Recommended first choice. |
| `KASSET-native-vX.Y.Z-armeabi-v7a.apk` | Older 32-bit ARM phones, including many Android Go devices. |
| `KASSET-native-vX.Y.Z.apk` | Universal APK for all devices (used by the in-app updater). |

**From GitHub.** Download the file on your phone, open it and confirm the install. If Android prompts you, allow your browser or file manager to install unknown apps.

**With [Obtainium](https://github.com/ImranR98/Obtainium).** Tap the badge above or add `https://github.com/elferdi2024-ship-it/kasset-android`, and pick `arm64-v8a` (or `armeabi-v7a` for 32-bit devices).

KASSET keeps its own settings, library and downloads separate from other music apps and checks for updates inside the app; see [how updates work](docs/UPDATES.md) and the [FAQ](docs/FAQ.md).

</details>

---

## Features

### Home & Discovery
- **Speed Dial.** Your pinned songs, albums, playlists and artists right when you open the app.
- **Artist dial & Mixes.** Top artists, personalized mixes and mood filters a swipe away.
- **I’m feeling lucky.** Start an instant mix tailored to your rotation.
- **Explore, Podcasts & Audiobooks.** Browse moods, YouTube podcasts and public-domain LibriVox audiobooks with saved playback progress.

### Library, Downloads & Search
- **Unified library.** YouTube Music, Spotify library & playlists, downloads and local device audio together.
- **Save to `Music/KASSET`.** Export downloaded songs, albums or playlists with embedded metadata and cover art so other players can read them.
- **Change source & Hide artists.** Pick alternate versions (YouTube Music, Muzo, JioSaavn, add-ons) remembered per song, and hide artists from Home and Autoplay with instant undo.
- **Add-ons.** Connect compatible lossless catalogs for search, playback and downloads. See the [add-on developer guide](docs/ADDONS.md).

### Player & Lock Screen
- **Lock screen player.** Six customizable looks (*Cover*, *Quiet*, *Material*, *Poster*, *Lyrics*, *Night*) with clock, timed lyrics, Like and corner shortcuts.
- **Dynamic cover colours & Canvas.** Smooth cover-matched themes plus looping Motion Artwork / Canvas videos behind the controls.
- **Synced & romanized lyrics.** Word-by-word lyrics with translation, transliteration (Hangul, Japanese, Cyrillic, Greek, Indic), pinch-to-resize, adjustable spacing/blur and 3-tap sync calibration.
- **Playback speed & Skip silence.** 0.5×–2× for music and up to 3× for podcasts and audiobooks (remembered per type), plus optional silence skipping.
- **Together rooms.** Synchronized listening rooms with friends via link or NFC.
- **Queue & Quality.** Reorderable queue, history, sleep timer and separate Wi-Fi / mobile quality settings (Low, Normal, High, Lossless via add-on).

### Sound
- **AutoMix & Crossfade.** Beat- and vocal-aware transitions or custom crossfade length.
- **Bit-perfect USB DAC output.** Send unaltered audio at the track’s native sample rate straight to supported USB DACs.

### Make it yours
- **Four complete looks.** **KASSET**, **Google (Material 3)**, **Apple** and **Brutalist** — each with its own layout across Home, player, queue, lyrics and settings.
- **Five app icons.** Default (Neon Green), Ice Blue, Amethyst, Emerald and Mono.
- **Liquid Glass & Performance Mode.** Tune transparency, blur, saturation and tint, or enable Performance Mode and screen refresh rate targeting for cooler battery life.
- **Scrobbling & Discord Presence.** Last.fm, Libre.fm, ListenBrainz, sonosphere.fm and rich Discord status.
- **Android Auto, Cast, Widgets & Backups.** Full ecosystem support plus local JSON backups and in-app updates.
- **Six languages.** English, Spanish, French, German, Italian and Brazilian Portuguese.

<div align="center">
<br />
<img src="docs/assets/img/readme/kasset-app-icons.png" width="100%" alt="KASSET app icons: Default, Ice Blue, Amethyst, Emerald and Mono" />
</div>

---

## Build and contribute

Bug reports, device feedback, translations and pull requests are welcome. Start with [CONTRIBUTING.md](CONTRIBUTING.md) and [docs/BUILDING.md](docs/BUILDING.md). For security reports, see [SECURITY.md](SECURITY.md).

```sh
./gradlew :sharedUi:testDebugUnitTest :app:testPhoneDebugUnitTest :app:lintPhoneDebug
```

---

## Disclaimer and legal

KASSET is an independent, community-oriented player. It is not affiliated with, endorsed by or connected to Spotify, Google, YouTube, JioSaavn, Discord, Last.fm or any of their parent companies.

- **No music is hosted.** KASSET has no servers hosting audio. It plays local files on your device and streams directly from services you choose.
- **Spotify is metadata only.** KASSET reads your Spotify library, playlists and recommendations; every Spotify track plays from its YouTube Music match.
- **Add-ons belong to their authors.** KASSET does not operate or vouch for third-party add-ons.
- **Privacy.** KASSET release builds omit Firebase Analytics/Crashlytics (`google-services.json` is not bundled) and send no live listener telemetry. See [PRIVACY.md](PRIVACY.md).
- **No warranty.** Provided as is under sections 15 and 16 of the GPL-3.0 license.

## License and open-source attribution

KASSET is free software licensed under the **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)**.

This Android client is a fork built upon open-source software and libraries under compatible licenses:
- Upstream base client: [Melo](https://github.com/aarush-io/melo) (GPL-3.0).
- Open-source components credited upstream include BitChord (GPL-3.0), Dial (GPL-3.0), Mornye / libusb (LGPL-2.1) / Oboe (Apache-2.0), Orchard / AutoMix / Signalsmith Stretch / ONNX Runtime, Resona, Kizzy, Kuromoji (Apache-2.0), Doto (SIL OFL) and Google Sans Flex (SIL OFL).
