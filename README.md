# Mochy SoundCloud pack

Standalone SoundCloud source and account integration for
[Mochy Music](https://github.com/realidkroo/mochy-music) (GPL-3.0, by realidkroo).
This repository is a community `.mochypck` module pack, built on top of Mochy's
public `modules:api` / `modules:bridge` contracts.

The pure Kotlin module lives in `soundcloud/` and the Android wrapper APK that
is compiled into the `.mochypck` lives in `soundcloud-pack/`.

## Features

- Anonymous catalog search and AAC-over-HLS playback (plain HLS and Widevine
  CENC when SoundCloud offers it), with automatic re-upload matching.
- WebView sign-in cookie handoff (`oauth_token`, `oauth_refresh_token`,
  `datadome`) with JWT expiry tracking, proactive refresh and 401 retry.
- Account library: likes/unlike, playlists, listening history, personalised
  shelves, related tracks, recommendations/radio, catalog search.
- Link parsing and resolution for tracks, playlists and users.
- Nhập nhạc / Import Sync integration and two-way sync (likes, playlists,
  history) through `ServiceIntegrationModule`.
- Vietnamese and English module labels/descriptions selected from the system
  locale; the official square SoundCloud icon is bundled as the pack icon.

Not included: follow/unfollow social actions. Mochy has no existing UI surface
for them, so this pack does not invent one.

## Requirements

- JDK 21 (Gradle toolchain 21).
- Android SDK with platform 37 and build-tools 37.0.0.
- A Mochy checkout that contains `modules/api`, `modules/bridge` and
  `modules/pack`. Point the build at it with `-PmochyDir=...` or the
  `MOCHY_DIR` environment variable. The default is the sibling checkout
  `../Mochy-Music/module-platform` (relative to this repository).

## Build and test

```powershell
# pure module tests
.\gradlew.bat :soundcloud:test

# compile the module against a specific Mochy checkout
.\gradlew.bat -PmochyDir=G:\Orca_workspace\Mochy-Music\module-platform :soundcloud:test

# build the wrapper APK and compile the community .mochypck
.\gradlew.bat -PmochyDir=G:\Orca_workspace\Mochy-Music\module-platform :soundcloud-pack:compileMochyPackRelease
```

Outputs:

- wrapper APK: `soundcloud-pack/build/outputs/apk/release/soundcloud-pack-release.apk`
- pack: `soundcloud-pack/build/outputs/mochy-soundcloud.mochypck`
- debug variant: `:soundcloud-pack:compileMochyPackDebug` (same outputs with
  `-debug` suffix).

## Pack signing

The pack is a community pack: its wrapper APK must be signed with a key that is
not Mochy's own release/debug key so Mochy loads it through the pack sandbox.
Keep the keystore and credentials outside this repository.

Generate a local development key once:

```powershell
keytool -genkeypair -keystore G:\secure\soundcloud-community.keystore -storetype PKCS12 `
  -alias soundcloudpack -keyalg RSA -keysize 2048 -validity 3650
```

Create a git-ignored `signing.properties` in the repository root (or set the
same names as environment variables):

```properties
SOUNDCLOUD_PACK_STORE_FILE=G:\\secure\\soundcloud-community.keystore
SOUNDCLOUD_PACK_STORE_PASSWORD=...
SOUNDCLOUD_PACK_KEY_ALIAS=soundcloudpack
SOUNDCLOUD_PACK_KEY_PASSWORD=...
```

If no signing properties are provided, the build falls back to the machine's
Android debug keystore, which may share Mochy debug's signature and is only
suitable for local experiments.

Never commit keystores, `signing.properties`, `local.properties`, tokens or
cookies.

## Install the pack in Mochy

1. Install the Mochy app build that includes the module platform hooks (or a
   newer release that ships them).
2. Copy `mochy-soundcloud.mochypck` to the phone.
3. In Mochy open **Settings → Modules → Add module** (the module page's
   existing add/import flow), pick the `.mochypck` file and confirm the community
   pack.
4. The SoundCloud module appears in the Sources module list and its page can be
   opened from there. Anonymous search/playback works immediately; sign in from
   the module page (or from the SoundCloud import provider) to use likes,
   playlists, history, home shelves and two-way sync.
5. Nhập nhạc (Import Sync) -> providers lists SoundCloud once the module is
   installed and enabled; sign in there or reuse the signed-in module session.

The pack declares its allowed network hosts in
`soundcloud-pack/src/main/assets/mochy-domains.txt` (this is the APK asset
Mochy reads for community pack network policy).

## Layout

- `soundcloud/`: pure Kotlin module (`com.mochyy.mochymusic.module.soundcloud.SoundCloudModule`)
  depending only on `:modules:api` (plus kotlinx-serialization).
- `soundcloud-pack/`: Android wrapper app providing the pack APK, domain list
  and manifest. It compiles against the Mochy sources selected by `mochyDir`.
- `pack-assets/icon.png`: official square SoundCloud icon used as the pack icon.
- `pack.json`: pack/provider metadata, capabilities (`audio`, `search`,
  `playlist`, `radio`, `account_sync`, `integration`), `requiresAccount=false`
  because anonymous playback works, and `enabledByDefault=true`.
- `modules/.gitkeep`: placeholder so Gradle accepts the `:modules:*` project
  paths when they are redirected to the Mochy checkout.

## Credits

Based on Mochy Music by realidkroo (https://github.com/realidkroo/mochy-music),
which is itself a fork of ViviMusic built on Metrolist. SoundCloud module and
pack integration by hongducdev. Licensed under GPL-3.0; see `LICENSE`.
