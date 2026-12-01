<h1 align="center">OLTN Mobile</h1>

<p align="center">
  <b>A native Android client for OLTN and the fediverse.</b><br>
  Dark-first, fast, accessible and built directly on Mastodon-compatible APIs.
</p>

<p align="center">
  <a href="https://github.com/olanta/OLTNM/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/olanta/OLTNM/actions/workflows/ci.yml/badge.svg"></a>
  <a href="https://github.com/olanta/OLTNM/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/olanta/OLTNM?label=release&color=3DDC97"></a>
  <a href="https://github.com/olanta/OLTNM/blob/main/LICENSE"><img alt="License" src="https://img.shields.io/github/license/olanta/OLTNM?color=3DDC97"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC97?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white">
</p>

---

## Screens

<p align="center">
  <a href="docs/screens/home.png"><img src="docs/screens/home.png" width="23%" alt="OLTN Mobile timeline"></a>
  <a href="docs/screens/compose.png"><img src="docs/screens/compose.png" width="23%" alt="OLTN Mobile composer"></a>
  <a href="docs/screens/more.png"><img src="docs/screens/more.png" width="23%" alt="OLTN Mobile navigation menu"></a>
  <a href="docs/screens/settings.png"><img src="docs/screens/settings.png" width="23%" alt="OLTN Mobile appearance settings"></a>
</p>

<p align="center">
  <sub>Timelines · Composer · Navigation · Appearance</sub>
</p>

## Why OLTNM

OLTN Mobile talks directly to your instance. There is no OLTN backend, no
analytics, no tracking and no external scripts. Your session and timeline cache
remain on your device, and optional network features are limited to the
instance, GIPHY and Google Translate when you explicitly use them.

## Features

### Timelines and discovery

- Home, Local, Federated, remote instance timelines, hashtags, lists,
  bookmarks, favourites and mentions.
- Cache-first timeline loading with background refresh and stale-request
  cancellation.
- Grouped notifications for favourites, boosts and follows, with an individual
  notification view.
- Language-based discovery with 38 languages and curated seed accounts.
- Search across accounts, hashtags and posts.

### Posting

- Text, content warnings, visibility, sensitive media and up to four
  attachments with alt text.
- Quote posts with approval policy, preview and removal.
- Polls, scheduling, automatic threads and local drafts.
- Fenced-code-to-image, whole-draft text-to-image, translation,
  Unicode/instance emoji picker and GIPHY.
- Mention autocomplete that includes all reply participants.

### Media

- Full-screen gallery with horizontal swiping between attachments.
- Position counter, media descriptions and in-app quote navigation.
- Download images, videos and audio directly to the device Downloads folder.

### Safety and control

- Moderation center for follow requests, muted accounts and blocked domains.
- Mute, unmute, block and unblock directly from profiles.
- Filters with contexts and hide/warn actions, applied to timelines, profiles
  and notifications.
- Announcements, followed tags and block/report actions.
- Automated cleanup of old posts with configurable rules.

### Craft

- OLTN design system: Space Grotesk, Atkinson Hyperlegible, glass surfaces,
  custom controls and the animated OLTN mark.
- Dark, light and system themes with five accent colours.
- Text size, font family and text colour accessibility settings.
- English and Brazilian Portuguese.
- Newsletter with trending links and configurable sources.

## Download

Signed APKs and SHA-256 checksums are published on
[GitHub Releases](https://github.com/olanta/OLTNM/releases/latest).

Download the APK for the latest version, then install it:

```bash
adb install -r OLTNM-<version>.apk
```

The release package is `app.oltnm`, so it can be installed alongside the debug
build (`app.oltnm.debug`). Android 8.0 or newer is required.

## Build from source

### Requirements

- JDK 17 or newer.
- Android SDK with platform 36 and build-tools 36.0.0.
- Android Studio (recommended) or the SDK command-line tools.
- `make` for the shortcuts in the `Makefile`.
- A device or emulator running API 26 or newer.

On Windows, the Makefile detects Android Studio's SDK and bundled JDK. If yours
are in a custom location, set `ANDROID_HOME` and `JAVA_HOME` (or `sdk.dir` in
`local.properties`). The Gradle wrapper is included, so a global Gradle install
is not required.

### Quick start

```bash
make doctor      # show SDK, Java, AVD and adb versions
make sdk         # install platform 36 and build-tools 36.0.0 if missing
make build       # debug APK
make test        # JVM unit tests
make validate    # build + tests + ktlint + Android lint
```

Run on a connected device:

```bash
make run
```

Or start an emulator and do everything in one command:

```bash
make emulator    # cold boot, wait, install and launch
make emojis      # regenerate Unicode emoji data
```

`make help` lists every available target. The debug APK is written to
`app/build/outputs/apk/debug/app-debug.apk`.

## Architecture

- **UI:** Jetpack Compose, Material 3 and a small custom navigation stack.
- **State:** one ViewModel per screen, immutable UI state and `StateFlow`.
- **Data:** OkHttp, kotlinx.serialization and direct Mastodon-compatible APIs.
- **Images:** Coil 3 with GIF support.
- **Storage:** app-private preferences for sessions, drafts, settings,
  timelines and the timeline cache.

See [CONTRIBUTING.md](CONTRIBUTING.md) for architecture details, conventions and
step-by-step recipes.

## Versioning

OLTN Mobile follows [Semantic Versioning 2.0.0](https://semver.org/).
`versionName` is the SemVer source of truth; `versionCode` is a separate
monotonically increasing Android update counter.

The current release is **1.6.0** (`versionCode = 12`).

## Contributing

Contributions are welcome. Please read
[CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request, and run
`make validate` before submitting changes.

## License

MIT. See [LICENSE](LICENSE).
