# MaterialYT

<p align="center">
  <strong>A native Material 3 client for YouTube and YouTube Music on Android 5.0+</strong>
</p>

<p align="center">
  <a href="https://github.com/x1colegal/MaterialYT/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/x1colegal/MaterialYT?display_name=tag&sort=semver"></a>
  <a href="CHANGELOG.md"><img alt="Changelog" src="https://img.shields.io/badge/Changelog-active-2EA44F"></a>
  <img alt="Android 5.0+" src="https://img.shields.io/badge/Android-5.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Material 3" src="https://img.shields.io/badge/UI-Material%203-6750A4">
  <a href="LICENSE"><img alt="MIT License" src="https://img.shields.io/badge/License-MIT-yellow.svg"></a>
</p>

MaterialYT combines YouTube, YouTube Music, Shorts, account-aware feeds, native playback, and Android Auto in one Jetpack Compose application. It uses YouTube's internal web responses, native SABR/UMP transport, OkHttp, and ExoPlayer. No YouTube Data API key is required.

The app renders its own native interface. Only Google sign-in is displayed through Android System WebView.

> [!IMPORTANT]
> MaterialYT is an independent project. It is not affiliated with, endorsed by, or sponsored by Google or YouTube. YouTube and YouTube Music are trademarks of Google LLC. YouTube's private interfaces can change without notice and may temporarily break extraction or account features.

## Highlights

- Native Material 3 interface for Android 5.0 and newer
- YouTube Home, History, search, channels, playlists, comments, and Community Posts
- YouTube Music Home, search, foreground playback, synchronized lyrics, comments, and Android Auto
- Vertical Shorts player with continuation-based recommendations
- Selectable **SABR**, **DASH**, and **HLS** transports for regular videos, Live streams, Shorts, and YouTube Music (with optional separate Live and YT Music transport overrides)
- Signed-in feeds, account actions, and YouTube History reporting without a Data API key
- Fullscreen, picture-in-picture, persistent miniplayers, and large buffering
- Responsive phone and tablet layouts, Android Auto, and legacy Android support

## YouTube

- Personalized Home feed for signed-in accounts
- History reading, watch-progress reporting, and individual `X` removal for Watch History and Search History entries (plus server-side "Clear all" search history)
- Resume partially watched History videos from YouTube's saved position
- Restart completed History videos from `00:00`
- Infinite Home and search pagination while YouTube provides continuations
- Infinite Recommended pagination in phone and tablet video players
- Search results for videos, channels, and playlists
- Channel pages with banners, authenticated Subscribe controls, **Home** (`Featured`, shelves, Shorts, Playlists), `Videos`, `Shorts` (vertical 9:16 grid), `Live`, and `Posts` tabs with continuous pagination (plus Private/Unlisted/Draft/Scheduled/Blocked videos with status badges on your own channel via YouTube Studio)
- **Subscriptions** feed (`Feed` + `Channels` list) and **Notifications** inbox (accessible from YouTube Home with unread count badge; full 3-dot menu with hide & channel opt-out actions, mark as read, and jump directly to videos, Shorts, channels, or posts while returning to Notifications on exit)
- Responsive playlist pages with playable queues, previous/next controls, and **Show unavailable** toggle to view and manage private/deleted videos
- Native comments and replies with pagination, posting, editing, deletion, reporting, and owner moderation (`Remove`) on videos, Shorts, and Community Posts
- Full Community Posts support: create/edit/delete posts, up to 10 photos, Text Polls, Image Polls, Quizzes (with explanations), Scheduled Posts, live poll/quiz voting with percentage bars, Like/Dislike reactions, fullscreen image viewer, reporting, and "Share in a Community Post" directly from the video player
- 3-dot action menus on Home, Search, Subscriptions, Channel, Playlist, and Shorts cards (`Save to Watch later`, `Save to playlist`, `Share`, `Not interested`, `Don't recommend channel`, `Hide`, and `Report`)
- Video details with description, views, likes, and publication date when available
- Authenticated Like, Dislike, and Subscribe actions
- Account channel and playlist access

