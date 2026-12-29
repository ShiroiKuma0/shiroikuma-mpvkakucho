# 白い熊 mpv拡張 — fork changelog

Changes this fork makes on top of stock [mpvEx](https://github.com/marlboro-advance/mpvEx), newest
on top. Each release has our own changes under “白い熊 mpv拡張” and upstream’s notes for what that
release newly contains under “Upstream mpvEx”.

## 3.0.5+000 — 2026-12-29

### 白い熊 mpv拡張

- **A screenshot of a video keeps a link to that moment.** 白い熊 自由作業盤 asks the app in front
  what it shows (`screen_state`); with a video on the screen, playing or paused, the answer is its
  title and a link — `shiroikuma-mpvkakucho://open?file=…&t=…` for a file on the phone,
  `…open?url=…&t=…` for a stream — that opens the same video at the same second.
- **The player opens such a link**, from a cold start too, and starts at the link's place rather
  than at the saved watch position. A file that is gone gives “File no longer exists”.
- No link is given for sound alone, for a file of a network connection (SMB, FTP, WebDAV) and for
  a file known only by a `content://` address. Nothing is recorded about what was asked.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.4+005 — 2026-12-26

### 白い熊 mpv拡張

- **“App settings” on the UI page opens the settings again** where the page stands over the player
  or was opened from a list's filter menu. The main screen sent one straight back to the open
  video; the settings now open as one more screen on top of the page, the player stays where it
  was, and Back returns to the page and from there to the video.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.4+004 — 2026-12-26

### 白い熊 mpv拡張

- **A tap counts on the whole screen**, its edges included. Upstream's gesture layer stood 48 dp
  in from every side, so a tap in the lowest strip did not call the controls. Swipes and the long
  press keep that distance, clear of the system's own edge gestures.
- **The brightness set by a swipe is remembered** through closing the app: “Remember display
  brightness” is on by default. A switch already set by hand keeps its value.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.4+003 — 2026-12-26

### 白い熊 mpv拡張

- **Seeking shows the seek bar**: while a horizontal swipe or a double tap seeks, the bottom seek
  bar with its timers appears alone, without the other controls, and goes when the seek is over.
- **Paused by a tap, the controls hide**: when a tap on the picture pauses the video, the controls
  go after the usual time, as during play — not while a cast runs, nor for a file without a
  picture. A pause by the play button keeps them up.
- **The right timer is always the whole length**, never the time left; a tap on it no longer
  switches between the two.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.4+002 — 2026-12-22

### 白い熊 mpv拡張

- **The row of actions is reordered**: the language pill and “Transcribe again” at the left,
  “Save to Emacs” at the right edge — on a line of its own, still at the right, where the three
  do not fit.
- **The pill “Replay phrase” is gone.** The switch “Replay”, which loops a tapped word, stays.
- **“Save to Emacs” is thick only while there is something to save.** It was written as the main
  pill always, so it stayed thick after a save. Now it is thick while the text has changed since
  its last successful save — after a decode, after “Transcribe again”, after every correction —
  and thin once the save has succeeded; a save that fails leaves it thick.
- **Only one pill is thick at a time**: while another language is chosen it is “Transcribe
  again”, and “Save to Emacs” is thin.
- **On opening a memo** the panel takes 白い熊 kxkb’s word for whether the text was confirmed as
  it stands, from kxkb 1.3.2+001 (version code 640425) on; with an older kxkb it goes by the save
  it made itself, and otherwise the pill opens thick.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.4+001 — 2026-12-22

### 白い熊 mpv拡張

- **The language pill opens a menu with flags**, not a dialog: “Detect the language” first, then
  the keyboard’s languages, each with its flag as in the chooser of the app’s language — Japan,
  the United States, Czechia and, new, Russia; a globe for any other language. The language the
  memo was decoded in is marked thick and bold, and the pill itself carries its flag.
- **A choice decodes nothing yet.** The pill then reads decoded → chosen (“English → Čeština”),
  and a separate pill “Transcribe again” beside it becomes the main pill until it is tapped.
  The choice is not stored. Tapped without a choice, “Transcribe again” decodes the memo once
  more as it is.
- **The warning comes only where there is something to lose** — a word corrected in this memo, or
  a memo already gone through. It names the language (“Transcribe again in Čeština?”); “Cancel”
  is the main button and stands right-most, “Transcribe again” is red and thin at its left. A
  memo with nothing to lose is decoded at once.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.4+000 — 2026-12-22

### 白い熊 mpv拡張

- **The panel shows the language of a memo.** A pill in the row of actions, with a globe, names
  the language the memo was transcribed in, in that language’s own name. Where 白い熊 kxkb
  detected the language and was less than 60 % sure, the pill is orange with a question mark and
  the share — “English? 48 %”.
- **“Transcribe again”, in another language.** A tap on the language pill opens a dialog with the
  languages the keyboard has, and “Detect the language”. Its warning stands in the dialog itself:
  the corrections made in this memo are lost, what kxkb learned from them stays. “Cancel” is the
  main button and stands right-most; “Transcribe again” is red and thin at its left. Afterwards
  the text is read anew. Needs 白い熊 kxkb 1.3.2+000 (version code 640424); with an older one the
  language is only shown.
- **FLAC and Ogg Opus memos.** The error for a file kxkb cannot read no longer speaks of WAV
  alone: “This file holds no sound that 白い熊 kxkb can read.”
- **The note for a text in one piece is gone**: kxkb now cuts Japanese into words, and a memo
  that really is one word would have got the note wrongly.
- The pill component takes one lent colour for text and frame (`tone`), as a destructive pill
  takes its red.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.3+001 — 2026-12-22

### 白い熊 mpv拡張

- **The “Replay” switch is back.** 3.0.3+000 had removed it together with “Stop at word”, which
  was not wanted. With it on, a tap on a word loops that word until it is tapped again — now
  from 0.3 s before the word to 0.3 s after it, the wider room making up for the estimated
  word times; the looping word shows “↻”. The switch has the large row of 3.0.2+000: the label
  is part of the target, which is at least 52 dp high.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.3+000 — 2026-12-22

### 白い熊 mpv拡張

- **“Stop at word” and the “Replay” switch are gone.** The times of a word are estimates —
  白い熊 kxkb’s recogniser gives none, so the words are spread over their phrase by their
  lengths — and are off by a few hundred milliseconds; a stop or a loop on such a time is never
  sharp. Measured on a memo: the seek itself is exact to the sample and the stop at most 20 ms
  late, so the imprecision is neither mpv’s nor the WAV’s.
- **A tap on a word plays from about there** — from 0.3 s before the word’s time, so that a
  rough time does not cut its beginning — and goes on.
- **“Replay phrase” stays**: a phrase’s start and end come from the recogniser’s own marks and
  are exact.
- **The correction of a word shows its times as kxkb gives them**: start and end in seconds,
  whether they are estimated, set by you or exact, and the span of its phrase.
- **Room between the panel and the play button**: the panel’s lower frame no longer touches it.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.2+000 — 2026-12-22

### 白い熊 mpv拡張

- **“Stop at word” halts at the end of every word**, however playback was started — the play
  button, a tap on a word, the seek bar. Play then goes on to the end of the next word. Until
  now only a tapped word halted at its end, and Play ran through to the end of the file. A word
  that loops and “Replay phrase” are not interrupted.
- **The two switches are easy to hit.** The whole row with its label is the target, at least
  52 dp high, with the full-size switch and room around it.
- **A text that comes back as one piece says so.** 白い熊 kxkb gives Japanese as one piece, so a
  short memo is one word with nothing to tap; the panel now explains that in orange and says
  that a long press corrects the text.
- **A file that is transcribed already shows its words when it opens — any sound file, not only
  a memo opened from Emacs.** The panel asks 白い熊 kxkb with `find_only`, which only looks:
  nothing is decoded and nothing is kept, so a piece of music stays untouched and shows
  “Transcribe” as before. The question is sent only to kxkb 1.3.1+001 (version code 640423) or
  newer; an older one would ignore it and decode.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.1+000 — 2026-12-22

### 白い熊 mpv拡張

- **The transcription panel is reworked.** From top to bottom: the heading with the count of
  words, corrected and doubtful ones; the transcription as a running text in large letters; and
  under a line the legend of the marks, the two switches, the actions and what became of the
  text.
- **The words of a memo are there when the panel opens.** A memo opened from Emacs is asked for
  from 白い熊 kxkb at once. Any other sound file keeps the explaining line and “Transcribe”, so
  that a piece of music is not handed to kxkb unasked.
- **The marks are told apart by colour and shape.** The word being played stands in the thick
  pill frame, a word you corrected is green and underlined, a doubtful one is orange over a
  dashed line. The letters keep their weight, so the lines do not move while the text is played.
- **The actions say what they do.** In 3.0.0 “Save” and “Replay piece” stood in a row that
  scrolls sideways and lost their labels there — two round frames with a small glyph. They are
  now “Save to Emacs” (“Confirm in kxkb” for a file not opened from Emacs) and “Replay phrase”,
  each with its icon, and a line says where the text goes: to 白い熊 自由作業盤, which files it in
  Emacs under “転写”.
- **What became of the text is readable**: “Saved to Emacs at 12:04.” in the size of a label,
  green with a tick; an error in the warning colour.
- **“Stop at word” stops.** The stop was checked against the place the playhead had before the
  seek landed, so it fired at once and playback ran on. It now counts only once the playhead
  has been seen inside the word.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.0+001 — 2026-12-22

### 白い熊 mpv拡張

- **Play works for a file without a picture.** The bottom-left row of buttons reaches across the
  centre of the screen and lay over the play button, which stands there for sound alone, so no
  tap reached it: after the end of a memo nothing started it again. The button now lies above
  those rows. At the end Play starts the file from the beginning; after a seek back it plays
  from there, and so does a tap on a word.
- **Back returns to the app that opened the file.** Emacs opens a voice memo with `am start`,
  which gives the player no referrer; Back — the arrow and the system’s — then showed our own
  directory view. A launch that asks for the transcription, or a `VIEW` launch without a
  referrer, now counts as one from outside.
- **A recording with no speech** says so in the panel, and “Save” files no empty transcription.
- **A refused correction** keeps the text as kxkb sends it with the refusal, and each refusal has
  a message of its own: not decoded yet, words that are not neighbours, a text that does not
  fit, a word that is gone, an operation kxkb does not know.
- **A failed transcription** shows kxkb’s reason.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 3.0.0+000 — 2026-12-22

### 白い熊 mpv拡張

- **A file without a picture has an interface of its own.** For sound alone — no video track; a
  cover does not count — the controls stay on the screen, the player no longer closes at the end
  of the file (play starts it again from the beginning), the scrubber is twice as thick, and the
  play button stands over the seek bar instead of in the middle. In a playlist the next file
  still follows; only the close after the last one is gone.
- **A transcription panel where the picture would be.** “Transcribe” has 白い熊 kxkb turn the
  recording into text (16 kHz mono WAV); the progress is shown on the pill. A file transcribed
  before comes back with the corrections made so far. Part of the project 音声覚書, in which
  白い熊 自由作業盤 records a voice memo and files it in Emacs.
- **The text is shown as words.** Each word is an outlined chip: a doubtful one has a dashed dim
  frame, a corrected one is underlined, the one being played has the thick frame and scrolls
  into view. A tap plays from the word.
- **“Stop at word” and “Replay”.** With the first, playback halts at the end of the tapped word;
  with the second, the word loops until it is tapped again. The two switch each other off.
  “Replay piece” plays the piece under the playhead from its exact start to its exact end.
- **Correction, word by word.** A long press opens a word: kxkb’s alternatives as pills, a field
  for anything else, and replace, right as it is, split in two, join with the next, insert
  before, insert after and delete. Every correction goes to kxkb at once and teaches it; kxkb
  owns the text, and its answer replaces what is shown. The field names its word to kxkb
  (`privateImeOptions`), so that kxkb can offer the alternatives on its candidate bar. The
  correction stands above the words, and beside them on the three-panel screen, so the keyboard
  never covers it.
- **“Save”** accepts the remaining words in kxkb. When the player was started with the extra
  `shiroikuma.mpvkakucho.extra.TRANSCRIPT_REPLY`, the corrected text also goes to one fixed task
  of 白い熊 自由作業盤, which replaces the transcription in the Emacs entry; the panel says
  “Saved.”, “Sent.” or, in red, what went wrong. The intent never names the task.
- The panel is in Japanese throughout; `shiroikuma.kxkb` is in the manifest’s `<queries>`.
- Until 白い熊 kxkb has its transcription methods, “Transcribe” says that kxkb does not
  transcribe yet. The words, the correction and “Save” were not yet tried on a phone.
- The first number is raised on 白い熊’s word; nothing stored by an older version changes.

### Upstream mpvEx

Nothing new: the base is unchanged, upstream `2afbe2fd` (tag `v1.3.1`).

## 2.0.0+005 — 2026-12-19

### 白い熊 mpv拡張

Builds `+000` to `+004` were not released by themselves; this release contains all of them.

- **Cast: a video plays on a TV.** A Cast button in the player (top right, left of the audio
  button; movable in the layout editor) lists the TVs found on the Wi-Fi and remembers the last
  one. While a cast runs, the player is the TV’s remote: play and pause, the seek bar with the TV’s
  real position, the TV’s volume and mute, and “Stop casting”. The place reached on the TV is
  saved as the video’s position. The phone keeps serving the video with the screen off.
- **Two ways to a TV, both listed.** “The TV’s own player” (UPnP/DLNA) plays every format the TV
  knows. “Chromecast” gets the subtitles from the phone in the app’s subtitle look and switches
  them at once, but shows text subtitles only and cannot play every sound format; the app says so
  when the TV drops a video. Each group has a note behind its “i”.
- **The subtitle and audio buttons act on the TV while casting.** One subtitle track or none. The
  file on the phone is never changed: the app shows the TV only the chosen tracks while it serves
  the video. On the TV’s own player a change starts the video again at the same place.
- **A TV whose own player does not answer is listed, dimmed**, with the advice to restart the TV.
  After the TV has been off, it keeps announcing its player while the player refuses every
  connection; before, such a TV was simply missing from the list.
- **Chromecast tries the other audio tracks by itself** when the TV drops a video because of its
  sound format, and says which track plays.
- **The size of the filter badge is a setting** on the UI page, section “Filters”.
- **While casting, the phone shows no picture and no subtitles.** In their place: the TV’s position
  in large digits and a card with the TV, the state, the audio track and the subtitle track; a tap
  on a row opens its sheet. The controls stay on screen for as long as the cast runs.
- **The volume swipe sets the TV’s volume while casting**, and the volume slider shows it, 0–100.
- **The text of every sheet and panel is a quarter larger**, and its size is a setting on the UI
  page, section “Panels” (“Text size in sheets and panels”, 80–200 %). Lines stand close: the line
  height follows the text size instead of the theme’s wide fixed one. The Cast menu’s notes and the
  description line under a choice are larger by themselves.
- **The casting info shows the tracks as the track sheets do** — language tag, name, codec and
  channel tags — in larger type.
- **The app’s icon leads back to the player** while a video is open in it — playing, paused or
  cast — instead of to the list.
- **Tags and the Cast menu’s warning read better**: the words are in the text colour, larger, and
  the colour is in the frame — and, for the warning, in its sign.
- **Our own version numbering.** The version is now `2.0.0+005`: three numbers of ours and the
  build counter, because upstream is dormant. It stands above every earlier release in the in-app
  updater. Upstream’s version and the upstream commit the fork stands on are shown in “About
  this app” on the UI page.
- **The filter look on every list that is narrowed.** The file-system browser, the playlists, a
  playlist’s videos, the recently played list and the network lists have the always-visible search
  field with its count; the file-system browser also has “Sort by” in the fold-under. The sort
  parts of the old dialogs are gone; what remains there is “View Options”.

### Upstream mpvEx 1.3.1

Unchanged — the base is still `2afbe2fd` (tag `v1.3.1`).

## 1.3.1+2026-09-25.12-07.g2afbe2fd+007 — 2026-12-19

### 白い熊 mpv拡張

Builds `+002` to `+007` were not released by themselves; this release contains all of them.

- **The black-yellow look is applied in full.** Every colour and every size the app draws is a
  role of one table, settable on the 白い熊 mpv拡張 UI page with a live preview. Material’s own
  widgets are replaced by house ones on every screen: buttons are outlined pills (thick frame and
  bold text for the main action, thin for the others), switches are outlined with a dot, and
  dialogs, menus, chips, checkboxes, radio buttons and sliders follow the same look. Icons carry a
  colour by meaning.
- **The UI page is rebuilt**: sections for language, foundation, buttons, text, switches, dialogs,
  lists, menus, filters, bars, player, panels, toasts, section icons, export/import and
  maintenance; a search field over all rows; a chip index that jumps to a section and can be
  reordered by dragging.
- **The UI page opens over the player** by holding the player’s ⋮, and from the browser by holding
  the menu button at the top right.
- **Dialogs take the whole screen when they hold a lot**, such as the font chooser.
- **A complete Japanese translation** of the app, upstream’s strings included, and a language
  chooser on the UI page.
- **Filters under the top bar of the video list and the directory list**: a search field, chips for
  unplayed, started and finished videos, and sort chips. Chips can be pinned to the bar, reordered
  by dragging, and the rest folds away under a button with a count. Their colours and sizes are
  settable in the section “Filters”; “Reset filter order” is under Maintenance.
- **Every player panel and sheet is redrawn**:
  - Subtitle tracks: pills for Add, Look and Delay, a heading with the count, a switch row per
    track with its language tag, 主 and 副 tags for the primary and secondary track, and a red ×
    to remove an external file.
  - Audio tracks: a pill per track with language, codec and channel tags; the channel mode as
    chips.
  - Decoder: a pill per decoder with the mpv value and one line saying what it does.
  - Subtitle settings: round toggles for bold, italic and alignment, label and value on one line
    over a thin slider, red, green and blue drawn in their own colours, swatches on the colour
    pills.
  - Playback speed, aspect ratio, zoom, chapters, the ⋮ menu and its sleep-timer dialog, frame
    navigation, playlist, video filters, deband, and subtitle and audio delay, in the same look.
  - Every slider in the app is thin, with a round outlined thumb.
- **Subtitle fonts**: the subtitle panel offers standard forms (sans serif, serif, monospace,
  handwriting, gothic, mincho) and any font file imported on the UI page, each shown in its own
  face.
- **A subtitle look per language.** A switch at the top of the subtitle settings panel gives the
  language of the subtitles on screen a look of its own: font, size, bold, italic, alignment,
  outline, shadow, colours, scale and position. The player switches the look as the subtitle track
  changes, and the looks are part of the export ZIP.
- **Two subtitle tracks, two looks.** mpv draws the primary and the secondary track in one style.
  When the two tracks have different looks, mpv draws one and the app draws the other from its
  text. With two tracks on screen, two chips in the panel choose whose look is edited. The track
  drawn by the app is plain text (styling inside an ASS file is not kept for it), the secondary
  track stays at the top, and picture subtitles are left to mpv.
- **A tap on the video** can pause and resume as well as show the controls; both are switches in
  the section “Player”. In the lowest part of the screen — 20 % by default, settable from 0 to
  50 % — a tap only shows or hides the controls and never pauses.
- **With “Autoplay next video” off, the player no longer closes at the end**: the video stops on
  its last frame. “Close after the end of playback” applies only while autoplay is on.
- **Back in a player opened from another app returns to that app**, not to this app’s directory
  browser.

### Upstream mpvEx 1.3.1

Unchanged — the base is still `2afbe2fd` (tag `v1.3.1`).

## 1.3.1+2026-09-25.12-07.g2afbe2fd+001 — 2026-12-13

### 白い熊 mpv拡張

- **The version name now pins the upstream commit the fork sits on**:
  `<upstream>+<base date>.<HH-MM>.g<base sha>+<NNN>`, for example
  `1.3.1+2026-09-25.12-07.g2afbe2fd+000`. The pin is the merge-base of `custom` and `master`, its
  time is the commit’s committer time in UTC, and it moves only on an upstream sync. The APK file
  name and the release tag carry the same string.
- **The build counter starts again at `+000` on every new pin** (it was reset to 1 on a new upstream
  version before). The pin is new, so the counter started again at `+000`; this release is `+001`.
- **The version code is a plain number of our own**, `FORK_VERSION_CODE` in `gradle.properties`,
  one higher with every build and never reset — no longer `<upstream> * 10000 + <counter>`. It
  continues from `1310002`, one above `1.3.1+001`’s `1310001`; this release is `1310003`.
- **The in-app updater compares the pinned form**: upstream’s version first, then the pin’s
  timestamp, then the counter as a number. A version without a pin (`1.3.1+001` and older) counts
  as older than a pinned one on the same upstream version. Builds up to `1.3.1+001` cannot read the
  pinned tag and will not offer this update by themselves — install it by hand once.
- `buildApk` refuses to overwrite an APK that is already in `~/tmp`.
- **VP9 no longer plays as a small picture on a green plane.** On the Huawei Mate XT the hardware
  VP9 decoder is wrong through the direct path (“HW+”): the picture sat in the top left corner and
  the rest of the frame was solid green. The copying hardware path (“HW”) and software decoding
  (“SW”) are both correct. A VP9 file now leaves “HW+” for “HW” by itself as it starts, and the
  next file that is not VP9 gets “HW+” back. A decoder chosen by hand on the decoder chip is kept
  for that file.

### Upstream mpvEx 1.3.1

Unchanged — the base is still `2afbe2fd` (tag `v1.3.1`).

## 1.3.1+001 — 2026-09-26

Base: upstream mpvEx `1.3.1` (versionCode 131), up from `1.2.9`. The fork layer is carried over
unchanged; this release is mainly the rebase, plus one versioning change.

### 白い熊 mpv拡張

#### Versioning

- **The build counter is zero-padded to three digits** in the version name — `1.3.1+001`, not
  `1.3.1+1` — and therefore in the APK filename and the release tag, so builds sort in build order
  everywhere they are listed. `BUILD_NUMBER` stays a plain integer and the `versionCode` stays
  arithmetic (`1310001`). The in-app updater parses the counter numerically, so `1.3.1+001`
  compares correctly against the unpadded tags published before it (`1.2.9+8` and earlier), which
  keep their names.

#### Fork layer re-checked after the rebase

- The playlist sheet's list/grid toggle had to be re-ported: upstream's version still showed it in
  landscape only. It stays available in **both** orientations (now with upstream's auto-mirrored
  list icon).
- Identity, signing, the single arm64 build without per-ABI version codes, the updater's target and
  version parser, the black-yellow defaults and every portrait-parity item were verified intact.

### Upstream mpvEx 1.3.0–1.3.1

What the rebase brings under the fork (upstream’s 1.3.0 release has no notes of its own; these
are read from its commits and from the 1.3.1 release notes):

- **New native core.** mpv-android moves from the bundled `0.0.1` AAR to upstream's `1.0.0` from
  Maven Central: subtitle font fallback to the system Roboto / Noto fonts, and a fix for the player
  Activity leaking on rotation and close.
- **Resume positions reset once.** Upstream now keys a local file's watch position by file name
  *plus* a hash of its full path, fixing same-named files in different folders sharing one
  position. Positions saved by earlier builds use the old key and are no longer found, and the same
  applies to playback history in export ZIPs made before this release.
- **External subtitles are no longer deleted from disk** when removed from the track list — they are
  only unloaded.
- Deleting a video now also purges its history, watch position, cached metadata and playlist entries;
  a missing file is skipped with a toast instead of breaking playback.
- The secondary subtitle drops to the bottom position when the primary is turned off; picking a
  chapter no longer scrolls the chapter sheet back to the top.
- Faster browsing: a single-pass media scan, a filesystem-stat JSON cache of the video list, and
  thumbnail work moved off the main thread.
- The Open source libraries screen (About) now actually lists the libraries.
- Upstream removed its online subtitle search (the Wyzie service is discontinued).
- Toolchain: Gradle 9.6.0, compileSdk 37.
- Key navigation: upstream updated its internal key-event mapping.

## 1.2.9+8 — 2026-09-04

Base: upstream mpvEx `1.2.9` (versionCode 129) — unchanged.

### 白い熊 mpv拡張

#### 保存復元 automation contract v2 — an open door, and app data that survives a clean phone

**The token becomes opt-in.**

- `automation_enabled` now defaults to **ON** and a new `automation_require_token` defaults to
  **OFF**, so a freshly installed app answers the 保存復元 batch with nothing configured and nothing
  pasted. That is the point of the change: a pasted secret cannot survive a wipe, and the case this
  now serves is 応用管理 restoring apps *and their data* onto a clean phone. The master switch stays,
  because it is the only way to close this app off.
- **A token sent to an app that does not require one is ignored, never refused.** Tokens outlive the
  setting they were pasted for; refusing one would turn "白い熊 turned a switch off" into "half the
  batch mysteriously fails".
- Both checks now live in **one function**, `AutomationAuth.refuse()`, which every door calls and
  none re-derives. "automation disabled" and "bad token" stay distinct errors.
- The settings page gains 「Use authorization token?」 below the master switch, and **the token row is
  shown only while that is on** — a 48-character secret sitting under an off switch invites pasting
  it somewhere it would do nothing. All three rows stay inside the Export/Import section.

**A data door: a provider, a verified caller, and a file descriptor.**

- New `ContentProvider` at `shiroikuma.mpvkakucho.automation`, exported with no permission, exposing
  `describe` / `export` / `import` / `cancel`. It answers the same `OK:` / `ERROR:` grammar as the
  broadcast contract, and **returns refusals rather than throwing** — an exception across a binder
  reaches the caller as a stack trace that tells 白い熊 nothing.
- **The caller is identified three ways**: an exact package name (never a prefix — any sideloaded app
  may call itself `shiroikuma.evil`), a uid cross-check against the kernel's answer, and a **pinned
  signing certificate**. Both pins were re-derived from the signed APKs on this machine rather than
  copied on trust.
- **The payload moves through a caller-supplied `ParcelFileDescriptor`** — not a path, not a URI. A
  backup directory is renamed out from under you on commit, encryption and checksums are per known
  file, and a descriptor is a capability that expires when it is closed. The descriptor is `dup()`ed
  before it leaves the provider call and closed in a `finally`.
- The work runs in a **foreground service**, never in the binder call: a multi-minute synchronous
  call would freeze the caller's UI, report no progress and refuse cancellation.
- **`import` exists only here.** It never gets a broadcast action — the broadcast receiver is
  exported with no permission, so an import there would let any app on the phone wipe every watch
  position and playlist in this one.
- `describe` answers a header **outside** the archive (app id, version, format, `min_format_readable`,
  `requires_launch_first`, `contains`), because 応用管理 must draw a row before an export exists and
  judge compatibility before streaming.
- **`contains` says what a player's data actually is.** Watch positions, playlists, settings, network
  connections — and a closing line stating that video files are **not** included. A playlist entry is
  a path, not a copy; without that line 応用管理 would size this backup against a media library it is
  never going to be handed.
- The import now commits its preferences **synchronously**. 応用管理 force-stops the app the instant
  an import replies success — deliberately, since a live process writes its cached preferences back
  out at shutdown and would silently undo the restore — and an `apply()` still in flight would be
  lost with it.
- Manifest: the provider, the service, the three `shiroikuma.automation.*` `<meta-data>` capability
  entries (readable without waking a frozen app), and a **`<queries>` block naming both caller
  packages** — 応用管理 *and* 自由作業盤. This app had no `<queries>` element at all: without one,
  `setPackage()` on our reply broadcasts fails *silently* on Android 11+, and worse, `getPackageInfo`
  and `getPackagesForUid` are visibility-filtered too, so an invisible caller would have failed the
  identity check as "signature unreadable" rather than merely losing its reply.

**The failure paths that only show up under load.**

- **Progress binds the data door as well.** A caller treats every progress broadcast as proof the app
  is alive and fails a slot that goes quiet for two minutes, so the service sends §3-shaped progress
  with the `job_id` as correlation id — under both `job_id` and `reply_id`, so a caller that already
  parses §1's progress needs no second code path.
- **The descriptor is closed on every path that can fail.** A provider call is a background start and
  API 31+ may refuse it: if `startForegroundService` throws, the duplicate is closed and the job
  dropped before the refusal is answered; if `startForeground` throws service-side, the descriptor
  taken out of the handover map is closed there. A leaked descriptor holds the caller's file open,
  and a caller cannot checksum or encrypt a file that is still open.
- **A restore is spooled to disk, never into a byte array.** The archive arrives on a descriptor
  whose size this app does not choose; reading an arbitrarily large one into memory is how a restore
  dies of `OutOfMemory` on the phone it was meant to rescue.
- **`startForeground` happens before any early return, so a stale job id cannot crash the app.**
  Once `startForegroundService` has been called the platform requires the promise kept whatever the
  service then decides, and enforces it with `ForegroundServiceDidNotStartInTimeException` — so a
  caller retrying with an id whose descriptor is already taken has to be *ignored*, not answered
  with a crash. (This is what makes the intermediate `+7` build unsafe.)
- **One `handedOff` flag guards the descriptor, not one check per failure.** The window between
  taking the descriptor out of the handover map and the coroutine owning it has more than one exit,
  and every one of them leaks the caller's file handle identically.
- **`describe` is kept off the DI graph** — the package manager and a plain enum, never Koin. A
  provider's `onCreate` runs before `Application.onCreate`, so a `call()` can land while DI is still
  starting; that is precisely the clean-phone case, where the provider call is what starts the
  process at all.
- The reply lambda and the byte counter avoid a shape (a local function beside an anonymous object
  capturing a local `var`) that has been seen to crash AGP's lint analysis *after* Kotlin compiles
  cleanly — a whole wasted build to discover, and free to avoid.

### Upstream mpvEx 1.2.9

Unchanged — the base is still upstream mpvEx `1.2.9`.

## 1.2.9+5 — 2026-07-31

Base: upstream mpvEx `1.2.9` (versionCode 129) — unchanged; upstream has had no commits since March.

### 白い熊 mpv拡張

#### 保存復元 automation — categories state their own default, and an export can be cancelled

- **`LIST_CATEGORIES` now emits the contract's fourth field**, `id⇥label⇥parent⇥on|off`, with an
  empty third field on top-level items. The flag says whether an item **starts ticked**, so a
  caller's backup-item picker is told the app's answer instead of assuming everything. Nothing this
  app exports is large, derived *and* re-creatable — the case the `off` flag exists for — so every
  category is `on`; the value of sending it is that the app states the default and any category
  added later inherits a field that is already there.
- The flag lives on the category definition itself (`Cat.defaultOn`), and **the in-app
  Export/Import picker seeds from the same flag**, so the in-app sheet and an automation picker
  start from one answer rather than two guesses. "No selection given" on the export side — an
  absent `items` extra — now resolves to the `on` set rather than to every entry.
- **New `CANCEL_EXPORT` action** on the same exported receiver, with the same token gate and an
  optional `reply_id` (absent = whatever is running, unambiguous because two exports at once are
  forbidden). It is declared on the *receiver* deliberately: a third-party caller cannot start an
  `exported="false"` service, so a stop path living on one would be unreachable.
- The cancel is **fire-and-forget — it answers nothing at all**, not even a refusal, and it is a
  **silent no-op** when nothing is running, when it names a different request, or when the export
  has already finished. Safe to send at any time.
- The export unwinds at the **next entry boundary** — a `@Volatile` flag read between top-level
  categories, between font files and before the manifest — never by interrupting a thread
  mid-`write()` and never by killing the process.
- **A cancelled export leaves the backup directory exactly as it found it.** The half-written
  destination is deleted, on cancel and on every other failure, for both the plain-file and SAF
  destinations — no short archive left behind for the next "latest export" query to find.
- The original request still gets its terminal reply, `ERROR:cancelled`, through the normal
  broadcast channel and guarded by the same single-fire latch, so it can never double-fire with a
  success. It is sent even though nobody may still be listening: it is what proves the run ended
  rather than continuing unseen.
- **The in-app export routes through the same path** — it registers with the same run flag, so a
  cancel broadcast stops it too, and it deletes its own partial file on failure or cancel, for both
  the configured-directory and the save-as destination. One way to unwind, not two.

### Upstream mpvEx 1.2.9

Unchanged — the base is still upstream mpvEx `1.2.9`.

## 1.2.9+4 — 2026-07-26 (first release)

Base: upstream mpvEx `1.2.9` (versionCode 129).

### 白い熊 mpv拡張

#### Identity

- Installed as `shiroikuma.mpvkakucho`, label **白い熊 mpv拡張** — side-by-side with stock mpvEx.
  The `app.marlboroadvance.mpvex` code namespace is deliberately unchanged so upstream rebases
  stay clean.
- Launcher icon redrawn in the house style: the mpvEx play mark boundary-traced into a
  stroke-only outline, yellow `#FFFF00` on black, across the adaptive foreground, the legacy
  square and round tiles, the themed (monochrome) icon and the notification small icon.
- De-branded: the About screen, the storage-permission explainer, the MediaInfo export footer and
  every in-app GitHub link now name this fork and point at
  `ShiroiKuma0/shiroikuma-mpvkakucho`. Exported settings files are named `mpvkakucho_settings_*.xml`
  and the M3U fetcher's User-Agent is `mpvkakucho/1.0`.
- Upstream's "Donate" section (the upstream author's Ko-fi / PayPal / UPI details) is removed from
  the About screen.

