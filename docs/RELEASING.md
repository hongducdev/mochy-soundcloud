# Releasing the SoundCloud community pack

This runbook covers local verification, signing, packaging, GitHub release
publishing and submission to Mochy's store. Publishing a release or submitting
to Discord/store requires the repository owner's explicit approval; the build
steps below do not push or publish anything.

## Prerequisites

- JDK 21 (Gradle toolchain 21).
- Android SDK with platform 37 and build-tools matching the Mochy project.
- A Mochy checkout at module API 5 or newer containing `modules/api`,
  `modules/bridge` and `modules/pack`. Point the build at it with
  `-PmochyDir=...` or `MOCHY_DIR`; the default is `../Mochy-Music/module-platform`.
- A long-lived community signing keystore stored **outside** this repository.
- Never commit `signing.properties`, `local.properties`, a keystore, passwords,
  tokens or cookies. `.gitignore` already ignores those files.

## 1. Test the module

```powershell
# pure module tests against the checkout selected by mochyDir
.\gradlew.bat -PmochyDir=G:\Orca_workspace\Mochy-Music\module-platform :soundcloud:test

# platform module tests too
.\gradlew.bat -PmochyDir=G:\Orca_workspace\Mochy-Music\module-platform :modules:api:test :modules:bridge:test
```

All tests must pass before a release. The contract/integration tests cover
anonymous search and AAC/Widevine resolution, re-upload matching, sign-in
cookie parsing, refresh-token rotation, DataDome handling, canonical numeric
write IDs, partial-playlist rejection, duplicate preservation, links, Home
shelves and Import Sync.

## 2. Release signing key

Generate a stable key once for the community pack. Do not use Mochy's release
or debug key. Store the keystore and passwords in a secure location outside the
repository and back them up; losing the key breaks updates under the existing
community-pack trust record.

```powershell
keytool -genkeypair `
  -keystore G:\secure\soundcloud-community.keystore `
  -storetype PKCS12 `
  -alias soundcloudpack `
  -keyalg RSA -keysize 2048 -validity 3650 `
  -dname "CN=SoundCloud Mochy Community Pack, O=hongducdev"
```

Create an ignored `signing.properties` in the repository root (or set the same
names as environment variables):

```properties
SOUNDCLOUD_PACK_STORE_FILE=G:\\secure\\soundcloud-community.keystore
SOUNDCLOUD_PACK_STORE_PASSWORD=...
SOUNDCLOUD_PACK_KEY_ALIAS=soundcloudpack
SOUNDCLOUD_PACK_KEY_PASSWORD=...
```

Check the certificate fingerprint and back it up with the keystore:

```powershell
keytool -list -v -keystore G:\secure\soundcloud-community.keystore -alias soundcloudpack
```

Release tasks (`assembleRelease`, `compileMochyPackRelease`) fail when these
properties are missing or the keystore path is invalid. They never fall back to
the Android debug key. The debug variant can use the configured pack key, or
the machine debug keystore only for local experiments; never distribute a
debug-signed pack.

**Key rules:** keep the same signing key for every update. A changed key or a
different signer certificate requires explicit review in Mochy, and users may
have to remove/re-add the pack. New network hosts or resources in
`assets/mochy-domains.txt` also require fresh approval/review.

## 3. Version bump

Before building a release, update all three together:

- `pack.json`: `"version"` (semantic version, e.g. `1.0.0`) and `"versionCode"`
  (strictly increasing integer; increment on every release).
- `soundcloud/src/main/kotlin/com/mochyy/mochymusic/module/soundcloud/SoundCloudModule.kt`:
  `info.version` to the same semantic version.
- `CHANGELOG.md`: add the release entry.

Keep `pack.json` `moduleApiVersion` at 5 unless a new platform contract is
adopted. Do not change `enabledByDefault` from `false`; installing the pack must
not turn SoundCloud on without the user switching it on.

## 4. Build outputs

```powershell
# release wrapper APK + signed .mochypck
.\gradlew.bat -PmochyDir=G:\Orca_workspace\Mochy-Music\module-platform :soundcloud-pack:compileMochyPackRelease

# optional local debug variant (not for distribution)
.\gradlew.bat -PmochyDir=G:\Orca_workspace\Mochy-Music\module-platform :soundcloud-pack:compileMochyPackDebug
```

Expected outputs:

- wrapper APK: `soundcloud-pack/build/outputs/apk/release/soundcloud-pack-release.apk`
- release pack: `soundcloud-pack/build/outputs/mochy-soundcloud.mochypck`
- debug pack: `soundcloud-pack/build/outputs/mochy-soundcloud-debug.mochypck`

Record the checksums:

```powershell
Get-FileHash soundcloud-pack\build\outputs\mochy-soundcloud.mochypck -Algorithm SHA256
Get-FileHash soundcloud-pack\build\outputs\apk\release\soundcloud-pack-release.apk -Algorithm SHA256
```

Before uploading, verify the pack with Mochy's compiler/reader:

```powershell
# compileMochyPackRelease already self-verifies; optional manual inspect:
java -cp ..\Mochy-Music\module-platform\modules\pack\build\libs\pack.jar `
  com.mochyy.mochymusic.pack.PackCli --spec pack.json `
  --apk soundcloud-pack\build\outputs\apk\release\soundcloud-pack-release.apk `
  --out soundcloud-pack\build\outputs\mochy-soundcloud.mochypck --signed
```

Confirm `pack.json` API version is 5 and the pack contains the expected
provider, icon and `assets/mochy-domains.txt` (10 exact hosts).

## 5. GitHub release and Mochy add-by-GitHub verification