The regular YouTube player keeps playing in a miniplayer while the user changes tabs. History resume is intentionally limited to regular videos; YouTube Music and Shorts always start from their normal playback position.

## YouTube Music

- Music-focused Home and search screens
- Persistent foreground playback service
- Played and buffered progress with seeking
- Timed lyrics when synchronized data is available
- Artwork-aware layouts and native metadata
- Authenticated Like and Dislike actions
- Native comments and replies with refresh, pagination, and posting
- Preferred MP4A or Opus audio codec
- Original audio selected by default, with manual track selection
- Android media notification and system Now Playing integration
- Miniplayer with play/pause, close, swipe-to-dismiss, and scrolling metadata
- Listening activity reported to the signed-in YouTube History

## Android Auto

MaterialYT exposes YouTube Music through Android's media browser APIs. Android Auto can browse available music, start playback, display artwork and metadata, and control the active session.

The music service requests media audio focus, runs as a foreground playback service, and keeps CPU and network access available during preparation and playback. Playback started from Android Auto continues when the phone is locked without requiring the MaterialYT activity to be opened first.

Availability of sideloaded media apps depends on the Android Auto version, phone, vehicle or head unit, and platform developer settings.

## Shorts

- Native vertical player without ExoPlayer's standard controller UI
- Continuation-based recommendation feed
- Automatic advance when the next recommendation becomes available
- Comments, channel navigation, playback settings, and video details
- Authenticated Like actions
- Audio-track selection and account History reporting
- Follows the configured transport (`SABR`, `DASH`, or `HLS`), matching regular playback

Shorts relies on frequently changing internal Reel endpoints. Temporary feed or continuation breakage is possible when YouTube changes those responses.

## Playback

- Native `WEB` + PoToken + `SABR/UMP` playback (recommended) alongside selectable `DASH` and `HLS` transports for regular videos, Live streams, YouTube Music, and Shorts
- `DASH` and `HLS` VOD playback use the `VISIONOS` client (cannot play Made for Kids videos), Live `HLS` uses `VISIONOS`, and Live `DASH` uses `ANDROID_VR` — all delivered through disk-backed progressive media sources (`classicdash` and `hlshero`) matching `sabrmodern`, with no silent fallback to `SABR`
- Optional **Separate Live transport** and **Separate YT Music transport** toggles in Settings with dynamic section labels
- Official WEB playback-attestation submission with serialized in-flight protection renewal
- In-session PoToken renewal while stream protection is pending, preserving SABR state and already buffered media
- One clean BotGuard runtime retry after a WebView initialization timeout
- Separate adaptive audio and video selection
- AVC, VP9, and AV1 video preferences
- MP4A and Opus audio preferences
- Resolution, frame rate, codec, and bitrate information
- Manual quality and playback-speed controls
- Automatic, hardware, or software decoding preferences
- Decoder recreation at the current position after supported runtime decoder failures
- Fullscreen immersive playback
- Android 8.0+ picture-in-picture with play/pause actions
- Automatic PiP when leaving an active regular video
- Display-aspect-aware PiP windows
- Disk-backed stream reassembly (`sabrmodern`, `classicdash`, `hlshero`) and large forward buffering

`WEB_REMIX` is used only for YouTube Music browsing, queues, lyrics, and music-specific account data. It is not a playback backend or fallback. MWEB is limited to non-playback surfaces that YouTube does not expose through desktop WEB, such as Saved Shorts discovery.

## Account integration

Google sign-in is completed on Google's HTTPS pages inside Android System WebView. MaterialYT then reuses the locally stored YouTube session cookies for authenticated internal requests.

A signed-in session enables features such as:

- Personalized Home and YouTube Music data
- Reading and updating YouTube History
- Account channel and playlists
- Community content and comments
- Additional metadata exposed only to the active account

MaterialYT does not request or store the Google password in its native UI. Clearing app storage removes local cookies, preferences, and the account session. If the session expires, the app asks the user to refresh sign-in instead of silently treating the account as logged out.

## Appearance and device support

