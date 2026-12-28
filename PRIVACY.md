# KASSET Privacy Policy

Last updated: December 28, 2026

**KASSET** (`party.kasset.app`) has no proprietary account system and no advertising SDK. It talks directly to the music services you choose to use.

## Analytics, crash reports and telemetry

Official KASSET release builds **do not bundle Firebase Analytics or Crashlytics** (`app/google-services.json` is omitted from the repository and release builds) and **do not send live listener pings** (`meloStatsEndpoint` is empty). No playback statistics, account details, track names, searches or listening history are sent to KASSET servers.

## What the app sends, and to whom

| Destination | What | When |
| --- | --- | --- |
| Spotify (`*.spotify.com`, `*.scdn.co`) | Device description for client token, sign-in, library, catalog, playlists, Canvas | Only when you connect a Spotify account |
| YouTube (`music.youtube.com`, `www.youtube.com`, `*.googlevideo.com`, `i.ytimg.com`) | Search text, video/playlist IDs, anonymous visitor ID; title/artist for Spotify-to-YTM matching | Browsing, searching and streaming audio |
| Google account (`accounts.google.com`, `music.youtube.com`) | Google sign-in page and account cookies for your YTM library | Only if you connect a Google account |
| Spotify embed (`open.spotify.com`) | Playlist ID | Importing a public Spotify playlist without signing in |
| Lyrics services (`lrc.red`, BetterLyrics, LyricsPlus, Unison, `lrclib.net`, `lyrics.kugou.com`) | Track title, artist, album and duration | Synced lyrics (each source can be disabled in Settings) |
| Translation (`translate.googleapis.com`, `inputtools.google.com`) | Displayed lyric lines | Only when you translate or romanize lyrics |
| Canvas sources (Spotify, Apple Music, Tidal, community index) | Title/artist or track ID | Looping artwork videos on the player |
| Scrobbling (Last.fm, Libre.fm, ListenBrainz, sonosphere.fm) | Your token/session and played track metadata | Only for services you connect |
| Discord (`discord.com` and gateway) | Your Discord session and currently playing status | Only if you sign in to Discord |
| JioSaavn (`www.jiosaavn.com`) | Search text, title and artist | Only if enabled |
| LibriVox / Internet Archive (`archive.org`) | Search text and audiobook IDs | Browsing and playing audiobooks |
| Add-on servers you install | Search text, track metadata and any token in the add-on URL | Only for add-ons you add yourself |
| GitHub (`api.github.com`, `github.com`) | Public release list request for `elferdi2024-ship-it/kasset-android` | Checking for and downloading updates |

## What stays on your device

- Session credentials and optional Google cookies, encrypted with Android Keystore keys.
- Scrobbling and Discord sessions, if connected.
- Library metadata, artwork, lyrics cache, downloaded audio and AutoMix analysis.
- Settings, Speed Dial pins, playlists, hidden artists, source choices, listening history, audiobook progress and search history.

Signing out clears the corresponding session credentials immediately. Clearing app data removes everything stored on the device.

## Permissions

| Permission | Use |
| --- | --- |
| Internet, network and Wi-Fi state | Reach music services and track connectivity |
| Foreground service, notifications | Background playback and download progress |
| Wake lock | Keep playing with the screen off |
| Vibrate | Haptic feedback |
| Modify audio settings | Equalizer, bit-perfect USB output and routing |
| Bluetooth, nearby Wi-Fi devices, multicast, location (Android 12 and older only) | Discover Cast devices and audio outputs |
| Read audio / storage | Play local audio files and export to `Music/KASSET` |
| Display over other apps | Optional Lock screen player (off by default) |
| Install packages | Install a KASSET update you choose to download |

Questions? [Open an issue on GitHub](https://github.com/elferdi2024-ship-it/kasset-android/issues).
