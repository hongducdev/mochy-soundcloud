<div align="center">
  <img src="pack-assets/icon.png" alt="Mochy SoundCloud" width="96" height="96" />
  <h1>Mochy SoundCloud Pack</h1>
  <p>
    Standalone SoundCloud audio source &amp; account integration pack (<code>.mochypck</code>) for
    <a href="https://github.com/realidkroo/mochy-music"><strong>Mochy Music</strong></a>.
  </p>
  <p>
    <img src="https://img.shields.io/badge/version-1.0.1-ff5500?style=flat-square" alt="Version 1.0.1" />
    <a href="https://github.com/hongducdev/mochy-soundcloud/releases"><img src="https://img.shields.io/github/downloads/hongducdev/mochy-soundcloud/total?style=flat-square&color=ff5500" alt="Downloads" /></a>
    <img src="https://img.shields.io/badge/Mochy%20Module%20API-4-1f6feb?style=flat-square" alt="Mochy Module API 4" />
    <img src="https://img.shields.io/badge/audio-AAC%20160%20HLS-2ea043?style=flat-square" alt="AAC 160 HLS" />
    <img src="https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square" alt="GPL-3.0" />
  </p>
</div>

---

## Overview

**Mochy SoundCloud Pack** brings SoundCloud streaming, direct search, and account library sync to stock **Mochy Music (Module API 4)**—no patched app build required.

### Included Providers

| Provider | Icon | Sign-in | Capabilities |
| :--- | :--- | :---: | :--- |
| **SoundCloud** | Orange SoundCloud | Account | AAC-over-HLS streaming, SoundCloud Search tab, Likes, Playlists, History, Recommendations, Links |
| **SoundCloud Guest** | Monochrome cloud (dark tile) | None | Public AAC-over-HLS playback without signing in |

---

## Highlights

- **Stock Mochy API 4 compatible** — built against upstream Mochy `main` (`079c5e5d`).
- **AAC over HLS playback** — supports plain HLS (`aac_160k` / `aac_96k`) and Widevine CTR-encrypted streams when offered; rejects 30-second `SNIP` previews and FairPlay-only streams.
- **Smart track matching** — handles SoundCloud re-uploads, compound titles (` - ` / `|`), Vietnamese `đ`/`Đ` folding, filters out unsolicited remixes/flips, and caches recent SoundCloud track IDs in memory across ±1s duration rounding.
- **Account integration** — captures OAuth/Bearer authorization from SoundCloud's web player, verifies your profile before saving, and syncs liked tracks, playlists, and listening history.
- **Localized UI** — English and Vietnamese labels, descriptions, and sign-in copy based on device locale.

---

## Installation

1. Download or build `mochy-soundcloud.mochypck` and copy it to your Android device.
2. In **Mochy Music**, open **Settings → Modules → Module packs → Import `.mochypck`**.
3. Pick `mochy-soundcloud.mochypck`, review the allowlisted SoundCloud hosts, and confirm.
4. Enable the provider(s) you want:
   - **SoundCloud Guest** — works immediately for public playback, no account needed.
   - **SoundCloud** — sign in to unlock SoundCloud search, likes, playlists, and history.
5. *(Recommended for automatic SoundCloud playback)* Open **Settings → Audio Quality** (or **Modules → Sources**) and drag **SoundCloud** above **YouTube Music**.

---

## Mochy API 4 Notes & Known Limits

- **Playback priority:** API 4 routes playback strictly by your source order and omits service IDs from `TrackQuery`. Placing **SoundCloud** above **YouTube Music** enables automatic SoundCloud playback; if a track is not playable on SoundCloud, Mochy falls back to the next source.
- **Likes & playlists:** Use **Sync now** to pull liked tracks into your library. Stock Mochy's **Import** flow matches tracks through YouTube Music and only auto-updates playlists linked to a remote ID.
- **Session refresh:** API 4 does not expose generic refresh-cookie handoff; if SoundCloud expires your session, sign in again from the module page.
- **No downloads / offline caching** — streaming only.

---

## Build & Test

### Requirements

- **JDK 21** (Gradle toolchain 21)
- **Android SDK** with platform `37` and build-tools `37.0.0`
- A Mochy Music checkout containing `modules/api`, `modules/bridge`, and `modules/pack` at **Module API 4** (auto-detected at `modules/upstream` or `../Mochy-Music`, or passed via `-PmochyDir=...` / `MOCHY_DIR`)

### Commands

```powershell
# Run pure Kotlin module unit tests
.\gradlew.bat :soundcloud:test

# Run tests against a specific Mochy checkout
.\gradlew.bat -PmochyDir=path\to\Mochy-Music :soundcloud:test

# Build the signed community .mochypck (release)
.\gradlew.bat -PmochyDir=path\to\Mochy-Music :soundcloud-pack:compileMochyPackRelease
```

**Outputs:**
- Community pack: `soundcloud-pack/build/outputs/mochy-soundcloud.mochypck`
- Wrapper APK: `soundcloud-pack/build/outputs/apk/release/soundcloud-pack-release.apk`
- Debug build (local dev only): `:soundcloud-pack:compileMochyPackDebug`

---

## Pack Signing

Community packs must be signed with your own key (never Mochy's release/debug key) so Mochy loads them in the pack sandbox. Release tasks **fail** if signing is missing and never fall back to the debug keystore.

1. Generate a PKCS12 keystore outside this repository:

   ```powershell
   keytool -genkeypair -keystore G:\secure\soundcloud-community.keystore -storetype PKCS12 `
     -alias soundcloudpack -keyalg RSA -keysize 2048 -validity 3650
   ```

2. Add credentials to a git-ignored `signing.properties` in the repo root (or environment variables):

   ```properties
   SOUNDCLOUD_PACK_STORE_FILE=G:\\secure\\soundcloud-community.keystore
   SOUNDCLOUD_PACK_STORE_PASSWORD=...
   SOUNDCLOUD_PACK_KEY_ALIAS=soundcloudpack
   SOUNDCLOUD_PACK_KEY_PASSWORD=...
   ```

> [!CAUTION]
> Never commit keystores, `signing.properties`, `local.properties`, OAuth tokens, or cookies.

---

## Repository Structure

```text
.
├── soundcloud/           # Pure Kotlin module (SoundCloudModule, SoundCloudGuestSource & tests)
├── soundcloud-pack/      # Android wrapper APK, mochy-domains.txt allowlist & .mochypck builder
├── pack-assets/icon.png  # Official square SoundCloud pack icon
├── pack.json             # Pack metadata & provider declarations (API 4)
├── docs/                 # Release runbook, privacy/security policy & store kit
└── CHANGELOG.md          # Version history & known limitations
```

## Documentation

- [`CHANGELOG.md`](CHANGELOG.md) — version history and known limitations
- [`docs/RELEASING.md`](docs/RELEASING.md) — signing, versioning, and release checklist
- [`docs/PRIVACY_AND_SECURITY.md`](docs/PRIVACY_AND_SECURITY.md) — allowlisted hosts, token storage, and security policy
- [`docs/store/README.md`](docs/store/README.md) — Mochy module store submission kit

---

## Credits & License

Built for [Mochy Music](https://github.com/realidkroo/mochy-music) by `realidkroo` (fork of ViviMusic / Metrolist).

SoundCloud module and pack integration by **hongducdev**. Licensed under **GPL-3.0** — see [`LICENSE`](LICENSE).
