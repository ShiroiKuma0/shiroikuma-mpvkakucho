# shiroikuma-mpvkakucho

**白い熊 mpv拡張** — a fork of [mpvEx](https://github.com/marlboro-advance/mpvEx) (Apache-2.0), a
Jetpack-Compose video player built on mpv-android (itself forked from mpvKt). Package
`shiroikuma.mpvkakucho`, label **"白い熊 mpv拡張"**, installable side-by-side with stock mpvEx.

## Branch & remote model (same as the sister forks)

- `origin` = `git@github.com:ShiroiKuma0/shiroikuma-mpvkakucho.git` (ssh) — our fork.
- `upstream` = `https://github.com/marlboro-advance/mpvEx.git` (https, fetch only — its push
  address is the dummy `DISABLED`).
- **`master`** mirrors `upstream/master`. Fast-forward only — no fork work ever lives here.
- **`custom`** carries all our work, rebased onto `master` on each upstream sync. **All development
  happens on `custom`**, and it is the GitHub default branch.
- **Do not rename the `app.marlboroadvance.mpvex` code namespace** — only the installed
  `applicationId` differs (`shiroikuma.mpvkakucho`). Renaming would make every rebase a
  mass-conflict.

## Sync, commit, release

Sync, commit and release are the global skills “up”, “c” and “p”, with this repository’s sheet
`~/.claude/skills/up/repos/shiroikuma-mpvkakucho.md`. There are no local skills.

## Build, versioning, signing

- **Build env (this machine):** default `java` is JDK 11 (can't run modern Gradle). Always:
  `export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ANDROID_HOME=/home/shiroikuma/android-sdk`.
- **Build:** `./gradlew buildApk` (release, signed; copies the APK to `~/tmp` and raises
  `BUILD_NUMBER` and `FORK_VERSION_CODE`). Fast dev iteration: `./gradlew :app:assembleStandardDebug`
  (no R8; the debug variant has `applicationIdSuffix = ".debug"` so it installs alongside the
  release build).
- **Native stack:** mpv + FFmpeg come prebuilt as upstream's Maven Central artefact
  `io.github.marlboro-advance:mpv-android` (`1.0.0` since upstream 1.3.1; version in
  `gradle/libs.versions.toml` → `mpv-android`) — **no NDK toolchain work**, no submodules. Upstream
  1.3.1 deleted the old checked-in `app/libs/mpv-android-lib-v0.0.1.aar`; the first build after a
  bump needs network to fetch it.
- **Toolchain:** Gradle 9.6.0, AGP 9.4, Kotlin 2.3.20, JVM target 17, compileSdk 37, targetSdk 36,
  minSdk 26 (android-37 platforms are installed in `~/android-sdk`). Room + KSP, Koin DI, Compose Navigation3.
- **Own version numbering** (白い熊, 2026-12-19; upstream is dormant): the version is ours alone,
  `<APP_VERSION>+<BUILD_NUMBER, 3 digits>` (`2.0.0+000`). The global **`own-versioning`** skill
  applies: **before every build the version step is proposed and 白い熊 confirms it — no build
  without that.** `APP_VERSION` (`gradle.properties`) is raised only on a confirmed step, and
  `BUILD_NUMBER` goes back to 0 with it; otherwise every build raises `BUILD_NUMBER`.
  **The `versionCode` is `FORK_VERSION_CODE`**: a plain number, one higher with every build, never
  reset. The counter is zero-padded to three digits in the name only; it stays a plain int in
  `gradle.properties`.
- **Upstream's `versionCode`/`versionName` literals in `app/build.gradle.kts` stay byte-identical
  to upstream** and no longer make our version. Upstream's version and the base commit (merge-base
  of `HEAD` and `master`) reach the app as `BuildConfig.UPSTREAM_VERSION` / `UPSTREAM_PIN` and are
  shown only in the “About this app” block and the changelog. A sync with upstream (“up”) stays
  possible when 白い熊 asks; it changes neither our version nor the counter.
- Published tags keep their old forms (`1.2.9+4`, `1.2.9+5`, `1.2.9+8`, `1.3.1+001`, and the pinned
  `1.3.1+2026-09-25.12-07.g2afbe2fd+001` / `+007`) — **never retag what is published**.
- **Single-ABI arm64-v8a.** Upstream enables ABI **splits** (4 ABIs + universal APK) plus an
  `androidComponents` block that multiplies each output's versionCode by 10 and adds a per-ABI
  digit. The fork **disables splits and deletes that block**, so exactly one APK is produced and the
  versionCode is exactly `FORK_VERSION_CODE`. **Never restore either** while
  resolving a rebase conflict.
- **Flavors:** upstream ships `standard` / `playstore` / `fdroid`. We build **`standard`** (full file
  access + in-app updater); `buildApk` targets `assembleStandardRelease`.
- **APK filename:** `shiroikuma-mpvkakucho_<versionName>_arm64-v8a.apk`. AGP 9 removed the legacy
  `applicationVariants` API the sister forks use to rename build outputs, so the house name is
  applied by the `buildApk` copy step rather than by renaming inside `build/outputs/`.
- **Signing:** release signed from the **gitignored** `keystore.properties`
  (`keystore.properties_sample` documents the keys) → `~/.android-keystores/shiroikuma-mpvkakucho.jks`
  (alias `mpvkakucho`). Password recorded in `~/〇/[666] 私資料/[666][27] 暗号/android-keystores.org`
  (jks backup in `android-keystores/` next to it). Losing both loses the signing identity.
  Upstream has **no** local signing config at all (its CI signs with `apksigner` from a repo secret),
  so the entire `signingConfigs` block is ours; it tolerates a missing `keystore.properties` (the
  release APK then simply comes out unsigned).
- **`gradlew` executable bit:** upstream tracks `gradlew` as mode `100644`, so a fresh clone cannot
  run it. Our `custom` branch marks it `100755`. If a rebase reverts the mode, `chmod +x gradlew`.
- **Delivery:** APK to `~/tmp`, then the global after-build skill pushes it to the phone;
  **白い熊 installs from the on-device file manager** (never `adb install`).

## Working rules (override harness defaults where noted)

- **No `Co-Authored-By: Claude` / "Generated with Claude" trailer** in commits or PR bodies — end
  the message at the last line of the body. (Overrides the harness default; global rule in
  `~/.claude/CLAUDE.md`.)
- **Commit subjects:** plain descriptive summary, no prefix.
- Fork changelog notes go to `CHANGELOG-shiroikuma.md` only.
- `git push` / `gh` / `scp` need `~/.ssh` and `~/.config/gh`, which the command sandbox blocks — run
  those with `dangerouslyDisableSandbox: true`. **Any write under `~/git` needs it too** (the
  sandbox only grants write access to the scratch dir and `~/tmp`).

## Fork identity (the standing customization layer)

| What | Value | Where |
| --- | --- | --- |
| App id | `shiroikuma.mpvkakucho` | `app/build.gradle.kts` → `val packageName` |
| Namespace | `app.marlboroadvance.mpvex` (**never rename**) | `app/build.gradle.kts` → `android.namespace` |
| Label | `白い熊 mpv拡張` | `app_name` in `app/src/main/res/values/strings.xml` |
| Icon | black-yellow traced mark (yellow `#FFFF00` line-art on black) | `mipmap-*/ic_launcher*`, `mipmap-anydpi-v26/`, `drawable/ic_launcher_foreground.xml` |
| Version logic | `shiroikumaBuild`, `shiroikumaVersionCode`, the pin (`upstreamPin`), the fork version block + `buildApk` task | `app/build.gradle.kts` |
| Signing | `keystore.properties` (gitignored) → `~/.android-keystores/shiroikuma-mpvkakucho.jks` | `app/build.gradle.kts` |
| Single ABI | `abiFilters += "arm64-v8a"` + `splits.abi.isEnable = false` | `app/build.gradle.kts` |
| Updater target | `ShiroiKuma0/shiroikuma-mpvkakucho` releases | `utils/update/UpdateFeature.kt` |

The in-app updater (`standard` flavor, `ENABLE_UPDATE_FEATURE=true`) points at **our** releases, not
upstream's. That is deliberate: upstream builds are signed with a different key and could never
install over ours, so offering them as "updates" would be both broken and wrong branding. The
release tag is the `versionName` verbatim (no `v` prefix) and is what the updater compares against,
so the two must stay in step. `UpdateFeature.isNewerVersion` is **ours**: upstream split on `.`
alone, so `"1.2.9+1"` yielded `"9+1"` → `0` and every fork build compared equal to every other.

It reads all three published forms — own (`2.0.0+000`), pinned
(`1.3.1+2026-09-25.12-07.g2afbe2fd+007`) and unpinned (`1.3.1+001`) — and compares the leading
version component-wise, then the pin's timestamp (none counts as oldest), then the counter **as a
number** (`toIntOrNull()`, so `"009"` is `9`). Every own version stands above every older one through
its first number; if this parser is ever rewritten, keep that order and keep the counter numeric.

## The black-yellow theme (a standing fork requirement)

**The house look must be ON BY DEFAULT** — a fresh install is black-and-yellow with no user action.
Pure black `#000000` with pure yellow `#FFFF00` (**not** Material's amber `#FFEB3B`).

| What | Where |
| --- | --- |
| `AppTheme.Shiroikuma` — listed first, its own explicit `shiroikumaColorScheme()` | `ui/theme/AppTheme.kt` |
| Defaults: `appTheme = Shiroikuma`, `darkMode = Dark`, `amoledMode = true` | `preferences/AppearancePreferences.kt` |
| `controlColor` (player button tint) = yellow | `ui/theme/Color.kt` |
| Player overlay content colour | `ui/player/controls/PlayerControls.kt` |
| Window theme pinned dark, black `windowBackground` | `res/values/themes.xml` |

Two rules make the scheme render correctly, and both are easy to undo by accident:

- **Every `*Container` role is a flat near-black surface, never a low-alpha accent.** Upstream's
  generic `getDarkColorScheme()` builds containers as `primaryDark.copy(alpha = …).compositeOver(…)`
  — with yellow over black that composites to **olive**. That is why the house theme bypasses those
  builders entirely instead of just supplying colours to them.
- **`surfaceTint` is `Color.Transparent`**, so Material's tonal-elevation overlay never pulls a
  surface back toward the accent.

Alpha yellow *is* correct for outlines — as a stroke over black it reads as the intended dim-yellow
divider, not a muddy fill. The theme deliberately has **no light variant**; all three getters return
the same scheme. Other themes keep upstream's behaviour untouched.

## The 白い熊 mpv拡張 UI page (`shiroikuma/`)

The whole house layer lives in one package, `app/src/main/java/app/marlboroadvance/mpvex/shiroikuma/`,
so it survives upstream rebases as a self-contained unit:

| File | Role |
| --- | --- |
| `ShiroikumaUiPrefs.kt` | Every settable attribute + the persisted store, external-font import/list/delete/render, recent-colour swatches |
| `ShiroikumaTheme.kt` | Builds the live `ColorScheme` + `Typography` from those prefs |
| `ShiroikumaUiScreen.kt` | The page itself, its pickers, and the Export/Import panel + dialogs |
| `ShiroikumaBackup.kt` | The category ZIP: export/import core, SAF directory, latest-export query |
| `AutomationAuth.kt` / `StateExportReceiver.kt` | The 保存復元 automation contract — the gate, and §1's broadcast half |
| `AutomationProvider.kt` / `AutomationDataService.kt` / `AutomationCallers.kt` / `AutomationJobs.kt` | The v2 data door: describe/export/import/cancel over a caller-supplied file descriptor |
| `ScreenState.kt` | The provider method `screen_state` — the video on the screen and its position, as a link — and the taking of that link |

**Page conventions (kxkb style — keep them).** Headings are big, bold, accent-coloured and
underlined **only as wide as their own text** (`IntrinsicSize.Min`), each preceded by a thin
full-width hairline. Items indent one step per level (`indent(level)`), sub-headings included, and
row padding stays **tight** — the only generous space is above a section heading. Every group has a
live preview. Colour pickers are **RGBA** (four sliders) with one-click prefilled swatches above.
Every size is a slider, and border/thickness/roundness sliders reach **0**.

Reached from Settings → 白い熊 mpv拡張 UI, and by **long-pressing the settings cog** on any browser
screen (`BrowserTopBar.onSettingsLongClick` — an `IconButton` has no long-press, so the cog is a
`combinedClickable` box).

**The page's knobs really drive the app**, not just the previews: the scheme and typography feed
`MpvexTheme`, and the player reads control tint (`ui/theme/Color.kt`'s `controlColor`, now a
`@Composable` read), seekbar played/buffered/track (`Seekbar.kt`), button size + gap
(`PlayerControlsLandscape.kt`) and overlay dim (`PlayerControls.kt`). If you add a knob, wire it —
a setting that only moves its own preview is a bug.

**Export/Import.** One ZIP per export, `shiroikuma-mpvkakucho_<stamp>.zip`, `manifest.json` + one
JSON per category + `fonts/`. Import **merges** and skips absent categories. The dialog chain is
specified: success (export OK, or import "Later") closes the info dialog, the panel **and** the UI
page; failure closes only the info dialog. The "no directory set" message is **red** until a
directory is chosen. The export core is headless-callable so the page and `StateExportReceiver` are
two thin callers over the same code — never duplicate export logic in the receiver.

**Automation (contract v2).** Master switch **default ON**, 「Use authorization token?」 **default
OFF**, and the token row shown **only** while that is on — all three **inside** the Export/Import
section. Both checks live in one place, `AutomationAuth.refuse()`; a token sent to an app that does
not require one is **ignored, never refused**. Replies are plain broadcasts with
`FLAG_INCLUDE_STOPPED_PACKAGES` — never a binder, never the ordered-broadcast result (EMUI severs
both) — and the manifest `<queries>` block is what stops `setPackage()` failing silently on Android
11+. Progress carries **real counts, never a percentage**. The token prefs file is deliberately
absent from the export.

**The data door** (`AutomationProvider` / `AutomationDataService` / `AutomationCallers` /
`AutomationJobs`) is how 応用管理 backs this app up *with its data* and restores it onto a wiped
phone. Exported provider, no permission: the caller is checked by **exact package name (never a
prefix)**, uid cross-check, and a **pinned signing certificate**. The payload moves through a
caller-supplied `ParcelFileDescriptor` — `dup()`ed before it leaves the binder call, closed in a
`finally` — and the work runs in a foreground service, never in the call. **`import` exists only
here**, never as a broadcast action: the receiver is exported with no permission, so an import there
would let any app on the phone wipe every watch position and playlist. `describe`'s `contains` must
keep saying that **video files are not included** — this app's data is state, not media, and 応用管理
sizes the backup from that list.

**`screen_state`** (`ScreenState.kt`; 自由作業盤 asks it at a screenshot, contract in
`~/git/shiroikuma-jiyusagyoban/docs/enriched-screenshots.md`). Same provider, same caller check, no
argument. While the player is in front with a video loaded, playing or paused, it answers a flat
bundle of strings: `result` = `OK`, `kind` = `video`, `title` (what the controls show) and `url`.
Otherwise `result` = `ERROR:<why>`, which means “no link”, never a fault:

- `no video on the screen` — no player in front, nothing loaded, or **sound alone** (a memo is not
  a video);
- `this video has no address that lasts` — a file of one of this app's network connections (SMB,
  FTP, WebDAV: it plays through an address of the player's own) or one known only by a `content://`
  address;
- `busy` — the main thread did not answer within 1.5 s. `call()` arrives on a binder thread and the
  player is read on the main thread.

The link is `shiroikuma-mpvkakucho://open?file=<path>&t=<seconds>` for a file on the phone and
`shiroikuma-mpvkakucho://open?url=<address>&t=<seconds>` for a stream — the stream's address
travels **inside** our link, never with a `t` added to it, which would go to somebody else's
server. `PlayerActivity` takes the link (`ACTION_VIEW`, own intent filter, **not** `BROWSABLE`),
turns it into the intent it always understood and starts at `t`; **the link's place wins over the
saved watch position**, once (`startedAtLink`). A file that is gone, or a link that names nothing,
gives the toast “File no longer exists” — and closes the player only where the link started it.
While a cast runs the position is the TV's. `author`, `language` and `private` are not sent: a
file has no channel, the language of a video is not known, and this app has no private mode.
**Nothing is recorded** — no list of what was asked or watched.

## Cast (`shiroikuma/cast/`)

**One video on one TV, started from the player's Cast button** (`PlayerButton.CAST`, default in the
top-right row left of the audio button; a layout stored before Cast gets it once —
`AppearancePreferences.addCastButtonOnce`). No Google library, no playlists, no external subtitle
files. Everything below was proven against 白い熊's TCL Google TV from the PC before it was written.

| File | Role |
| --- | --- |
| `Mkv.kt` | Finds the Matroska track entries and the offsets of their marks; reads text subtitle tracks out of the clusters as WebVTT |
| `CastServer.kt` | NanoHTTPD on the LAN: byte ranges of the file, with a few bytes overwritten on the way out; a random token in every path |
| `Dlna.kt` | The TV's own player: SSDP discovery, SOAP control |
| `Chromecast.kt` | Cast v2 by hand: NSD discovery, TLS to port 8009, protobuf frames, the Default Media Receiver |
| `CastSession.kt` | The one cast: state for the interface, the worker, the poll, the phone's player kept paused at the TV's place |
| `CastService.kt` | Foreground service: keeps serving with the screen off |
| `CastInfo.kt` | What the phone shows in place of the video: a black cover under the controls, and over them the TV’s position in large digits and a card (TV, state, audio, subtitles) whose rows open their sheets |
| `CastSheet.kt` | The Cast menu: TVs found (own player first, Chromecast under a divider, each group with an “i” note), and the remote |

Rules that the tests taught — do not undo them:

- **The TV ignores subtitle files handed over by DLNA.** Tracks are chosen by **rewriting marks
  while serving** (`Mkv.marks`): a track to hide gets a codec name of the same length that no
  player knows, the chosen one gets `FlagDefault`. The file on disk is never touched. MKV only.
- **DLNA: stop first, set the new address, and seek only once the TV reports the new video
  PLAYING with a position of at least 1 s.** An earlier seek hangs the TV. The TV may first ask on
  its screen whether the phone may connect, and waits — so the load waits up to two minutes.
- **DLNA discovery every time**: the renderer's port changes between its restarts; a device is
  known by its UDN.
- **Chromecast** gets the subtitles as WebVTT files in the app's subtitle look and switches them
  without a reload (`EDIT_TRACKS_INFO`); an audio change reloads. **It drops what it cannot play
  without a word** (six-channel AAC on 白い熊's TV), so a load is watched for a few seconds and the
  app says so.
- **While a cast runs the phone shows no picture and no subtitles, and the controls never hide**
  (白い熊, 2026-12-19). The phone's own player is left alone — no following seek — and is moved to
  the TV's place once, at the end. The info keeps clear of the centred play button, the top row
  and the seek bar; where the screen is short its card takes one line per row.
- While a cast runs, the player's play/pause, seek bar, subtitle and audio sheets act on the TV
  (`PlayerViewModel` routes them; `pause()`/`unpause()` are ignored so that leaving the screen does
  not pause the TV). One subtitle track or none. Leaving the player stops the cast; the saved
  position is the TV's.

## Sound alone, and the transcription panel (`shiroikuma/voice/`)

Part of the project 音声覚書 (白い熊, 2026-12-22). **A file without a picture** (no video track; a
cover does not count — `VoiceSession.audio`, decided after load) keeps its controls up, does not
close at its end (play starts it again), has a scrubber twice as thick, its play button over the
seek bar, and the panel where the picture would be.

| File | Role |
| --- | --- |
| `VoiceSession.kt` | The one transcription: state for the panel, the calls to kxkb and 自由作業盤, playing a word or a piece |
| `VoicePanel.kt` | The panel: the heading with the counts, the transcription as a running text, and under a line the legend, the “Replay” switch, the row of actions (language, “Transcribe again”, “Save to Emacs”) and the result; the correction of a word |

The contracts are in `~/git/shiroikuma-jiyusagyoban/docs/`:
`sister-app-contract-kxkb-voice-transcribe.md`, `sister-app-contract-run-task.md` (section 3) and
`sister-app-contract-emacs-voice-memo.md` (section 3). Rules:

- **kxkb owns the text.** Every answer brings the whole word list and the text; nothing is put
  together here. Words are addressed by id, with the revision.
- **The intent never names a task.** `PlayerActivity` is exported; the extra
  `shiroikuma.mpvkakucho.extra.TRANSCRIPT_REPLY` is a yes / no, and the task that gets the text is
  fixed in `VoiceSession`.
- A tap on a word plays from about it — 300 ms before, and on; a long press opens the correction,
  nothing else. With the “Replay” switch on, the tapped word loops from 300 ms before it to 300 ms
  after it until it is tapped again — **白い熊 wants this switch; never drop it** (2026-12-22).
  **Nothing stops at a word** (“Stop at word” was dropped the same day): word times are estimates
  (`timing`), spread over the phrase by the words' lengths and off by a few hundred ms. The pill
  “Replay phrase” was removed on 白い熊's word (3.0.4+002) — the switch was not;
  the correction shows the word's and its phrase's times as kxkb gives them.
- A memo launched with `TRANSCRIPT_REPLY` is asked for at once (`voice_transcribe`); any other sound
  file is only asked about with `find_only`, and only where kxkb's version code is at least
  640423 — an older kxkb ignores the extra and decodes.
- **Language and “Transcribe again”** (kxkb from version code 640424, contract section 10): the
  language pill in the row of actions — flag and the language's own name, orange with “?” and the
  share under 60 % `language_confidence` — opens a **house menu, not a dialog**: “Detect the
  language” first, then `languages` with their flags (`ja`, `en`, `cs`, `ru`; the globe for any
  other code — the pictures are Noto Color Emoji at 136 × 128, as in the app-language chooser), the
  decoded one thick and bold. A choice only sets the language of the next decode; the pill then
  reads decoded → chosen, and the separate “Transcribe again” pill beside it is the main pill
  until tapped. The choice is not stored. The confirmation comes **only where the memo has
  something to lose** (a corrected word, or `reviewed`); in it **“Cancel” is the main pill and
  stands right-most; “Transcribe again” is red (`#FF6A5E`), thin, at its left** — what destroys
  is never the preferred button (白い熊's standing rule). Decoding again discards the words (new
  ids): everything shown is dropped and read again.
- **The row of actions**: language pill and “Transcribe again” at the left, “Save to Emacs” at the
  right edge. **Only one pill is ever thick — what to do next**: “Transcribe again” while another
  language is chosen; otherwise “Save” while the text's revision differs from its last successful
  save (`VoiceSession.unsaved`), thin after it. On opening, a kxkb from 640425 on is believed
  (`reviewed`, cleared there by every change of the text); with an older one only the revision this
  app stored at its own last save (prefs `sk_voice_saved`).
- **No pill in a row that scrolls sideways**: it loses its label there (3.0.0). The actions stand
  in a `FlowRow`.
- The correction stands above the words (beside them from 840 dp), so the keyboard never covers
  it; its field carries `privateImeOptions` = `shiroikuma.kxkb.voice=<utterance>:<word id>`.

## Portrait parity (a standing fork requirement)

**白い熊's phone is wide, and portrait must not be a cut-down mode.** Upstream treated portrait as a
lesser layout; the fork removes every one of those baked-in limits. Anything that reintroduces a
portrait-only restriction is a regression, not a feature.

| Upstream limitation | What the fork does |
| --- | --- |
| Portrait had one hard-coded bottom strip (`portraitBottomControls`); no top-right or bottom-left region | Portrait uses the **same four regions** as landscape, from the same preferences |
| Layout editor had a separate `PORTRAIT_BOTTOM` region | Removed; one section, "Player Controls (portrait & landscape)" |
| Portrait had its own pause-button / seekbar / toast anchoring | Identical geometry in both orientations |
| `CURRENT_CHAPTER` rendered nothing in portrait | Renders in both |
| Crowded rows clipped | Every button row scrolls horizontally |
| Playlist sheet: list mode forced, toggle hidden, half-height cap — all portrait-only | Toggle always available, saved view mode honoured, no height cap |
| Browser grid columns capped at 4 (folders) / 3 (videos) in portrait | 1–8 in both orientations |

Despite the file name — kept as upstream's so rebases stay clean —
`ui/player/controls/PlayerControlsLandscape.kt` now drives **both** orientations.
`PlayerControlsPortrait.kt` is deleted. The player's *orientation* itself was already a user
preference upstream (`PlayerOrientation`), so nothing there needed unlocking.

## Repo layout (upstream mpvEx)

- `app/src/main/java/app/marlboroadvance/mpvex/`
  - `ui/player/` — the mpv playback surface, gesture handling, on-screen controls.
  - `ui/browser/` — the file/library browser, including the network backends (SMB via smbj, FTP via
    commons-net, WebDAV via sardine, plus a NanoHTTPD server).
  - `ui/preferences/` — the Compose settings screens (decoder, subtitles, audio, gestures, advanced).
  - `ui/mediainfo/` — the MediaInfo track inspector.
  - `database/`, `repository/`, `domain/` — Room storage for playback history and playlists.
  - `di/` — Koin modules. `utils/update/` — the in-app updater.
- `app/src/main/res/` — `values/strings.xml` holds `app_name` and `github_repo_url`; launcher assets
  are `.webp` mipmaps plus adaptive XML in `mipmap-anydpi-v26/` and a vector foreground in
  `drawable/ic_launcher_foreground.xml`.
- `website/` and `fastlane/` — upstream's marketing site and store metadata; not built by us.
- `.github/workflows/` — upstream's CI (signs with a repo secret we don't have, publishes 4 ABI
  splits). **Not used**; our releases are cut with the global skill “p”.

## Current status

Base: upstream `2afbe2fd` (tag `v1.3.1`). Released builds: `1.2.9+4`, `1.2.9+5`, `1.2.9+8`,
`1.3.1+001`, `1.3.1+2026-09-25.12-07.g2afbe2fd+001` and `+007`; from `2.0.0+000` on the version is
our own. The whole fork layer described above is in place: identity, own versioning, signing,
single-ABI build, black-yellow icon and theme, de-branding, portrait parity, the 白い熊 mpv拡張 UI
page with one-ZIP export/import, automation contract v2 with the data door, Cast, and the filter
look on every list that is narrowed (video list, directory list, file-system browser, playlists,
recently played, network lists).

Upstream 1.3.1 changed the local watch-position key to file name + full-path hash, so positions
saved before `1.3.1+001` — including those in older export ZIPs — no longer match.
