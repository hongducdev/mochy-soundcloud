# Privacy and security

## Scope

This repository is a community Mochy module pack. It runs inside Mochy's
community-pack sandbox and talks to SoundCloud on the user's behalf. It is not
affiliated with, endorsed by, or sponsored by SoundCloud.

## What the pack can see and send

- **Catalog requests:** search queries, track/playlist/user IDs and links the
  user opens in Mochy (for example a SoundCloud share URL).
- **Playback:** SoundCloud stream URLs, transcoding metadata and, for protected
  tracks, the Widevine license request/challenge sent directly to SoundCloud's
  license endpoint.
- **Account (only after an explicit sign-in):** the SoundCloud profile, likes
  count, playlists, liked tracks, listening history and recommendations needed
  for Mochy's existing account, Home, Import Sync and two-way sync screens.
- **Sign-in:** SoundCloud's sign-in page runs in Mochy's existing WebView.
  After approval, Mochy hands the pack the cookies from the exact approved
  origins (`https://soundcloud.com` and `https://secure.soundcloud.com` for
  this pack) while the page is open. The pack reads `oauth_token`,
  `oauth_refresh_token` and `datadome` values and ignores other cookies.
  The WebView page itself loads SoundCloud's site resources and may run
  SoundCloud/DataDome challenge scripts and set their cookies under Mochy's
  WebView policy.

## Network destinations

The pack declares exactly these hosts in
`soundcloud-pack/src/main/assets/mochy-domains.txt` (one per line):

- `api-v2.soundcloud.com` — catalog, account, playlists, likes, history
- `api-auth.soundcloud.com` — SoundCloud auth/refresh endpoints
- `soundcloud.com` — public site pages and sign-in
- `secure.soundcloud.com` — sign-in/account pages
- `a-v2.sndcdn.com` — public SoundCloud web-player scripts for client id
- `playback.media-streaming.soundcloud.cloud` — HLS playback
- `cf-hls-media.sndcdn.com` — HLS media segments
- `cf-preview-media.sndcdn.com` — preview/fallback media segments
- `license.media-streaming.soundcloud.cloud` — Widevine license acquisition
- `i1.sndcdn.com` — artwork/profile images

There are no analytics, telemetry, advertising or tracker SDKs in this pack,
and the pack does not use any other network destination. Requests go through
Mochy's `ModuleHost.http` bridge, which enforces the community pack's declared
host list and sandbox.

## Token and data storage

- Tokens, DataDome values and SoundCloud account metadata are stored through
  Mochy's module storage (`ModuleHost.storage`), not in the pack APK or this
  repository. For a community pack Mochy seals storage values in its app
  storage/sandbox; tokens are never written to logs by the pack (it redacts
  known secrets before logging).
- The pack does not bundle a web server, native library, advertising key or
  hardcoded user token. Never send tokens, cookies or credentials in issues,
  screenshots or logs.
- Signing out clears the pack's stored tokens/profile/session cache and Mochy
  clears the WebView cookies for the module's exact origins. Removing the pack
  also removes its storage and revokes its recorded origin approval.
- Installing a community pack requires approval in Mochy's existing pack
  confirmation flow, which shows the requested hosts. Approval is bound to the
  pack id, the APK signer certificate digest and the exact host set; a different
  key or expanded host set requires fresh review.

## Community-pack sandbox caveat

A community pack is not Mochy's own code. Mochy runs it in Android's isolated
process sandbox with no direct file/key access and mediates its HTTP calls.
The pack can still see the songs, queries and account data Mochy asks it to
handle, so only install packs whose source/author you trust. See Mochy's own
privacy policy and module documentation for how Mochy handles local data.

## Support and contact

- Source, issues and release notes: configured repository
  `https://github.com/hongducdev/mochy-soundcloud` (owner must confirm the
  public repository before store publication).
- Mochy's Bar Discord: `https://discord.gg/NTmqVphbRY` (community module forum).
- Do not paste OAuth tokens, cookies or account credentials in support
  messages; include app/pack version, Android device model and redacted logs.

## License and attribution

This pack and its module are licensed under GPL-3.0 (see `LICENSE`). Mochy
Music is by realidkroo (https://github.com/realidkroo/mochy-music), itself a
fork of ViviMusic built on Metrolist. SoundCloud module and pack integration by
hongducdev. SoundCloud names, logos and the official square icon belong to
SoundCloud and are used only to identify the service this pack connects to.