#### The black-yellow theme is the default

- New **白い熊** app theme: pure black with pure yellow `#FFFF00` (not Material's amber `#FFEB3B`).
  It is listed first and is the **default**, alongside dark mode and AMOLED — a fresh install is
  black-and-yellow with no user action. Upstream defaulted to Dynamic (Material You, i.e. the
  wallpaper palette), System dark mode and AMOLED off.
- Its colour scheme is built explicitly rather than by upstream's generic builders: every
  `*Container` role is a flat near-black surface and `surfaceTint` is transparent. Upstream's
  builders composite a low-alpha accent over the background, which with yellow on black lands on
  **olive**; the transparent tint also stops Material's tonal-elevation overlay from pulling
  surfaces back toward the accent. Alpha yellow is still used for outlines, where as a stroke over
  black it reads as the intended dim-yellow divider.
- The theme has no light variant — it stays black-yellow in every mode. Other themes are untouched.
- The Android window theme was `…DynamicColors.DayNight.NoActionBar`, which resolves to a **light**
  window on a light-mode system (a white flash before Compose draws). It is now pinned dark with a
  pure black `windowBackground`.
- Player overlay content is yellow under the house theme; other themes keep upstream's white, since
  a theme-derived colour would go dark and unreadable on the light ones.

#### 白い熊 mpv拡張 UI page

A house-style customization page, reachable from **Settings → 白い熊 mpv拡張 UI** and by
**long-pressing the settings cog** on any browser screen.

- **kxkb page look**: every section is a big bold accent heading underlined only as wide as its own
  text, preceded by a thin full-width hairline; items sit one indent step under their heading and
  sub-levels one step further, so the level is obvious at a glance. Row padding is deliberately
  tight — the only generous space is between top-level sections.
- **Live, with previews.** Each group carries a preview of exactly what it controls (colour swatches
  and divider, type specimen, border/corner sample, a mock player overlay with seekbar, a mock
  browser row). Every change repaints the app immediately.
- **Colour pickers** are 4-channel **RGBA** sliders over a live preview, with one-click choice boxes
  above them prefilled with the house palette and every colour previously applied.
- **External fonts**: import `.ttf`/`.otf` into the app, pick per-app font, delete again. **Every
  option in the picker renders in its own glyphs.**
- **Every size is a slider**, and all border/thickness/roundness knobs bottom out at **0** (= off).
- Settable: background · surface · accent · primary and secondary text · border · divider ·
  selection · error; player control tint, overlay text, seekbar played/buffered/track, seekbar
  height, control button size and gap, overlay dim; border and card-border width, corner roundness,
  divider thickness; font, weight, text scale, title/body/label sizes; browser row padding, row gap,
  thumbnail size and roundness; and the settings pages' own heading size, underline, indent step and
  row padding. Plus a one-tap restore of the black-yellow defaults.
- These are not cosmetic-only: the player's control tint, seekbar colours, button size/gap and
  overlay dim are read live by the player itself, and the font/weight/scale ride on the app's
  typography.

#### Export / Import — one ZIP of everything settable

The first section of the UI page, in the Kōjiki flow:

- A settable **export directory**, queried on opening the page for the latest export. The
  "no directory set" message is **red** until one is chosen, then yellow — on the page and in the
  panel.
- The panel lists categories with a **Select all** master toggle and sub-options indented under
  their parent: 白い熊 UI (with *Imported font files* as a sub-option) · app settings · playlists ·
  playback history · network connections.
- Button line in the ArcaneChat shape: round pills, **Cancel alone on the left**, **Import and
  Export on the right**.
- Success shows a black/yellow-bordered **OK** dialog. Acknowledging it closes the whole chain —
  the info dialog, the Export/Import panel beneath it, and the UI settings page. The import variant
  offers **Later** (same chain close) and **Restart now**. Failures ("Export failed…",
  "No categories selected.") close only the info dialog and leave the panel open.
- One ZIP per export, named `shiroikuma-mpvkakucho_<yyyy-MM-dd_HH-mm-ss>.zip` per the family
  convention: `manifest.json` plus one JSON per category, fonts under `fonts/`. Import **merges** —
  absent categories are skipped and prefs are merged key by key, so an old backup never destroys
  newer state it does not mention.

#### 保存復元 automation contract

The sister-app state-export contract, so 自由作業盤 can back this app up headlessly:

- `EXPORT_STATE` and `LIST_CATEGORIES` broadcast receivers, token-gated, **master switch default
  OFF**. The two rows live **inside** the Export/Import section, below the export rows.
- Replies are a fresh broadcast with `FLAG_INCLUDE_STOPPED_PACKAGES` — no binder, no reliance on
  the ordered-broadcast result, since EMUI severs both between third-party apps. Exactly one
  terminal reply, single-fire guarded.
- Progress broadcasts carry **real counts**, never a percentage, throttled to one per 500 ms.
- `path` overrides the configured directory (the app already holds `MANAGE_EXTERNAL_STORAGE`);
  precedence is `path` → configured directory → `ERROR:no-directory`.
- The token lives in a device-local prefs file that is **not** in the export, so it never travels
  in a backup ZIP.

#### Portrait parity — no baked-in portrait limits

Upstream treated portrait as a cut-down mode. On a wide/folding screen that is pure loss, so
portrait now behaves exactly like landscape:

- **All four control regions in both orientations.** Upstream gave portrait a single hard-coded
  bottom strip (`portraitBottomControls`) and rendered no top-right or bottom-left region at all.
  Portrait now uses the same top-left / top-right / bottom-left / bottom-right regions as
  landscape, driven by the same preferences — whatever you configure applies to both.
- The layout editor's separate "Portrait Bottom" region is gone; the settings screen now has one
  **"Player Controls (portrait & landscape)"** section.
- **Identical geometry**: the pause button is centred on screen, the seekbar sits at the bottom and
  the control rows sit above it, in both orientations. Portrait no longer gets its own anchoring.
- **The chapter chip renders in portrait.** Upstream's `CURRENT_CHAPTER` button drew literally
  nothing when portrait.
- **Every button row scrolls horizontally**, so a crowded region is never clipped at any width.
- **Playlist sheet**: the list/grid toggle is available in portrait (upstream: landscape only), the
  saved view mode is honoured in both orientations instead of being forced to list in portrait, and
  the portrait-only half-screen height cap is gone.
- **Browser grid columns**: 1–8 in both orientations. Upstream capped portrait at 4 folder columns
  and 3 video columns while allowing landscape 5.

#### Build & packaging

- Fork versioning: `versionName = "<upstream>+<BUILD_NUMBER>"`,
  `versionCode = <upstream> * 10000 + BUILD_NUMBER` (129 → `1290001`). Upstream's two literals are
  left byte-identical and read back, so an upstream bump needs no hand-editing.
- Single **arm64-v8a** APK: upstream's ABI splits and its `androidComponents` block (which
  multiplied each output's versionCode by 10 and added a per-ABI digit) are removed.
- Release signing added — upstream has no local signing config at all, only CI secrets. Credentials
  come from a gitignored `keystore.properties`; a missing file degrades to an unsigned build rather
  than failing configuration.
- `buildApk` task: assembles the `standard` release flavor, copies the APK to `~/tmp` as
  `shiroikuma-mpvkakucho_<version>_arm64-v8a.apk` and bumps `BUILD_NUMBER`.
- `gradlew` marked executable (upstream tracks it as mode `100644`, so a fresh clone can't run it).

#### Fixes

- **Chapters were invisible and unlistable.** Upstream 1.2.9 had deleted chapter markers from
  **both** seekbar renderers — `StandardSeekbar` (which draws the default *Thick* style and
  *Standard*) hard-coded `val chapterGaps = emptyList()`, and `SquigglySeekbar`'s
  `drawPathWithGaps` was reduced to "draw continuous path". A file with chapters therefore drew as
  one unbroken bar. Both now punch a gap at every chapter boundary, with the gap width settable
  from the UI page (Player → Seekbar → **Chapter marker width**, 0 = off).
- **The Chapters sheet opened empty.** It bailed out with `if (chapter == null) return` whenever the
  *current* chapter could not be resolved — and mpv reports `chapter` as `-1` before the first
  chapter starts, so `chapters.getOrNull(-1)` was null and the sheet silently showed nothing even
  though the file had chapters (the toolbar's Chapters button only renders when chapters exist, so
  it was visible the whole time). Only an actually-empty chapter list suppresses the sheet now;
  otherwise it falls back to the first chapter.
- **In-app updater never offered fork builds.** It compared versions by splitting on `.` and
  `toIntOrNull()`, so our `1.2.9+1` parsed its last component as `"9+1"` → `0`; every fork build
  compared equal to every other. The comparator now parses the `+N` build tail, and the updater
  checks this fork's releases rather than upstream's (upstream builds are signed with a different
  key and could never install over ours).

### Upstream mpvEx 1.2.9

The whole of upstream mpvEx `1.2.9` (released 2026-03-10) — this is the first release of the
fork, so everything upstream had up to that version is new here.