- Material 3 with Jetpack Compose
- System, Light, Dark, and OLED Pure Black themes
- Multiple high-contrast Material color palettes
- Black status bar in Light mode
- Responsive phone and tablet layouts
- Tablet grids, navigation rail, responsive channel and playlist pages, and two-pane video and music players
- Legacy launcher resources for Android 5–7
- Adaptive launcher icons on modern Android versions

## Networking

MaterialYT uses OkHttp for backend and media traffic. The Settings screen provides two protocol modes:

- **HTTP/2** with HTTP/1.1 fallback
- **HTTP/1.1** only

Network protocol selection applies to backend and media requests.

## Technology

| Area | Implementation |
| --- | --- |
| Language | Kotlin and Java |
| Interface | Jetpack Compose and Material 3 |
| Playback | ExoPlayer 2.19.1 |
| Playback transports | Native SABR/UMP (recommended), DASH, and HLS |
| Networking | OkHttp 5 |
| Images | Coil |
| JavaScript challenges | yt-dlp EJS solver assets executed through J2V8 |
| Car integration | AndroidX Media browser service |
| Minimum SDK | API 21 / Android 5.0 |
| Target SDK | API 36 |

### Source layout

```text
app/src/main/java/com/x1colegal/materialyt/
├── AutoMusicService.kt       # Music playback, notification, and Android Auto
├── EjsChallengeSolver.kt     # Signature and n-challenge execution
├── HttpBackend.kt            # OkHttp and selectable HTTP modes
├── MainActivity.kt           # Compose UI, navigation, feeds, and players
├── MaterialYtApp.kt          # Application initialization
├── PlayerFactory.kt          # ExoPlayer and buffering configuration
├── SabrMediaFactory.kt       # SABR media sources for ExoPlayer
├── YouTubeRepository.kt      # Feeds, account data, metadata, and tracking
├── classicdash/              # Progressive DASH VOD & Live sessions and buffering
├── hlshero/                  # Progressive HLS VOD & Live sessions and buffering
└── sabrmodern/               # UMP parsing, SABR sessions, and buffering

sabr/                          # SABR protocol module
```

## Building

### Requirements

- JDK 17
- Android SDK Platform 36
- A configured Android SDK path
- Internet access for initial Gradle dependencies and pinned EJS assets

```bash
git clone https://github.com/x1colegal/MaterialYT.git
cd MaterialYT
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew --daemon :app:assembleRelease
```

The release APK is generated in `app/build/outputs/apk/release/`.

Release builds currently use the configured debug signing key. Fork maintainers should configure and protect their own release keystore before distributing builds.

## Known limitations

- YouTube's player clients, internal APIs, continuations, BotGuard challenges, and SABR messages are undocumented and can change at any time.
- Playback intentionally reports the original `WEB`/PoToken/`SABR` or `VISIONOS`/`ANDROID_VR` failure instead of silently falling back across transports; `DASH` and `HLS` may return `LOGIN_REQUIRED` in some situations, so `SABR` remains recommended.
- YouTube may temporarily report WEB stream protection as pending while playback attestation and a definitive content-bound PoToken replace the cold-start state. MaterialYT keeps the SABR session and its buffered media alive during that transition.
- Comments, lyrics, likes, audio tracks, playlists, and account metadata are shown only when YouTube exposes them to the current session.
- PiP requires Android 8.0 or newer.
- Codec and hardware-decoder availability depends on the device.
- Android Auto visibility for sideloaded builds depends on platform policy.
- Casting, downloads, and SponsorBlock are not currently implemented.

## Contributing

Issues and pull requests are welcome. Keep source code, user-facing text, documentation, commits, changelogs, and release notes in English.

A useful bug report includes:

- MaterialYT version
- Android and System WebView versions
- Selected network mode
- Selected quality, codecs, and decoder mode
- Sign-in state
- Reproducible video URL or ID
- Relevant logs with private account information removed

## License

MaterialYT is licensed under the [MIT License](LICENSE).

---

Developed with Antigravity + Codex — most of the project was developed with Codex.
