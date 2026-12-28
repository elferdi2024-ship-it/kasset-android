# Changelog

## KASSET v1.8.3 (versionCode 29)

- Fast cipher-free `VISIONOS 0.1` direct stream resolver (`DirectVisionOsResolver`) with isolated connections, automatic `visitorData` rotation and mid-stream HTTP 403 recovery.
- Separate high-throughput OkHttp pools (`YouTubeMusic.http` for catalog vs `YouTubeMusic.mediaHttp` for streaming/downloads) so parallel downloads never starve search or navigation.
- Disabled cold-start Main-thread `PoTokenWebView` prewarm, capped `InnerTubeX` fallback timeout (`12s`), and trimmed `SongFirst.TAP_MS` (`1.2s`).

## KASSET v1.8.2 (versionCode 28)

- Faster parallel downloads (`maxParallelDownloads` and worker pool increased from `2` to `3`).
- Automatic retry with backoff (`2s`, `5s`) in `DownloadCenter.prepareTrack()` for transient resolution failures while online.
- Removed upstream community/Discord invite popup after updates so the post-update flow stays cleanly KASSET.

## KASSET v1.8.1 (versionCode 27)

- Rebalanced Android adaptive launcher icon to 42% of the 108dp canvas so all four corners sit cleanly inside Android's 66dp safe zone across Squircle, Circle, Rounded Square and Teardrop masks, with a subtle accent glow behind Play across all 5 icon variants.
- Updated in-app icon previews, README branding banner and 5-variant app icon showcase.
- Rebranded repository README, docs, templates and GitHub metadata cleanly to **KASSET**.

## KASSET v1.8.0 (versionCode 26)

- Full parity sync with upstream Melo v1.7.0 features while preserving KASSET branding, `party.kasset.app` package ID and RSA-4096 release signing.
- **Lock screen player** with 6 customizable looks (Cover, Quiet, Material, Poster, Lyrics, Night), clock, timed lyrics, Like and corner shortcuts.
- **Playback speed & Skip silence**: 0.5×–2× music, up to 3× podcasts/audiobooks (per-type memory), optional Skip silence.
- **Change source & Hide artists**: Pick alternate sources remembered per song; hide artists from Home/Autoplay with Undo.
- **Save to `Music/KASSET`**: Export downloaded songs, albums and playlists with embedded tags and cover art.
- **Romanized & tunable lyrics**: Hangul, Japanese, Cyrillic, Greek and Indic transliteration, pinch-to-resize, spacing/blur and 3-tap sync calibration.
- **Rebuilt Google, Brutalist & Apple looks**, **Screen refresh rate / Performance mode**, **Android Auto live lyrics**, and cleaner menus, search and downloads.

## KASSET v1.7.2

- Signed RSA-4096 Release builds (`isDebuggable = false`, `useLegacyPackaging = false`, ABI splits `arm64-v8a` / `armeabi-v7a` / universal).
- Zero-alloc `MeloMark` drawing (`Modifier.drawWithCache`), Coil 25% memory cache and expanded OkHttp connection pool (`64`/`12`).

## KASSET v1.7.1

- Official KASSET K-Cassette-Play Neon Green emblem across launcher icons, previews and splash animations.
- Scrubbed user-visible upstream branding to **KASSET**.
