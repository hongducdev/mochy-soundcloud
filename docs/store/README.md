> **API 4:** The draft posts below describe the proposed API 5 integration. Do not publish them for 1.0.1. See the [current compatibility notes](../../README.md#mochy-api-4-compatibility).

# Mochy store publication kit

Status: **prepared, not submitted**. Do not post or publish until the GitHub
release is public and the owner approves.

## Recommended publication flow

Mochy's module browser reads posts in the **module forum of Mochy's Bar**
(https://discord.gg/NTmqVphbRY) that their makers publish. For this
`.mochypck` hosted on GitHub releases, the recommended flow is:

1. Push the repository and publish a non-draft, non-prerelease GitHub release
   (for example `v1.0.0`) with `mochy-soundcloud.mochypck` attached as a release
   asset. Check Mochy's add-by-GitHub flow works with the repo URL.
2. Open a post in the module forum. Use the title from the post text below.
3. In the post message include the GitHub repository/release URL, the store
   banner image (`docs/store/banner.png`), and a clean preview image
   (`docs/store/preview-search.png`). The forum/store requires at least one
   picture.
4. Run Discord's `/publishlink` command on that message (copy the message link
   or run it in the post). `/publishlink` is the command for modules added by
   link; Mochy's store reads the GitHub project and future releases update it
   from that link.
5. If the store accepts attaching the `.mochypck` file directly, `/publish` is
   the alternative: the message needs the pack file (`.mochypck`/zip) and at
   least one picture (the first picture becomes the store banner). Confirm the
   bot accepts the `.mochypck` attachment before choosing this route.
6. Optionally run `/preview` on a message with up to 8 clean screenshots for the
   store page gallery; `/banner` and `/icon` can override the store page
   artwork from the message's first picture.
7. Do not use `/modulepack`: that is only for posts bundling 2–10 modules and
   this pack is one provider. `/update` is for updating a message's attached
   zip; releases are picked up automatically from the `/publishlink` repo.

Mochy only opens the store in official builds. A debug/community build can
still test the `.mochypck` through Settings -> Modules -> module packs
(`.mochypck`) or by adding the downloaded file manually.

## Store listing metadata

- **Title:** SoundCloud Pack for Mochy
- **Pack id:** `com.mochyy.pack.soundcloud`
- **Provider id:** `soundcloud`
- **Author:** hongducdev
- **Category:** `sources` (Sources shelf)
- **Subcategory / row:** `stream` (plays songs)
- **Module flairs:** `Stream`, `Account` (Vietnamese: `Phát`, `Tài khoản`)
- **Capabilities:** audio, search, playlist, radio, account_sync, integration
- **Module API:** 4
- **Account:** not required for anonymous search/playback
  (`requiresAccount: false`, SoundCloud Guest)
- **Enabled by default:** no (`enabledByDefault: false`; user turns it on after
  installing)
- **Forum flairs:** do not claim `Player`, `Nav bar`, `Hi-Res`, `Must have` or
  `Minigame`; this is a source/stream pack, not lossless/hi-res. Let the
  category/row metadata place it.
- **Artwork:**
  - `docs/store/banner.png` — 1200x600 store banner
  - `docs/store/preview-search.png` — clean search preview screenshot
  - `pack-assets/icon.png` — 512x512 official square pack icon
- **License:** GPL-3.0; see repository `LICENSE`.
- **Repository:** `https://github.com/hongducdev/mochy-soundcloud` (confirm
  public repository name before submitting; push/release pending owner
  authorization).

## Ready-to-paste post text (English)

**Title:** SoundCloud Pack for Mochy — AAC/Widevine search, likes, playlists & sync

```text
SoundCloud Pack for Mochy

A community .mochypck that brings SoundCloud into Mochy's existing UI: Sources/search, the SoundCloud module page, account integration, Home shelves, Nhập nhạc / Import Sync and two-way sync. No new Mochy screens or mocks.

What it does
- Anonymous SoundCloud search and AAC-over-HLS playback (Widevine CENC when SoundCloud offers it)
- Sign in through Mochy's existing WebView for profile, likes/unlike, playlists (read/create/rename/add/remove), listening history, personalized Home shelves, related tracks, recommendations/radio and integration search
- Resolve and import SoundCloud links; Nhập nhạc lists SoundCloud playlists/liked songs with resync
- Two-way sync for likes, playlists and history when enabled/configured
- Vietnamese and English module labels and flairs; official square pack icon
- Community pack runs in Mochy's sandbox and only reaches its declared hosts; installing leaves SoundCloud switched OFF until you enable it

Requirements and install
1. Mochy build with module API 5 (Settings -> Modules -> module packs (.mochypck) available)
2. Download mochy-soundcloud.mochypck from the latest release:
   https://github.com/hongducdev/mochy-soundcloud/releases
   or add the GitHub project link in Mochy's existing module pack flow
3. Review the community warning, signer fingerprint and requested hosts, add the pack, then switch SoundCloud on in Settings -> Modules (or Sources)
4. Anonymous search/playback works signed out. Sign in from the SoundCloud module or Import Sync to use likes, playlists, history and sync. The pack's exact hosts are approved through Mochy's existing pack confirmation; signing out clears its browser session.

Limits
- No downloads or offline cache
- FairPlay-only streams, 30-second SNIP previews and preview-limited Go+ streams are not supported; playback uses AAC HLS and Widevine CENC when available
- Follow/unfollow is not included (Mochy has no existing UI for it)
- Unofficial SoundCloud web API and DataDome handling can change and may be subject to SoundCloud's terms; not affiliated with or endorsed by SoundCloud. Use at your own risk
- Privacy/security details and the 10-host allowlist: docs/PRIVACY_AND_SECURITY.md in the repo. No analytics or trackers

Feedback/issues: GitHub issues on the repository. Please never post tokens, cookies or account credentials.
```

## Vietnamese post text

**Tiêu đề:** SoundCloud Pack cho Mochy — tìm kiếm, phát AAC/Widevine, thích, playlist & đồng bộ

```text
SoundCloud Pack cho Mochy

Gói module cộng đồng .mochypck mang SoundCloud vào đúng giao diện Mochy đang có: Sources/tìm kiếm, trang module SoundCloud, tích hợp tài khoản, Home shelves, Nhập nhạc / Import Sync và đồng bộ hai chiều. Không thêm màn hình hay giao diện mới.

Tính năng
- Tìm kiếm SoundCloud ẩn danh và phát AAC qua HLS (Widevine CENC khi SoundCloud hỗ trợ)
- Đăng nhập qua WebView sẵn có của Mochy để xem hồ sơ, thích/bỏ thích, playlist (xem/tạo/đổi tên/thêm/xóa), lịch sử nghe, Home shelves cá nhân hóa, bài liên quan, gợi ý/radio và tìm kiếm tích hợp
- Xử lý và nhập liên kết SoundCloud; Nhập nhạc liệt kê playlist/bài đã thích của SoundCloud và hỗ trợ đồng bộ lại
- Đồng bộ hai chiều cho bài thích, playlist và lịch sử khi bật/cấu hình
- Nhãn và flair tiếng Việt/tiếng Anh; icon vuông chính thức của gói
- Gói cộng đồng chạy trong sandbox của Mochy, chỉ gọi các host đã khai báo; cài xong SoundCloud mặc định TẮT, người dùng tự bật

Yêu cầu và cách cài
1. Bản Mochy có module API 5 (mục Cài đặt -> Module -> module packs (.mochypck))
2. Tải mochy-soundcloud.mochypck từ bản phát hành mới nhất:
   https://github.com/hongducdev/mochy-soundcloud/releases
   hoặc thêm liên kết GitHub trong luồng module pack sẵn có của Mochy
3. Xem cảnh báo gói cộng đồng, dấu vân tay khóa ký và các host được yêu cầu, thêm gói rồi bật SoundCloud trong Cài đặt -> Module (hoặc Sources)
4. Tìm kiếm/phát ẩn danh hoạt động khi chưa đăng nhập. Đăng nhập từ trang module SoundCloud hoặc Nhập nhạc để dùng bài thích, playlist, lịch sử và đồng bộ. Host chính xác được duyệt qua xác nhận gói sẵn có của Mochy; đăng xuất sẽ xóa phiên trình duyệt của gói.

Giới hạn
- Không tải xuống/nghe offline
- Không hỗ trợ luồng chỉ FairPlay, đoạn nghe thử SNIP 30 giây hay Go+ giới hạn preview; phát qua AAC HLS và Widevine CENC khi có
- Không có theo dõi/hủy theo dõi (Mochy chưa có giao diện cho tính năng này)
- API web SoundCloud và DataDome là không chính thức, có thể thay đổi và có thể thuộc điều khoản sử dụng của SoundCloud; không liên kết hay được SoundCloud xác nhận. Tự chịu rủi ro khi dùng
- Chi tiết quyền riêng tư/bảo mật và danh sách 10 host: docs/PRIVACY_AND_SECURITY.md trong repo. Không có analytics/tracker

Góp ý/lỗi: mở issue trên GitHub của repo. Vui lòng không gửi token, cookie hay thông tin đăng nhập.
```
