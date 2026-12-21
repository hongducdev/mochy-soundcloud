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

Not included: follow/unfollow social actions, downloads, offline caching, or
FairPlay-only / SNIP / Go+ preview-limited streams. Mochy has no existing UI
surface for follow/unfollow, so this pack does not invent one.

## Requirements

- JDK 21 (Gradle toolchain 21).
- Android SDK with platform 37 and build-tools 37.0.0.
- A Mochy checkout that contains `modules/api`, `modules/bridge` and
  `modules/pack` at **module API 5** (or newer). Point the build at it with
  `-PmochyDir=...` or the `MOCHY_DIR` environment variable. The default is the
  sibling checkout `../Mochy-Music/module-platform` (relative to this
  repository).

## Documentation

- [`docs/RELEASING.md`](docs/RELEASING.md): release signing, version bumps,
  GitHub release assets and the complete release runbook.
- [`docs/store/README.md`](docs/store/README.md): Mochy store publication
  flow, ready-to-paste post text and store artwork.
- [`docs/PRIVACY_AND_SECURITY.md`](docs/PRIVACY_AND_SECURITY.md): data,
  allowlisted hosts, token storage and support/contact details.
- [`CHANGELOG.md`](CHANGELOG.md): 1.0.0 changes and known limitations.

Store status: **not yet submitted or published** to the Mochy module store.
Artwork and post copy are prepared in `docs/store/`; the GitHub release is
also not published yet. The configured repository is
`https://github.com/hongducdev/mochy-soundcloud` (push/release requires owner
authorization).

## Required Mochy platform hooks (module API 5)

`MODULE_API_VERSION` is **5** on both the Mochy runtime and this pack's
`pack.json` (`moduleApiVersion: 5`). An older Mochy (API 4) rejects the pack
instead of loading code whose hooks it does not have. API 4 packs remain
readable by an API 5 Mochy for compatibility. The pack relies on these hooks:

- `SignInSpec.cookieOrigins` plus validated, declared-origin cookie handoff
  through the bridge (`Wire`, `ModuleSide`, `BridgedModule`) and
  `onSignInHeader("cookie", ...)`; every sign-in/cookie path validates origins
  and never reads cookies outside declared origins. Untrusted sign-in is bound
  to the pack's approved `assets/mochy-domains.txt` hosts, cannot claim
  protected built-in hosts or another installed provider's domains, requires
  explicit origin-set approval in the existing sign-in sheet, and sign-out
  clears only that provider's origins.
- `CatalogSourceModule` (`searchCatalog`, `catalogStream`, `catalogBadge`)
  bridged for provider-chip search and stream resolution, including
  `SourceModule.worksSignedOut` for signed-out anonymous playback.
- `ModuleArt.icon` / pack icon assets and localized `ModuleIdentity`
  description, category, subcategory, and flairs from the module.
- `ServiceIntegrationModule` library/history/import APIs and `linkHosts` for
  exact-host link resolution; `matchTrackId` returns the canonical numeric
  track id for write APIs while `matchTrackLink` keeps the user-facing share
  URL.
- `ServiceIntegrationModule.contributesExtraHomeShelves` explicit opt-in
  (default `false`; SoundCloud sets `true`) so extra Home shelves are appended
  only when this pack is enabled, leaving upstream Home rows unchanged
  otherwise.
- Existing generic app wiring for dynamic provider picker entries, account
  import/resync, two-way sync, and appended Home shelves. API 4 standalone
  modules and legacy packs remain loadable with these API 5 hooks off.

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
  `-debug` suffix; local development only).

The release `assembleRelease` / `compileMochyPackRelease` tasks **fail** when
the signing properties below are missing or point to a missing keystore. They
never silently fall back to the Android debug key. The debug variant still
works locally without a release key (using the configured pack key when
present, otherwise the machine debug keystore).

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

Release tasks require all four properties above and fail with a clear message
when they are missing; there is no debug-key fallback for release packaging.
The debug variant falls back to the machine's Android debug keystore when no
pack key is configured, which may share Mochy debug's signature and is only
suitable for local experiments.

 Never commit keystores, `signing.properties`, `local.properties`, tokens or
 cookies.

The full release checklist, key backup rules, certificate fingerprint check
and GitHub release naming are in [`docs/RELEASING.md`](docs/RELEASING.md).

## Install the pack in Mochy

1. Install the Mochy app build that includes the module API 5 platform hooks
   (or a newer release that ships them).
2. Copy `mochy-soundcloud.mochypck` to the phone.
3. In Mochy open **Settings → Modules → Add module** (the module page's
   existing add/import flow), pick the `.mochypck` file and confirm the community
   pack.
 4. The SoundCloud module appears in the Sources module list **switched off**
    (`enabledByDefault: false`); turn it on from its page when wanted.
    Anonymous search/playback works immediately once enabled; sign in from the
    module page (or from the SoundCloud import provider) to use likes,
    playlists, history, home shelves and two-way sync. The first external
    sign-in uses the pack's approved exact hosts from Mochy's existing
    community-pack install confirmation, bound to this pack id and signer
    certificate; signing out clears SoundCloud's browser session, and removing
    the pack revokes its approval.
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
- `pack.json`: pack/provider metadata at `moduleApiVersion: 5`, capabilities
  (`audio`, `search`, `playlist`, `radio`, `account_sync`, `integration`),
  `requiresAccount=false` because anonymous playback works, and
  `enabledByDefault=false` so installing the pack does not switch it on.
- `modules/.gitkeep`: placeholder so Gradle accepts the `:modules:*` project
  paths when they are redirected to the Mochy checkout.

## Credits

Based on Mochy Music by realidkroo (https://github.com/realidkroo/mochy-music),
which is itself a fork of ViviMusic built on Metrolist. SoundCloud module and
pack integration by hongducdev. Licensed under GPL-3.0; see `LICENSE`.
