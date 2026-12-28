# Security Policy

**KASSET** stores optional service sessions on your device, so security reports are taken seriously.

## What to report

- Credential or token leakage (logs, files, or requests to unexpected hosts).
- Credentials sent to a CDN or third-party host.
- Weaknesses in local session or offline cache encryption.
- Unexpected network requests.
- Build or update verification integrity issues.

## What not to report

Third-party account restrictions, catalog availability or outages unrelated to KASSET.

## How to report

Do not open a public issue with sensitive details. Use GitHub's private vulnerability reporting on [elferdi2024-ship-it/kasset-android](https://github.com/elferdi2024-ship-it/kasset-android/security) (**Security → Report a vulnerability**). If unavailable, open a minimal issue requesting a private channel.

## Trust model

- KASSET talks directly to the music services you choose (YouTube Music, optional Spotify metadata sync, optional add-ons). Lyrics requests send only track title, artist, album and duration and can be toggled in **Settings → Lyrics sources**.
- Passwords are never stored.
- Session credentials are encrypted using Android Keystore keys and never leave the device except to the corresponding login service.
- Signed releases are built directly from this public repository with our persistent RSA-4096 key.
