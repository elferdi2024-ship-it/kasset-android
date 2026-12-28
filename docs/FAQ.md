# FAQ

## Do I need a Spotify account?

No. Without an account, **KASSET** plays from YouTube Music and your local files, and Spotify tracks in imported playlists match and play from YouTube Music. With an account, your Spotify library, playlists and mixes appear alongside them.

## Do I need the official Spotify app installed?

No. KASSET does not depend on the installed Spotify app.

## Where do I get the APK?

From the [latest GitHub release](https://github.com/elferdi2024-ship-it/kasset-android/releases/latest). Every release is signed with our persistent RSA-4096 release key (`arm64-v8a`, `armeabi-v7a` and universal). You can also build it yourself using [BUILDING.md](BUILDING.md).

## How do in-app updates work?

KASSET checks `elferdi2024-ship-it/kasset-android` releases at startup (or manually via **Settings → Check for updates**). See [UPDATES.md](UPDATES.md).

## Does it work on x86 emulators or 32-bit phones?

Yes. Pick `KASSET-native-vX.Y.Z-armeabi-v7a.apk` for 32-bit ARM phones or the universal APK for other ABIs.

## Can I use KASSET on iOS or desktop?

Yes — open **[https://kasset.party](https://kasset.party)** in your browser and install the Web / PWA app.

## Does KASSET send analytics or crash reports?

No. Official KASSET builds omit Firebase (`app/google-services.json` is not bundled) and do not send live listener telemetry. See [PRIVACY.md](https://github.com/elferdi2024-ship-it/kasset-android/blob/main/PRIVACY.md).

## Can I export downloaded songs to my phone's Music folder?

Yes. KASSET can copy downloaded tracks, albums and playlists to `Music/KASSET` with embedded tags and cover art when permitted by the source.

## Where are the protocol notes?

In [`protocol/`](../protocol/).
