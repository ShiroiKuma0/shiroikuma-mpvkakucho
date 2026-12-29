<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="120" alt="白い熊 mpv拡張 icon" />

# 白い熊 mpv拡張

**An mpv-powered video player for Android — black, yellow, and yours to shape.**

A fork of [mpvEx](https://github.com/marlboro-advance/mpvEx) with **major additions**: a full
black-yellow UI customization page, casting to a TV, voice memos transcribed and corrected word by
word, a subtitle look per language, filters in the browser, a full
Japanese translation, portrait laid out exactly like landscape, one-ZIP export/import of everything
settable, headless backup automation that survives a wiped phone, and restored chapter markers.

Installs **side-by-side** with mpvEx (app id `shiroikuma.mpvkakucho`).

**📥 Latest release: [`3.0.5+000`](https://github.com/ShiroiKuma0/shiroikuma-mpvkakucho/releases/latest)** — [all releases & APK downloads »](https://github.com/ShiroiKuma0/shiroikuma-mpvkakucho/releases)

</div>

---

## 🎨 The 白い熊 mpv拡張 UI page

A customization page that actually reaches the app. Pure black with pure yellow `#FFFF00` is the
**default** — no setup, no Material You, no wallpaper palette. From one page you set every colour,
font, size, border and spacing, and each group shows a **live preview** of exactly what it drives.

Colour pickers are four **RGBA** sliders over a live swatch, with one-click choice boxes above
prefilled with the house palette and every colour you have used before. Every size is a slider, and
every border, roundness, divider and gap slider reaches **0** — off is always reachable.

Reach it from Settings, or **long-press the settings cog** on any browser screen.

---

## 🔤 Your own fonts

Import any `.ttf`/`.otf` into the app, then pick it for the whole UI — with weight and text scale on
their own sliders. The font picker renders **every option in its own glyphs**, so you choose by
looking at the typeface, not at its filename.

---

## 💬 A subtitle look per language

Give Japanese its own font, size and colours and leave the rest as they are: one switch in the
subtitle settings panel, and the player changes the look as the subtitle track changes. With two
tracks on screen, each keeps **its own look** — mpv draws one, the app draws the other.

---

## 📺 Cast to a TV

One button in the player sends the video to a TV on the Wi-Fi — to the TV’s own player (UPnP/DLNA)
or through Chromecast, both written by hand, with no Google library. The audio and subtitle buttons
choose the tracks on the TV, and the file on the phone is never changed. While the cast runs the
phone is the remote: the TV’s position in large digits, a card of what is playing, the seek bar,
and the volume swipe for the TV’s volume. The place reached on the TV is saved as the video’s
position.

---

## 🎙️ Voice memos, corrected word by word

A file without a picture gets its own interface: the controls stay, the player stays open at the
end, and where the picture would be stands a panel. “Transcribe” has 白い熊 kxkb turn the recording
into text, shown as a running text — tap a word to play from about there, or let it loop. The
word being played stands in a frame, a corrected one is green, a doubtful one orange. A long
press opens a word for correction: the recogniser’s alternatives, or your own word; split, join,
insert, delete. Every correction teaches the keyboard’s recogniser at once. A file that is
transcribed already has its words when the panel opens. A pill with a flag names the memo’s
language and opens the menu of languages; “Transcribe again” decodes the memo anew in the one
chosen. “Save to Emacs” files the corrected text there, and is thick only while there is
something to save.

---

## 🔗 A screenshot that leads back to the moment
With a video on the screen, 白い熊 自由作業盤 asks the player what it shows and keeps the answer
with the screenshot: the title and a link, `shiroikuma-mpvkakucho://open?file=…&t=…`. Opening that
link — from the filed picture, weeks later — starts the same video at the same second, from a cold
start too. Nothing is recorded about what was watched.

---

## 🔎 Filters in the browser

A search field with its count on every list — videos, directories, the file-system browser,
playlists, recently played and the network lists — and chips for unplayed, started, finished and
every sort order. Pin the ones you use, drag them into your order, and fold the rest away.

---

## 📱 Portrait is not a lesser mode

Upstream treated portrait as a cut-down layout. Here it is not:

- All four control regions — top-left, top-right, bottom-left, bottom-right — in **both**
  orientations, from the same settings. Upstream gave portrait a single hard-coded strip and no
  top-right or bottom-left region at all.
- Identical geometry in both: pause button centred, seekbar at the bottom, control rows above it.
- The chapter chip renders in portrait (upstream drew nothing there).
- Every button row scrolls horizontally, so a crowded region never clips at any width.
- Playlist sheet: list/grid toggle available in portrait, saved view mode honoured, no half-height cap.
- Browser grid columns 1–8 in both orientations, not 4/3 in portrait against landscape's 5.

---

## 💾 One ZIP, everything settable

Export and import the whole app as a single `.zip` of plain JSON — the UI theme, imported fonts, all
app settings, playlists, playback history and network connections, each independently selectable.
Import **merges**: absent categories are skipped and settings are merged key by key, so an old
backup never destroys state it does not mention.

Pick an export directory once and the page tells you when you last backed up.

---

## 🤖 Headless backup automation

The app answers an `EXPORT_STATE` broadcast, so a sister-app task can back it up with no UI at all —
reporting real progress counts and replying with the written path and size. It also enumerates its
own categories on request, stating which of them start ticked, so the caller's picker is told the
answer rather than guessing it. A running export can be **cancelled** from outside: it unwinds at
the next entry boundary and deletes its half-written file, leaving the backup directory exactly as
it found it.

Automation is **on out of the box**, and an authorization token is opt-in — a pasted secret cannot
survive a wipe, and the point is to work on a phone where nothing has been configured yet. Turn
「Use authorization token?」 on and a caller must present the token as well; leave it off and any
sister app may drive the export. A token sent to the app when it is not asking for one is quietly
ignored rather than refused. The token itself never travels inside a backup.

---

## 💾 Backup that survives a clean phone

A second, authenticated door lets a backup manager save this app **with its data** and put it back
on a wiped phone — the thing that normally needs root. It identifies the caller three ways (exact
package name, uid, and a pinned signing certificate) and moves the archive through a file descriptor
the caller opens, so the backup lands inside that manager's encrypted, checksummed archive rather
than beside it. Restore exists only on this door, never as a broadcast, so no other app on the phone
can overwrite your watch positions.

What travels is the app's **state** — the UI theme, settings, playlists, watch positions and network
connections, a few hundred kilobytes of it. **Video files are never included**: a playlist entry is
a path, not a copy.

---

## 📖 Chapters that work again

Upstream 1.2.9 had removed chapter markers from both seekbar renderers, and its Chapters sheet
bailed out whenever mpv reported the current chapter as `-1` — which it does before the first
chapter starts. Chapter boundaries are drawn again, with a settable marker width (0 = off), and the
Chapters sheet lists chapters whenever the file has any.

---

## Built on mpvEx

A fork of [mpvEx](https://github.com/marlboro-advance/mpvEx) (app id `shiroikuma.mpvkakucho`, so it
coexists with the official build), itself built on mpv-android and forked from mpvKt. Upstream does
the hard part — a genuinely good Jetpack Compose front-end over mpv, with the whole FFmpeg/mpv stack
behind it — and this fork is a personal re-skin and extension on top of that work. The code remains
under the **Apache License 2.0**.

## Building

```bash
git clone git@github.com:ShiroiKuma0/shiroikuma-mpvkakucho.git
cd shiroikuma-mpvkakucho

export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export ANDROID_HOME="$HOME/android-sdk"

# Signed release APK -> ~/tmp/shiroikuma-mpvkakucho_<version>_arm64-v8a.apk
./gradlew buildApk

# Fast dev iteration (no R8; installs beside the release build)
./gradlew :app:assembleStandardDebug
```

Release signing reads a gitignored `keystore.properties` at the repo root
(`keystore.properties_sample` documents the keys); without it the release APK simply comes out
unsigned. Single-ABI **arm64-v8a**; the version is the fork’s own (`2.0.0+005`: three numbers and
our build counter; upstream’s version and base commit are shown in “About this app”), and the `versionCode` is a plain number that rises by one with every build. The mpv/FFmpeg core is
upstream's `io.github.marlboro-advance:mpv-android` from Maven Central — no NDK toolchain needed.
