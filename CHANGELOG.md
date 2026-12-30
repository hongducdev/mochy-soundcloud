# Changelog

## 1.0.1

- Support stock Mochy API 4 with separate `SoundCloud` (account) and `SoundCloud Guest` (public playback) providers.
- Bundle the official SoundCloud orange icon (`pack.json` `icon`) and give `SoundCloud Guest` a distinct monochrome cloud icon via `ModuleArt`.
- Accept OAuth and Bearer authorization from declared HTTPS origins in Mochy API 4, include `api-v2.soundcloud.com` in `sessionOrigins`, and verify the profile before saving.
- Preserve likes and playlist metadata independently of playback eligibility, and check the mixed likes feed when track likes fall short of the profile count.
- Improve track matching: exclude unsolicited Flip versions, keep full core title in queries for compound ` - ` / `|` titles, fold Vietnamese `đ`/`Đ` → `d`, and match recent SoundCloud IDs across ±1s / missing duration with search fallback.
- See README for account and discovery limitations on API 4.

## 1.0.0 (first standalone community pack)

### Added

- Standalone SoundCloud source and account module (`SoundCloudModule`) packaged as
  `com.mochyy.pack.soundcloud` for Mochy module API 5.
- Anonymous catalog search and AAC-over-HLS playback, including Widevine CENC
  playback and re-upload matching for songs that are not on SoundCloud directly.
- WebView sign-in capture for `oauth_token`, `oauth_refresh_token` and DataDome
  values; JWT expiry tracking, proactive refresh near expiry and one retry after
  a 401; session verification through `/me`.
- Likes/unlike, playlist read/create/rename/add/remove, listening history,
  personalized Home shelves, recommendations/radio, related tracks, integration
  search, link copying/parsing/resolving/matching, and SoundCloud link import.
- Nhập nhạc / Import Sync support via `ServiceIntegrationModule` (liked tracks,
  playlists, resync) and two-way sync participation through the app's sync engine.
- Vietnamese and English module labels, flairs, descriptions and sign-in copy
  chosen from the device locale; official square SoundCloud icon as the pack icon.
- Generic API 5 integration: `SignInSpec.cookieOrigins` with exact-origin consent
  bound to pack id/signer/hosts, `CatalogSourceModule`, `SourceModule.worksSignedOut`,
  `ServiceIntegrationModule.linkHosts`/`matchTrackId`, and explicit
  `contributesExtraHomeShelves` opt-in.
- Release signing guard: release tasks require externally configured pack signing
  properties and fail instead of falling back to a debug key.

### Fixed during pre-release review

- Like and playlist writes now use canonical numeric track IDs, not permalink
  slugs, including recommendations/radio paths.
- Playlist writes refuse missing, partial or mismatched playlist fetches and keep
  existing duplicate entries without inventing or dropping songs.
- Link resolution only forwards exact declared hosts and never private URLs to
  unrelated modules.
- Pack installs leave the module disabled by default (`enabledByDefault: false`).
- Exact allowlisted host list (`assets/mochy-domains.txt`) covers the real API,
  auth, CDN, playback, license and artwork endpoints.

### Known limitations

- No downloads or offline caching.
- No follow/unfollow social actions: Mochy has no existing UI surface for them.
- FairPlay-only streams, 30-second SNIP previews and preview-limited Go+ streams
  are rejected; Widevine CENC and plain AAC HLS are supported when SoundCloud
  offers them.
- SoundCloud's web API, client id, token refresh and DataDome behavior are
  unofficial and can change or break; this pack is not affiliated with or
  endorsed by SoundCloud.
- Requires a Mochy build with module API 5. API 4 standalone modules and API 4
  packs keep loading on API 5 runtimes, but an API 4 runtime rejects this pack.