Only after owner approval:

1. Push the final `main` branch to the repository.
2. Create a release with a `vX.Y.Z` tag (for example `v1.0.0`).
3. Attach `mochy-soundcloud.mochypck` as a release asset using that exact file
   name (do not attach `-debug` for a normal release; a debug-named asset is
   selected only by debug Mochy builds).
4. Do **not** mark it draft or pre-release: Mochy's add-by-GitHub flow reads
   the newest non-draft/non-prerelease release and expects a `.mochypck` asset.
5. Verify in Mochy's existing flow: Settings -> Modules -> module packs
   (`.mochypck`) -> paste the GitHub project link (or choose the downloaded
   `.mochypck`), review the community warning/key/hosts, add the pack, then
   enable SoundCloud manually and test anonymous search/playback and sign-in.

The repository URL used so far is the configured origin
`https://github.com/hongducdev/mochy-soundcloud`; confirm the final public
repository name before publishing.

## 6. Store publication (Mochy's Bar Discord)

Mochy's store lists posts from the module forum in Mochy's Bar Discord
(`https://discord.gg/NTmqVphbRY`). The bot commands are:

- `/publishlink`: recommended for this pack when it is hosted on GitHub
  releases. Post a module-forum message containing the GitHub repository/release
  link and at least one picture, then run `/publishlink` on that message. The
  store installs/updates from the link so future releases flow through.
- `/publish`: publishes a message whose attachment is the pack/zip plus at
  least one picture (first picture becomes the store banner). Use this only if
  the store accepts attaching the `.mochypck` file directly; otherwise keep
  `/publishlink`.
- `/preview`: attach up to eight screenshots for the store page gallery.
- `/banner` and `/icon`: optional overrides using the message's first picture.
- `/modulepack`: only for one post bundling multiple modules; not needed for
  this single-provider pack.
- `/update` and `/chart` are maintained by the bot/moderators as described in
  the wiki; only official Mochy builds can open the store.

Prepare the thread title/body and assets from `docs/store/`:
`banner.png` (1200x600) and `preview-search.png` (clean device screenshot with
no account/profile/tokens). Do not submit until the owner approves and the
GitHub release is public.

## 7. Install, sign-in, logout and removal behavior

- **Install:** Mochy downloads/verifies the `.mochypck` and shows its community
  warning, signer fingerprint and exact requested hosts in the existing pack
  confirmation sheet. Installing does not enable SoundCloud
  (`enabledByDefault: false`).
- **Enable:** turn on SoundCloud in Settings -> Modules or Sources. Anonymous
  search and AAC-over-HLS playback work while signed out (`requiresAccount=false`,
  `worksSignedOut=true`).
- **Sign-in:** from the module/page or Import Sync. Mochy uses the approved
  exact hosts only (`https://soundcloud.com`, `https://secure.soundcloud.com`).
  The WebView session is reused only under that approval. Sign-in stores
  tokens/DataDome in Mochy's module storage, verifies `/me`, and refreshes
  tokens near expiry or after a 401.
- **Logout:** clears the module's tokens/profile/session cache and Mochy's
  WebView cookies for the exact approved origins. Removing the pack also clears
  its storage and approval record.
- **Update:** pack updates use the same `packId`; a changed signer or newly
  requested hosts require explicit review. Rebuild the signed `.mochypck` and
  publish a new `vX.Y.Z` release with that file asset.

## 8. Supported hosts

Authoritative list:
`soundcloud-pack/src/main/assets/mochy-domains.txt`.

- `api-v2.soundcloud.com`
- `api-auth.soundcloud.com`
- `soundcloud.com`
- `secure.soundcloud.com`
- `a-v2.sndcdn.com`
- `playback.media-streaming.soundcloud.cloud`
- `cf-hls-media.sndcdn.com`
- `cf-preview-media.sndcdn.com`
- `license.media-streaming.soundcloud.cloud`
- `i1.sndcdn.com`

No other host is allowed for module HTTP calls. Adding a host is a reviewable
security change.

## 9. Limitations and risk

- AAC-over-HLS and Widevine CENC playback only; FairPlay-only streams, Go+
  preview-only / 30-second SNIP streams and unsupported protected formats are
  rejected.
- No downloads/offline cache.
- Follow/unfollow is not included because Mochy has no existing UI surface for
  it.
- SoundCloud's website API, client id, token rotation and DataDome handling are
  unofficial, may change at any time, and may be subject to SoundCloud's terms
  of service; use your own account at your own risk.
- Community packs run sandboxed and require Android 8+ (8.1+ for split dex).

## 10. Troubleshooting

- **Pack rejected:** check `moduleApiVersion` is 5, the pack is signed with the
  configured community key, the APK has `assets/mochy-domains.txt`, and the
  build did not fall back to a debug keystore.
- **Signed-out search empty:** enable SoundCloud in Mochy; check the domain
  allowlist and that the pack is not disabled.
- **Sign-in blocked:** the pack's approval is bound to its current signer and
  exact host set. Re-open Mochy's pack confirmation/re-add the updated pack so
  the approved hosts/signer are recorded; never bypass by hardcoding hosts.
- **Songs unavailable:** the track may be FairPlay-only, a 30-second SNIP
  preview, region-restricted, or have no supported HLS/Widevine transcoding.
  Re-upload matching can fail for covers/remixes with different titles or
  durations.
- **Token/session expired:** log out/in again; if refresh fails repeatedly,
  clear SoundCloud's WebView session through Mochy's sign-out/re-sign-in flow.
  Do not paste tokens or cookies into logs or support posts.
