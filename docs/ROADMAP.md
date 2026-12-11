# Shinkan — Roadmap and build sheet

Blocks in order. Each block is one branch, built in its own worktree by the
protocol of [AGENTS.md](../AGENTS.md), and is **done** only when every item
of its *Done when* list holds, its docs are current (SPEC, this file's
*State* column, README, the listing) and main is fast-forwarded. Spec
sections in brackets; the spec rules where this sheet is silent.

## What every block needs read first

1. [AGENTS.md](../AGENTS.md): the worktree protocol, the commands, the bans.
2. [.agents/rules/app.md](../.agents/rules/app.md): platform policies only,
   nothing of Shinkan's through the tunnel, the emulator and its traps.
3. [SPEC.md](SPEC.md) §1, §2 and the sections the block names.
4. The block's own section below, then the code it names, before any edit.

Conventions that hold for every block:

- **Decisions in `core/`, calls in `app/`.** Anything with one right answer
  (what is open now, what a line means, what a rule matches) is a pure
  Kotlin function in `core/` with a JUnit 5 test beside it; `app/` turns
  the result into platform calls and Compose pages.
- **Strings in `app/src/main/res/values/strings.xml`**, never literals.
- **A new library** is checked for licence (free, on Maven Central or
  JitPack as NewPipe's own are) and for the merged manifest: no permission
  beyond the seven of SPEC §5.1, no connection of its own (§2.1).
- **Emulator only**: `shinkan-test`, never `zanshin-test`, never a phone.
  Install once, provision, test; a reinstall over the provisioned device
  applies the hold and cuts adb, and the clean snapshot is the way back
  (app rule, "Install once, then provision").
- **The debug build keeps adb** (SPEC §10): `Restriction.DEBUGGING_FEATURES`
  is not applied when `BuildConfig.DEBUG`, so the beta can be driven by
  `adb shell input` after the hold. The release build is checked by eye
  once per release (block 10).
- **Commits**: `core:`, `app:`, `docs:`, `tools:` prefixes, a body that
  says what changed and what was checked, no assistant signature.

## Order

**Release 1.0 needs** blocks 1, 2, 3a, 3b, 3e, 3f, 4, 5, 6a, 6b, 6e and A3, then 10:
a child lock that holds the closed device with a filtered browser and a
player that hides blocked creators, behind a PIN, with the built-in list,
in English and Russian (the owner, 2026-11-02).
They are built in that order; the other blocks follow 1.0 in the table's
order. Numbers are identifiers and do not change when the order does.

| Block | What | State |
| --- | --- | --- |
| 0 | Skeleton: core model and tests, device owner receiver, the hold applied, the DNS filter as always-on lockdown VPN, the share target with sites, families and YouTube creators, three bare pages, docs, licence, F-Droid listing | done 2026-11-01 |
| 1 | The emulator tool: create, snapshot, provision, drive, restore `shinkan-test` | done 2026-11-01 |
| 2 | The PIN | done 2026-11-01 |
| 3a | The engine: forms, day plans, stages, rests, ceilings, in `core/` | done 2026-11-01 |
| 3b | The closed home: lock task, the two doors as stubs, landscape, sumi | done 2026-11-01 |
| 3c | The counter and the rest page | done 2026-11-02 |
| 3d | The volume ceiling of the doors | done 2026-11-02 |
| 3f | The home over the lock screen; the ensō on the resting doors | done 2026-11-02 |
| 3e | The parent's editor | done 2026-11-02 |
| 4 | The built-in block list | done 2026-11-02 |
| 5 | The browser door | done 2026-11-02 |
| 6a | The player: playback and search on NewPipe Extractor (Shinkan is outside its own tunnel since block 5) | done 2026-11-02 |
| 6b | The player: the creator block list applied to every list | done 2026-11-02 |
| 6e | The player: block and allow modes, Home, Creators and History at the bottom, positions kept | done 2026-11-02 |
| 6c | The player: a shared video resolved to its creator; the official app held | done 2026-11-04 |
| 6d | The player: SponsorBlock segments | done 2026-11-04 |
| 7a | The open device: the launcher kept, the named apps closed | done 2026-11-04 |
| 7b | The open device: `device` stages and the pinned rest page | done 2026-11-04 |
| 7c | The open device: the device ceiling by clamp | done 2026-11-04 |
| 8 | Permissions of the usable apps | done 2026-11-04 |
| 9 | QR provisioning | done 2026-11-04 on the stand `tools/emulator/stand.py`; Google's wizard itself, on no emulator image, is unrun |
| 10 | Release 1.0 | done 2026-11-02: tags `v1.0`, then `v1.0.1` with the two fixes of the release check |
| 11a | The tunnel: all routes through a userspace TCP relay | done 2026-11-04 |
| 11b | The tunnel: UDP relayed, QUIC to blocked hosts dropped | done 2026-11-04 |
| 11c | The tunnel: SNI read and refused, resolvers by address refused, known DoH hosts built in | done 2026-11-04 |
| 11d | The tunnel: the per-app pass for the player over TCP | nothing to build while Shinkan is outside its tunnel (see 11a–11d) |
| 12 | IPv6 in the tunnel | done 2026-11-04 |
| 13 | A plan of spans, with budgets inside them | done 2026-11-04 |
| 14 | The battery on the parent door | done 2026-11-07 |
| 15 | The hold taken on the device itself, through Wireless debugging | done 2026-11-07 on the emulator; a real device unrun |
| 16 | Games: the third door, each game played alone and pinned, budgets inside budgets | done 2026-11-30 on the emulator; fixes 2026-12-01 on the owner's tablet |
| 17 | Time given now: any doors opened at once, each for its own minutes by the clock, on top of the plan | done 2026-12-08 on the emulator |
| 18 | The parent door in three tabs, every change applied as it is made | done 2026-12-08 on the emulator |
| 19 | The form as a wide switch at the top of the parent door | done 2026-12-10 on the emulator |
| A1 | Lock task features tuned on real devices: notifications, power dialog, keyguard [§4.1] | |
| A2 | The icon drawn: the crest by default; the gate, the drawn gate and the seal 関 chosen on the parent door [§8.5] | done 2026-11-01 |
| A3 | Translations: Russian, written here by `docs/russian.md` | done 2026-11-04: the whole interface, the parser's errors, the listing and the README, checked by `tools/check_strings.py` and on the emulator. No Weblate (owner, 2026-11-04) |

## The blocks

### 1. The emulator tool [§10]

**Builds.** `tools/emulator/emulator.py` (Python 3, standard library plus
what `adb`, `avdmanager` and `emulator` give), one command with
subcommands: `create` (the AVD `shinkan-test` from
`system-images;android-37.0;google_apis;x86_64`, device `pixel_8`, no Play;
a no-op when it exists), `start` (with the window; sway places it),
`snapshot` (saves `clean` after a boot with nothing installed), `restore`
(loads `clean` through the emulator console, port 5554, `auth` with
`~/.emulator_console_auth_token`, `avd snapshot load clean`, then waits for
`sys.boot_completed`; works when adb is cut), `install` (the debug APK,
refusing when the package is already there), `provision` (`dpm
set-device-owner` of the beta's receiver, then opens the app), `shot` (a
screenshot to a path, by adb when up, else by the console's
`screenrecord screenshot`), `tap TEXT` (finds the node whose `text` is TEXT
in a `uiautomator dump` and taps its centre). `--serial` defaults to
`emulator-5554`.

**Leaves alone.** The app. The AVD that exists already is reused.

**Files.** `tools/emulator/emulator.py`, `tools/emulator/README.md`
(the commands and the traps), AGENTS.md's Commands section (one line per
subcommand).

**Done when.** From the main checkout: `restore` brings back a device with
no Shinkan; `install` then `provision` shows the held home of the beta;
`tap Parent` opens the door; `shot` writes a PNG both before and after adb
is cut (cut it on purpose with `adb shell settings put global adb_enabled
0`); `restore` again returns a clean device. The checks of SPEC §10 are
written as the README's checklist.

**Traps.** The AVD exists since 2026-11-01 with the snapshot `clean`.
`pm enable`/`pm disable` on a third-party component need `adb root`; never
`install -r` over the provisioned app. The emulator window must not be
moved or resized (machine rule 9).

### 2. The PIN [§9.1, §8.2, §8.3]

**Builds.** `core/`: `PinGate`, pure: given the count of wrong attempts,
the seconds to wait before the next (0, 0, 0, 5, 10, 20, 40, …, capped at
an hour), and `Pin` as it is. `app/`: a PIN page used by the first opening
after the hold (set it, twice), the parent door (enter it), the share
target (enter it before *Block*) and release (enter it again); the wait
shown as a countdown; the door closes to the home after two minutes
without a touch. `PolicyStore.pinHash` exists; add the attempt count and
the last attempt's time to the store.

**As built.** The PIN page has its own keypad (no keyboard; `tap 4` drives
it). The door's idle time is read in the beta from the system property
`debug.shinkan.door_idle` (seconds); the door also closes on `ON_STOP`.
The check found the filter's reload, sent by the share target before the
hold had started the filter, killing the app (a `startForegroundService`
that never reached `startForeground`); a reload now starts a filter that
is not up.

**Leaves alone.** Everything the PIN gates: the door's contents stay the
skeleton's.

**Files.** `core/src/main/kotlin/shinkan/core/Pin.kt` (add `PinGate`),
`core/src/test/.../PinTest.kt`, `app/.../ui/PinPage.kt`,
`app/.../ui/ShinkanApp.kt`, `app/.../filter/ShareActivity.kt`,
`app/.../admin/PolicyStore.kt`, strings.

**Done when.** `PinTest` covers the wait sequence and the cap; on the
emulator, a wrong PIN shows the wait and a right one opens the door; the
door is back to the home two minutes after the last touch (shorten the
timeout by a debug-only constant, never by a shipped setting); the share
target asks for the PIN.

### 3a. The engine [§4.1, §4.2, §4.4, §4.6, §4.7]

**Builds.** The policy model of the spec, replacing `allowed`: `Policy(mode,
plans, closed, windows, volumes, restrictions)`; `Mode { CLOSED, OPEN }`;
`Door { BROWSER, PLAYER, DEVICE }`; `Plan(days, stages)`; `Stage.Span(from,
to, doors)` and `Stage.Budget(doors, minutes, rest: Rest?)`; `Rest.Minutes(n)`
and `Rest.Parent`; `PlanState(stage index, seconds spent in it, rest end)`
as the running state the app stores. Functions: `Policy.openAt(now, state):
Set<Door>`; `Policy.closedPackagesAt(now): Set<String>` for the open device;
`Policy.nextChange(now, state): LocalDateTime?` (the next clock edge, or
`now` plus the budget's remainder, or the rest's end); `PlanState.advance`
rules as §4.7 words them. `PolicyText` parses and renders the whole §4.4
form: `mode`, `plan` with indented stages, `close`, `window`, `volume`,
`restrict`; `allow` is gone. The smallest change in `DeviceHold.applyPackages`
and `ShinkanApp.HomePage` that keeps the app building and the skeleton's
behaviour (everything suspended on the closed device).

**Leaves alone.** Pages, counting, lock task: 3b and 3c.

**As built.** `PlanState(day, stage, spent, restEnd, restParent)`: the plan
day is kept so a new day starts fresh, and `rest parent` is a flag, not a
time. Beside the functions named: `Policy.resolve` (the state carried to a
moment by the clock), `count` (use added), `openNow`, `budgetLeft`,
`nextOpening` (for 3b's greyed doors). The day's edges are written into
SPEC §4.7. `DeviceHold.applyPackages` suspends every launchable package on
the closed device and the closed ones outside their windows on the open
one, and pins Shinkan alone in lock task; the home shows nothing to open
until 3b.

**Files.** `core/.../Policy.kt`, `core/.../PolicyText.kt`, `PolicyTest.kt`
(rewritten), a new `PlanTest.kt`; `app/.../admin/DeviceHold.kt`,
`app/.../ui/ShinkanApp.kt`.

**Done when.** Tests: both examples of §4.4 parse and render back
identically; the three-stage weekday plan opens both doors at 09:59 and
only the player at 10:00; thirty minutes of the player end the budget and
start a ninety-minute rest; the rest's end opens the browser alone; a span
crossing midnight belongs to its first day; `rest parent` never ends by
clock; `nextChange` gives the right edge in each case; an `open` policy
closes a package outside its windows and never a door. `./gradlew :core:test
:app:assembleDebug` passes.

### 3b. The closed home [§4.1, §8.1, §8.6]

**Builds.** `DeviceHold` on the closed device: Shinkan set as the default
home by the device owner itself (`addPersistentPreferredActivity` with the
HOME filter on `MainActivity`), `setLockTaskPackages(admin, [self])`,
`setLockTaskFeatures(admin, LOCK_TASK_FEATURE_NONE)`, and `MainActivity`
calls `startLockTask()` when it is owner and the mode is closed. The home
page: two large buttons, *Browser* and *YouTube*, one above the other in
portrait and side by side in landscape (`LocalConfiguration.orientation`),
each greyed with its next opening time when closed, each opening a stub
door page that names the block that fills it (5 or 6). Landscape on every
page: no `screenOrientation` in the manifest, pages laid out for both. The
sumi theme in `Theme.kt` and `themes.xml` (`values-night/`), following
`isSystemInDarkTheme()`. The debug build's adb exception of SPEC §10.

**Leaves alone.** Counting (3c), ceilings (3d), the editor (3e).

**As built.** The hold is applied when the PIN is set at the first opening
(SPEC §3.1), and `MainActivity` enters lock task in `onResume` once the PIN
is set. The open form clears the persistent home and the lock task packages
(the rest of 7a waits). The greyed door uses `Policy.nextOpening`; the home
reads the plan state as fresh until 3c keeps it. `emulator.py store KEY
FILE` writes the policy or the block list into the beta's store and ends
its process through `run-as`: `am force-stop` does not reach a device
owner, and the closed home comes back by itself.

Two faults of block 0 found by the check: the filter read the networks
without `ACCESS_NETWORK_STATE` and killed the app at the first forwarded
query (the permission is added, the seventh, SPEC §5.1); and lockdown with
the DNS-only route leaves the held device no network but DNS (SPEC §9.4,
*Open* below).

**Files.** `app/.../admin/DeviceHold.kt`, `app/.../MainActivity.kt`,
`app/.../ui/ShinkanApp.kt` (split pages into `ui/HomePage.kt`,
`ui/DoorPage.kt`), `app/.../ui/Theme.kt`, `res/values/themes.xml`,
`res/values-night/themes.xml`, strings, `AndroidManifest.xml` (no
orientation attribute).

**Done when.** On the provisioned emulator: the home is Shinkan's two
buttons; Home, Back and Recents do not leave it; the launcher is not
reachable; `adb shell settings put system accelerometer_rotation 0` then
`user_rotation 1` lays the doors side by side; `adb shell cmd uimode night
yes` shows sumi, `no` shows rice paper; a stub door opens and closes; adb
stays up on the debug build.

**Traps.** The launcher alias trap of §8.5 (the task finishes when its alias
is disabled). A device owner may start lock task from its own activity
without a prompt only when its package is in `setLockTaskPackages`.

### 3c. The counter and the rest page [§4.7, §8.7]

**Builds.** `app/.../plan/PlanClock.kt`: a receiver for `ACTION_SCREEN_ON`,
`ACTION_SCREEN_OFF`, `ACTION_USER_PRESENT`, registered by `FilterService`
(always running), and the doors' lifecycle reported by `DoorPage`; it
accumulates seconds into `PlanState` through `PolicyStore` (device-protected,
survives reboot), and on each change asks `DeviceHold.apply`, which uses
`Policy.openAt` and `nextChange` and sets the exact alarm. When a budget is
spent: a local broadcast the door pages pause on (`Door.pause()`), then the
rest page. `RestPage`: the ensō ring on a Compose `Canvas`, an arc of
varying stroke drawn as three overlaid arcs of different widths and
alpha, in vermilion (`gate`, or the lighter vermilion on sumi), closing
clockwise with the rest; the minutes left in large figures; whole and
still for `rest parent`; the *Parent* link. Both orientations.

**Leaves alone.** The open device's `device` stages (7b).

**Files.** `app/.../plan/PlanClock.kt`, `app/.../filter/FilterService.kt`
(registers it), `app/.../admin/PolicyStore.kt` (state), `app/.../admin/
DeviceHold.kt`, `app/.../ui/RestPage.kt`, `app/.../ui/DoorPage.kt`.

**Done when.** With `player 2 rest 3` on the emulator: the player stub
open, after two minutes the rest page shows with the ring open; `adb shell
input keyevent KEYCODE_SLEEP` during the budget stops the count (the budget
outlasts the sleep by the sleep's length); after three minutes the home is
back and the browser stage is open; `adb reboot` in a rest comes back in
the same rest with the same end; `rest parent` stays until *Open now* on the
door.

**As built.** `PlanClock` counts whole seconds while a door page is
resumed, the screen interactive and the keyguard unlocked, ticks every 15 s
or just past the budget's end, and on a change of what is open emits
`pauses` and calls `DeviceHold.apply`. The state is kept by
`PolicyStore.planState` in the form of `PolicyText.renderState` (`day=…
stage=… spent=… rest=…|parent`); `emulator.py store plan -` with empty
input resets it. `PlanClock.Screen` is registered by `FilterService`; the
screen coming on applies the hold again. The parent door shows the stage,
what is left and *Open now*; the home shows the minutes left on an open
door.

The check found three faults, all fixed: `setExactAndAllowWhileIdle`
throws without `SCHEDULE_EXACT_ALARM` even for a device owner, which
killed the app at the budget's end (the alarm is exact only when
`canScheduleExactAlarms`, and `PlanClock.edgeAt` times the edge in the
process); after that crash the system resumed the launcher's old task
instead of the persistent home (the other homes are suspended on the
closed device); and after a reboot the launcher came up before the first
unlock (`MainActivity` is direct-boot aware). The ensō was redrawn as one
tapering stroke over a faint guide ring, and the home's doors got drawn
marks (`door_browser.xml`, `door_player.xml`), asked for by the owner.

Checked on the emulator, 2026-11-02, with `player 2 rest 3`, `browser 10`:
the rest page at 2 min of use plus the 20 s of a `KEYCODE_SLEEP` in the
middle (no keyguard under lock task); `adb reboot` in the rest comes back
on Shinkan in lock task with the same end; the home with the browser stage
after the rest; `player 1 rest parent` stays until *Open now*; landscape
and sumi.

### 3d. The volume ceiling of the doors [§4.6]

**Builds.** `MainActivity.onKeyDown` for `KEYCODE_VOLUME_UP` and `_DOWN`
while a door is in front: `AudioManager.setStreamVolume(STREAM_MUSIC, …)`
never above the door's ceiling, a share of `getStreamMaxVolume`; on opening
a door whose ceiling is below the current volume, the volume is set to the
ceiling; `setVolumeControlStream(STREAM_MUSIC)` on the door pages. The
ceiling comes from `Policy.volumes[door]`.

**Leaves alone.** The device ceiling (7c), ringer and alarm streams.

**Files.** `app/.../MainActivity.kt`, `app/.../ui/DoorPage.kt`.

**Done when.** With `volume player 20`: inside the player stub, volume up
stops at 20 % (`adb shell dumpsys audio | grep -A3 STREAM_MUSIC` shows the
index), volume down works; on the home page the keys are the system's.

**As built.** The arithmetic is `Volume` in `core/` (`ceiling`, `step`,
`opening`, with `VolumeTest`); the keys are taken in
`MainActivity.dispatchKeyEvent`, not `onKeyDown`, so the browser's WebView
and the player's views of blocks 5 and 6a cannot take them first;
`PlanClock.front` says which door is in front; `ui/DoorVolume` sets the
stream control and brings the stream down as a door opens. Checked on the
emulator, 2026-11-02: the speaker's music stream (15 steps) at 5 came down
to 3 as the player stub opened, three presses up kept 3, one down gave 2;
on the home the system's volume dialog took the keys. `cmd media_session
volume --set` sets the "default" device, not the speaker: read the
speaker's index in `dumpsys audio`. Found afterwards: the panel a press
shows has a slider that set the stream to any index, past the keys.
`DoorVolume` now also registers, while the door is in front, a receiver of
`VOLUME_CHANGED_ACTION` that pulls the stream back to the ceiling
(`DeviceVolume.clamp` with the door's percent). Checked on the emulator,
2026-11-08, `volume player 20` on the held closed device: the slider dragged
to the top, systemui set 4 to 15 one by one and Shinkan set each back to 3
within some 10 ms (`dumpsys audio`'s `setStreamVolume` events); the
receiver is gone once the door closes. Then, so that no step above the
ceiling is heard at all, the keys stopped asking for the system's panel:
the door draws its own bar (`ui/VolumeBar`, fed by `DoorVolume.shown`,
1.5 s after the last press, full at the ceiling), and the clamp stays for
the rest. Checked the same day on the emulator: one press down showed 2 of
3, two up a full bar with the stream at 3, no system panel in the window
list, the bar gone after 1.5 s; on the home a press still brought the
system's panel.

### 3e. The parent's editor [§8.2, §4.4]

**Builds.** The door's pages for the form (two radio buttons), the plans
(a list of days-sets, each a list of stages added, edited, reordered,
removed, with time pickers and minute fields), the closed apps of the open
device (the launchable list with a check and windows each), the volumes,
the restrictions with the two warnings, the theme pin (`system`, `rice
paper`, `sumi` in `PolicyStore`), and the text view: the policy as
`PolicyText.render`, editable, parsed on save with the `Malformed` line
shown. *Apply now* runs `DeviceHold.apply`.

**Leaves alone.** The block list's pages (block 4 adds the categories, 6d
the segments).

**Files.** `app/.../ui/ParentPage.kt` and sub-pages under `ui/parent/`,
`app/.../ui/Theme.kt` (the pin), strings.

**Done when.** On the emulator: a plan built on the door renders to the
text of §4.4 and back; a malformed line pasted in the text view names its
line; the theme pin overrides the system; every page works in landscape.

**As built.** The door is `ui/ParentPage.kt`, a hub of sections with a
draft; the sections are `ui/parent/` (`PlansPage` with the stage dialog,
`AppsPage` with the window dialog, `Pages.kt` for the form, volume,
restrictions, theme and text, `Common.kt`). Times are typed as `HH:MM`
(`PolicyText.time`, which also takes `H:MM` and `HHMM`) rather than picked
on a clock face: the policy's own form, and drivable by adb. The two
warnings are defined in SPEC §8.2. Stages are drawn with marks
(`ui/StageLine.kt`; `door_device`, `mark_budget`, `mark_rest`,
`mark_parent`), asked for by the owner. Found by the check and fixed: a
rotation recreated the activity, whose stop closed the door and dropped
the draft (`configChanges` on `MainActivity`); Back on the door dropped an
unapplied draft without a word (it now asks); dialogs drew in the
toolkit's lavender (the surface containers are set in both themes).
`emulator.py type` types lines into a field (`--field N --clear`), which
the check of the text view needed: `input text` has no newline, and a
Compose field takes no Ctrl+A from `input`.

Checked on the emulator, 2026-11-02: the weekday and weekend plans of
§4.4 built by taps render in the text view as §4.4 writes them; the §4.4
text with `volume player loud` says "Line 10: volume is 0 to 100"; the
§4.4 text used, applied and read from the store equals §4.4 line for line;
sumi pinned with the system light; the leave dialog; restrictions with
both warnings, volume, plans and a stage dialog in landscape.

### 3f. The home over the lock screen; the ensō on the doors [§4.1, §8.1]

Asked by the owner on 2026-11-02: the child's home is never behind the
device's own lock screen, even with a device PIN; and during a rest the
doors show a small ensō in its current state.

**Builds.** `MainActivity.setShowWhenLocked` on the held closed device;
`PlanClock` counts a door in front with the screen on, no keyguard check;
`DoorPage` says *opens once a parent has unlocked* before the first unlock
after a boot (`UserManager.isUserUnlocked`). `HomePage` keeps its doors
during a rest: the spent budget's doors draw `Enso` small in place of
their mark, with the minutes left, looking again every five seconds;
`RestPage` stays for the open device (7b).

**Done when.** On the emulator with `adb shell locksettings set-pin 1234`:
`KEYCODE_SLEEP` then `KEYCODE_WAKEUP` shows Shinkan's home, not the PIN
pad, and a door opens and counts; after `adb reboot` the home shows over
the keyguard and a door says it waits for the unlock. With `player 1 rest
2`: after a minute the player's door is greyed with a small ensō that
closes over the two minutes, the browser's door says when it opens.

**As built.** The check found that after a reboot nothing could bring up
the device's lock screen: lock task with no features turns the keyguard
off, so *Unlock* (`requestDismissKeyguard`) on the locked door did nothing.
Lock task now keeps `LOCK_TASK_FEATURE_KEYGUARD`, and the home still shows
over it. Checked on the emulator, 2026-11-02, with `locksettings set-pin
1234`: the home after a sleep and wake and after `adb reboot`; the player's
door said it waits for the unlock, *Unlock* brought up the PIN pad, 1234
unlocked (`RUNNING_UNLOCKED`); with `player 1 rest 2` the YouTube door
drew the small ensō closing over the rest and the browser's door said when
it opens.

### 4. The built-in block list [§6.5]

**Builds.** `tools/blocklist/refresh.py` (Python): downloads Hagezi Multi
Normal in wildcard-domain format and StevenBlack's `extensions/gambling`,
`porn`, `fakenews`, `social` hosts files with their licence texts into
`app/src/main/assets/blocklist/`, writes `VERSIONS.md` with the dates and
commits fetched; run by the maintainer before a release, never by the
app. `core/`: `BuiltinList` (a `Set<String>` of domains and the suffix walk
`a.b.example.org` → `b.example.org` → `example.org`), `Blocklist` gains
`categories: Set<Category>` and `passes: Set<String>`, `blocksHost` consults
parent sites, then the built-in set for the enabled categories, then
`passes`; `BlocklistText` gains `pass example.org` and `category gambling`.
`app/`: `BlocklistStore` loads the assets once into memory; the door's
block-list page gets the four category switches.

**Leaves alone.** The filter's packet path.

**Files.** `tools/blocklist/refresh.py`, `app/src/main/assets/blocklist/*`,
`core/.../net/Blocklist.kt`, `BlocklistText.kt`, `BlocklistTest.kt`,
`app/.../filter/BlocklistStore.kt`, the door, strings, `LICENSE` notes in
`README.md` (the lists' licences named).

**Done when.** Tests: the suffix walk, a `pass` over a built-in name, a
category off. On the emulator (debug, adb up): `adb shell ping -c 1
ads.doubleclick.net` fails to resolve, `ping -c 1 example.org` resolves,
and a gambling host resolves until the category is switched on. The APK
grows by the lists and nothing else (`aapt2 dump permissions` unchanged).

**As built.** StevenBlack's extensions are taken alone from
`alternates/<name>-only/hosts`; each merges several upstream sources, whose
licences `refresh.py` reads from their `update.json` into `VERSIONS.md`
(two porn sources are CC BY 4.0). The lists are not a `Set<String>`: the
tool writes them sorted by bytes and `core/.../net/BuiltinList` searches
the file's bytes in place (`Builtin` holds ads and the four categories;
`BuiltinLists` in the app reads the assets once). `ShippedListsTest` loads
the shipped files, so a list out of byte order fails the build's tests.
The door's block-list page (`ui/parent/BlocklistPage.kt`) has the switches
and the list as text, saved at once with a filter reload.

Checked on the emulator, 2026-11-02, with the lists of that day (175 760
names of ads, 4 363 gambling, 47 667 porn, 2 180 fake news, 586 social):
`pagead2.googlesyndication.com` is refused (Hagezi Normal lists
`googlesyndication.com`; it does not list `ads.doubleclick.net`, so the
check's first name changed); `example.org` and `www.bet365.com` resolve
(then `connect: Permission denied` under lockdown); the gambling switch on
the door refuses `williamhill.com` (a name asked before the switch is
answered from the resolver's cache until its time runs out); `pass
googlesyndication.com` lets `tpc.googlesyndication.com` resolve. The
debug APK grows by about 2 MB; `aapt2 dump permissions` is as on main.

### 5. The browser door [§7.6, §2.1]

**Builds.** `core/.../net/FilterList.kt`: a parser and matcher for the
network rules of EasyList and EasyPrivacy (Adblock Plus syntax): `||host^`,
`|` anchors, plain substrings with `*` and `^`, exceptions `@@`, the
options `third-party`, `~third-party`, `domain=`, and the type options
`script`, `image`, `stylesheet`, `xmlhttprequest`, `subdocument`, `font`,
`media`, `other`; every other rule (cosmetic `##`, `#@#`, `$csp`,
`$redirect`, `$removeparam`, regex rules) is dropped at parse time and
counted. Pure, with tests from real lines of the lists. `tools/blocklist/
refresh.py` also fetches `easylist.txt` and `easyprivacy.txt` into the
assets. `app/.../ui/BrowserPage.kt`: a `WebView` with
`shouldInterceptRequest` returning an empty response for a blocked
request, JavaScript on, third-party cookies off, no file access, a start
page the parent sets, an address bar, back, reload; `onPause` and
`pauseTimers` on `Door.pause()`; the ceiling of 3d; downloads off; no
history list, cookies and storage kept so sites work.

**Leaves alone.** DNS: the WebView resolves through the system, which the
filter answers.

**Files.** `core/.../net/FilterList.kt`, `FilterListTest.kt`, the assets,
`app/.../ui/BrowserPage.kt`, `app/.../ui/DoorPage.kt` (the stub replaced),
strings, SPEC §7.6 (what the browser keeps, once decided).

**Done when.** Tests: twenty real rules, each with a URL it matches and
one it must not, the options above, an exception beating a block. On the
emulator: `https://example.org` renders; a page that loads
`https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js` (served
from a local test page) shows the request blocked in the page's own
error handler; a rest pauses a playing video on the page; the ceiling holds.

**As built.** `core/.../net/FilterList` (indexed by host and
by token; `FilterListTest` with 25 real rules, the exceptions, the dropped
kinds and the type guess; `ShippedFilterListsTest` on the shipped lists:
about 108 000 network rules, parsed in 0.2 s on the desktop),
`core/.../net/Address`, the `start` line, `app/.../browser/Filters`,
`ui/BrowserPage.kt`, a *Browser start page* section on the door,
`refresh.py` writing `assets/filters/`. Two findings changed the design:
Shinkan's own traffic was routed into its DNS-only tunnel and reached
nothing (`addDisallowedApplication` of itself, and the browser checks every
host against the block list, SPEC §5.5), which also gives 6a its pass
without a uid lookup; and the emulator draws no Chromium page content on
its software GPU (Chrome too), then crashed on Chrome's Vulkan device and,
from then on, at every boot (`kvm_user_backed_ram_map: error registering
slot: File exists`; a KVM module reload and a recreated AVD did not help,
then emulator 37.2.13 booted again). `emulator.py start` passes `-feature
-Vulkan`; the beta's `debug.shinkan.webview_software` draws the WebView in
software, which this emulator needs to show page content.

Checked on the emulator (37.2.13), 2026-11-02, with the software WebView
switch on: a test page from the host through `adb reverse tcp:8000
tcp:8000` at `http://127.0.0.1:8000/test.html` (the beta's uid does not
reach 10.0.2.2), with `pass googlesyndication.com` on the block list so
only EasyList could stop the ad script: the page's own handler said "ad
script: blocked" (`blocked SCRIPT …adsbygoogle.js` in the beta's log) and
"first party: loaded"; `https://example.org` rendered; with `volume
browser 20` the speaker stayed at 3 of 15 through four presses up; with
`browser 1 rest 2` a tone playing on the page stopped as the budget ran out
(no player of Shinkan's left in `dumpsys audio`) and the rest page showed.

### 6a. The player: playback and search [§7.1, §7.2, §5.5]

**Builds.** Dependencies: NewPipe Extractor (GPL-3.0, JitPack, as NewPipe
itself), AndroidX Media3 ExoPlayer (Apache-2.0), OkHttp (Apache-2.0) for
the extractor's `Downloader`; check the merged manifest after adding them.
`app/.../player/`: the `Downloader` on OkHttp with a fixed desktop
user agent; a `PlayerPage` with search, a result list (title, uploader,
duration, thumbnail), a stream page with Media3 playing the best
progressive stream, full screen in landscape; the channel page by
uploader. `FilterService` answers a query from Shinkan's own uid
unfiltered: `ConnectivityManager.getConnectionOwnerUid(IPPROTO_UDP, source,
destination)` for the datagram just read, compared with `Process.myUid()`
(§5.5; the family of §7.1 is blocked for every other app from 6c).

**Leaves alone.** The creator list (6b), segments (6d).

**Files.** `gradle/libs.versions.toml`, `app/build.gradle.kts`,
`settings.gradle.kts` (JitPack), `app/.../player/*`, `app/.../ui/
PlayerPage.kt`, `app/.../filter/FilterService.kt`, strings.

**Done when.** On the emulator: a search returns results, a result plays
with sound under the ceiling, rotation goes full screen; `aapt2 dump
permissions` unchanged; the merged manifest shows no new component; with
`site youtube.com` on the block list the player still plays while `adb
shell ping -c 1 www.youtube.com` fails to resolve.

**As built.** No uid lookup in the filter:
Shinkan is outside its tunnel since block 5. `app/.../player/`
(`Extractor`, `Media`, `Images`), `ui/PlayerPage.kt`; core-library
desugaring for the extractor's newer Java APIs; keep rules for Rhino and
the extractor in `proguard-rules.pro` (the release build passes R8).
Checked from the host on 2026-11-02 with a throwaway JVM test through the
same downloader: a search returned 15 videos with their uploaders'
`/channel/UC…` addresses, a video resolved to a 360p progressive stream and
20 related videos. `aapt2 dump permissions` shows the seven once Media3's
`WAKE_LOCK` is removed; the merged manifest has no component from the new
libraries.

The emulator check found three faults, fixed: the filter did not come back
after Shinkan's process was killed (the home now starts it); rotating a
playing video crashed (one player view placed by two `AndroidView`s, now
detached first); and the emulator's own H.264 decoder fails on its first
frames, so the beta prefers Android's software decoders when
`debug.shinkan.software_codecs` is `1`, and decoder fallback is on for
all. Checked on the emulator, 2026-11-02, with `site youtube.com` on the
block list and `volume player 20`: `ping www.youtube.com` says unknown
host while the player's search for "kurzgesagt black holes" lists results
with thumbnails; the first plays with sound at 3 of 15 through four
presses up, with its uploader and related videos below; landscape fills
the screen with the video and portrait comes back.

### 6b. The player: the creator block list applied [§6.3, §7.1]

**Builds.** Every list the extractor returns (search, related, channel
contents, comments, a channel page itself) filtered by
`Blocklist.creators` on the uploader's url or id (`Creator.ref` normalised
as `Link.parse` does); a blocked channel page says so instead of loading.
Pure matching in `core/` (`Blocklist.hidesUploader(url)`), with tests.

**Done when.** Tests for `@handle`, `/channel/UC…`, `/c/`, `/user/` forms.
On the emulator: with `creator youtube @somehandle` on the list, that
channel's videos are missing from search and related, and the channel
page is refused.

**As built.** `Link.creatorRef`,
`Blocklist.hidesUploader` and `unresolvedCreators` in `core/`
(`CreatorTest`: the four forms, case, aliases); `app/.../player/Creators`
resolves blocked handles and names to channel ids through the extractor.
Checked from the host on 2026-11-02 with a throwaway JVM test:
`@kurzgesagt` resolved to `UCsXVk37bltHxD1rDPwtNM8Q`, and with it blocked
13 of 15 results for "kurzgesagt black holes" were hidden (the two kept
were another channel, *Dinge Erklärt – Kurzgesagt*). The player shows no
comments yet, so there is none to filter.

Checked on the emulator, 2026-11-02, with `creator youtube @kurzgesagt
Kurzgesagt` on the list: the search "kurzgesagt black holes" showed only
the four videos of *Dinge Erklärt – Kurzgesagt*, and a played video's
related list had none of *Kurzgesagt – In a Nutshell*. A blocked channel's
page cannot be reached from inside the player, whose lists never show it;
its refusal waits for a shared video or channel (6c).

**The quality selector**, asked by the owner on 2026-11-02 (at least 1080p,
or the screen's own height). `core/`: `Quality` (the height asked for, the
heights on offer, the stream chosen) with `QualityTest`. `app/`:
`Media.streams` and `Media.source`, the quality button and menu in
`PlayerPage`. Checked on the emulator, 2026-11-02: an ordinary video opens
at 1080p60 with sound, offers 2160p down to 144p, plays past a minute with
no 403, and switches to 720p in place; a video made for kids opens at
360p, the only height offered. The iOS client's streams were tried first
and stopped with 403 after 1 to 9 MB (no proof-of-origin token).

**The stalls**, reported by the owner on 2026-12-08: a video played a
second or two and stopped, and the play button gave two seconds more;
at other times the platform "did not answer". Measured from the host
with the emulator's own addresses: a visionOS stream asked for with no
end (`bytes=0-`, all Media3 sends) came at about 1.8 to 2 times its
average bitrate (567 KB/s for a 2.3 Mbit/s 1080p60, 2.9 MB/s for a
13 Mbit/s 2160p60), whatever the range's start or the user agent, while
ranges of 1 to 10 MiB came at 3 to 21 MB/s; once, a second request with
no end beside the emulator's own got nothing in 15 s. On the emulator one
video in six stalled 2.9 s after it began. And when the extractor's
visionOS request fails it says nothing and offers the iOS and Android
streams, which stop with 403 within the first megabytes. `core/`:
`Ranges` with `RangesTest`; `app/`: `RangedDataSource` (10 MiB at a
time), `Media.streams` (a picture alone or a sound only from visionOS),
`Extractor.streamInfo` (one more try), the recovery and the buffering
wheel in `PlayerPage`. Checked on the emulator, 2026-12-08: the ranges
follow each other (0, 4.0, 14.5, 25.0, 35.5 MB …), the first 3.2 MB in
0.7 s where 0.5 MB had taken 1.1 s, the buffer holds 50 s ahead, and
2160p loads at about 9 MB/s; with the line taken away 70 s (`svc wifi
disable`, `svc data disable`) the player prepared again three times, a
second apart, then said the platform did not answer, and with the line
back the play button played on and the words went. The 403 of an expired
address (the streams asked for anew) was not brought about.

**Videos made for kids**, reported by the owner on 2026-12-11: on the
tablet every video said the platform did not answer. The extractor's
answer had no stream at all (`Could not get any stream`): the platform
refuses every video made for kids to the visionOS and Android VR clients
("This video is not available"), while ordinary videos play; the iOS and
Android clients are given them, but stop with 403 after about 2 MB with
no proof-of-origin token. NewPipe has the same failure (NewPipe#14015,
open), and Extractor 0.27.1 does not change it. The iOS producer client
(`IOS_PRODUCER`, the one yt-dlp falls back to) is given them as H.264 up
to 1080p and AAC, served to the end. `app/`: `player/Producer` (the
request, the streams built as the extractor builds its own, and
`Producer.Fallback`, the extractor's YouTube stream extractor with those
streams added when visionOS gave none), `Extractor.streamInfo` through it,
`Media.streams` and `Media.source` taking its addresses with its user
agent. Checked on the tablet's own line with the new build's classes run
beside the installed app (nothing installed): two kids videos get six
heights up to 1080p and an AAC sound from the producer, an ordinary one
still the visionOS streams. Checked on the emulator: a two-hour Nick Jr.
video plays at 1080p for nearly five minutes, and resumes and plays at 72
of its 119 minutes. A daily `job-timer` job on MONOLITH
(`newpipe-kids-fix`) reports when NewPipe moves on it. When the platform
closes this client too, `Producer` is the one file to rebuild.

### 6e. The player's modes, screens and history [§7.1.1]

Asked by the owner on 2026-11-02: a block list and an allow list of
creators, two screens instead of Grayjay's many (Home and Creators), then
a history with positions, then the three as icons at the bottom.

**As built.** `core/`: `PlayerMode`, `Blocklist.allowed` and the mode in
`hidesUploader`; `player` and `allow` lines in `BlocklistText`; `History`
(at most 100, newest first, resume from the stopped position unless within
ten seconds of the end, tab-separated text), with `PlayerModeTest` and
`HistoryTest`. `app/`: `player/PlayerHistory` (a file in the app's
storage), `Creators.allowed`, the bottom bar with `nav_home`,
`nav_creators`, `nav_history`; the door's block list page has the mode
and *Clear the player's history*; the share page *Allow in the player*.
Back from search results returns to Home.

Checked on the emulator, 2026-11-02: in the block mode a video watched 40 s
appears on History with its progress and its uploader on Creators, and
reopened plays from 0:39; in the allow mode with `@kurzgesagt` Home lists
its newest videos, Creators lists it and opens its channel, a search for
"black holes" shows its videos alone; sharing `youtube.com/@veritasium`
and tapping *Allow in the player* adds it to the allowed; the door's switch
back to the block mode keeps the allowed; *Clear the player's history*
deletes the history.

**Lists by the page** (asked by the owner on 2026-11-03: Home and a
creator's channel stopped at about twenty videos, Home at forty). `core/`:
`Feed`, the merge of several creators' pages newest first that stops where
a creator's next page is needed, with `FeedTest`. `app/`: `player/Pages`
(`Pages.Of` for a search or a channel's tab through the extractor's next
page, at most three requests for one video shown; `Pages.Merged` for Home);
`PlayerPage` fetches the next page five rows before the end, shows a bar
while it comes, a retry when it fails and *Show more* when a page brought
nothing, and keeps a list's place while a video plays. Checked on the
emulator, 2026-11-03: in the allow mode with `@kurzgesagt` and
`@veritasium`, Home ran past 100 videos in 14 swipes and Kurzgesagt's
channel past 70 in 10; in the block mode the search "black holes" past 70
in 12; in the allow mode the search "pasta recipe" stopped on *Show more*;
a video opened from deep in Home and closed returned to the same rows.
Channel videos carry dates only as "1 year ago", so Home's order within
such a span follows the creators' order.

### 6c. The player: a shared video; the official app held [§7.3, §6.2, §6.3]

**Builds.** `ShareActivity` for `Link.Item`: the extractor's `StreamInfo`
gives the uploader, shown by name, blocked as a creator on *Block* (the
`share_item_later` string goes). When the first creator is added:
`BlocklistStore` adds the YouTube family as a site and `DeviceHold`
suspends the official app's packages (`com.google.android.youtube`,
`com.google.android.apps.youtube.*`), telling the parent on the door.

**Done when.** On the emulator: sharing a video URL to *Block in Shinkan*
names the channel and blocks it; the family appears on the list and
`www.youtube.com` stops resolving for `ping` while the player plays.

**As built.** `core/`: `Blocklist.holdingFamily` (the first YouTube creator
on either list brings the family, whichever way it came; a later one leaves
a family the parent took off) and `holdsPackage` (`site youtube.com` is the
one switch for the official apps, so the parent lifts both by one line).
`app/`: `Creators.ofVideo` reads the uploader through the stream extractor
alone, after the PIN; `BlocklistStore.change` is the one path for an edit
(family, filter reload, `DeviceHold.applyBlocklist`); the share page also
offers *Allow in the player* for a video; the door's block list page says
what is held. A list from before this block, with creators and no family,
stays as it is until the parent adds the family.

Checked on the emulator, 2026-11-04: `youtu.be/dQw4w9WgXcQ?si=abc` shared
after the PIN named *Rick Astley* with the first-creator notice; *Block*
stored his channel id and the six family sites. `m.youtube.com`,
`music.youtube.com`, `youtu.be`, `i.ytimg.com` and `rr3.googlevideo.com`
were refused at once and `www.youtube.com` once its cached answer ran out
(asked just before the block, it kept resolving for a while, as in block
4), `www.wikipedia.org` resolved. The search "rick astley never gonna"
listed other uploaders only, and one played with sound, its frames moving.
A video that does not exist said so and offered *Try again*. On the open
form, with *Apply now* on the door: nothing suspended on an empty list; a
creator typed into the door's text brought the family, the notice and both
YouTube packages suspended, Chrome not; `site youtube.com` taken off
resumed both and the family stayed off. `emulator.py store` does not apply
the hold: use the door's *Apply now*.

### 6d. The player: SponsorBlock segments [§7.5, §2.1]

**Builds.** `app/.../player/Segments.kt`: `GET
https://sponsor.ajay.app/api/skipSegments/<prefix>?categories=[…]` with the
first four hex characters of the SHA-256 of the video id, the response
filtered to the video's own entry, the segments skipped by a Media3
position listener; the categories on the door (`sponsor`, `selfpromo`,
`interaction` on by default; `intro`, `outro`, `preview`, `music_offtopic`,
`filler` off); a mirror address field; the credit line in the player's
about text (data CC BY-NC-SA 4.0). Pure parts in `core/`: the prefix, the
response parsing, the skip decision for a position, with tests. Take the
request shape from Tubular (GPL-3.0) and name the origin in the file.

**Done when.** Tests for the prefix and the skip decision. On the
emulator: a video with known segments jumps past them; the request goes to
the API host only (check in the filter's log at debug level); with the
mirror set to an unreachable address the video plays without skips and the
player says so.

**As built.** `core/`: `Segments` (prefix, address, the answer narrowed,
`skipTo`, `mirror`), `SegmentKind`, the `segments` and `mirror` lines of the
block list, a small `Json` reader since core takes no library, `SegmentsTest`
on entries of a real answer. `app/`: `player/SponsorBlock` (not `Segments`,
which is core's) and a poll of the position five times a second in place of
a position listener, which Media3 does not have; `ui/parent/SegmentsPage`, a
section of its own, *Video segments*. The credit stands on the video's page
where segments were found, the player having no about text. The filter
cannot show the request as this block first said (Shinkan is outside its
tunnel since block 5), so a mirror on the host showed what leaves.

Checked on the emulator, 2026-11-04, with the public API: *Am I crazy for
trying this??* (`ybT8H6QdcDs`, a sponsor segment 7.947 to 45.952 s) played
to 7.952 s and jumped to 45.952 s, the credit under its uploader. With the
mirror `http://127.0.0.1:8000` set on the door (through `adb reverse`), the
one request that arrived was `GET /api/skipSegments/a1b2?categories=…`, the
prefix alone, no cookie, `okhttp`'s own user agent; a served segment of 50
to 200 s took the video from 50.076 s to 200 s and it played on to 3:55.
With `https://mirror.invalid` the note showed and the video played past the
real segment to 0:56 with no skip; with no kind chosen no request was made
and neither line showed. A mirror without a scheme is refused on the page.
The emulator's `c2.goldfish.h264.decoder` fails at each opening and the
software decoder then takes up to a minute at 1080p, which looks like a
stall: read the controls' time, not one frame.

### 7a. The open device: the launcher kept, the named apps closed [§4.1, §4.2]

**Builds.** `DeviceHold` on `mode open`: `clearPackagePersistentPreferred-
Activities`, lock task packages empty, no `startLockTask`; the closed
packages suspended per `Policy.closedPackagesAt`; Shinkan opened as an app
shows the closed apps with their next window and the *Parent* link; the
door's closed-apps page (3e) in use.

**Done when.** On the emulator (debug): the system launcher is the home;
a closed app's icon opens the suspension dialog; a window opens it at its
time; the browser and the player open from the launcher.

**As built.** `core/`: `Policy.doorsAt` (on the open form both doors but in
a rest, since the plan there speaks of `device` alone) and
`Policy.closedApps`. `DeviceHold`: the other homes stay in the list of
packages on both forms, so the open form resumes the launcher the closed
form suspended, which it did not do before; the device's launcher is named
as the persistent home, the highest-priority home that is not Shinkan's,
and cleared again by the closed form and by release. `HomePage` serves both
forms. The doors open from Shinkan's own icon, not from icons of their own:
that needs no alias beside the four of §8.5, whose switching has its trap.

Lockdown stays as it was: other apps on the open device still reach nothing
but DNS, until 11a or the owner's word (*Open* below). The system's dialog
for a suspended app reads "Blocked by work policy … contact your IT admin".

Checked on the emulator, 2026-11-04, going from the held closed form to the
open one by *Apply now*: `resolve-activity` for HOME names the launcher, the
launcher no longer suspended, lock task `NONE`, the Home key lands on it with
no chooser; Chrome (closed) greyed, its icon opening the system's dialog,
Maps untouched; Calendar with a window from 08:55 listed as "Opens at 8:55
AM", resumed at 08:55:06 with nothing touched and gone from the list, Chrome
still suspended; Back leaves Shinkan for the launcher; both doors open. Back
to the closed form by *Apply now*: Shinkan the home again, lock task
`LOCKED`, the launcher suspended, the Home key staying on Shinkan.

### 7b. The open device: `device` stages and the pinned rest [§4.7, §8.7]

**Builds.** `PlanClock` counts screen-on, unlocked time for `device`
stages; when a budget is spent `MainActivity` is started with
`FLAG_ACTIVITY_NEW_TASK` on the rest page and calls `startLockTask()`
(the package is put in `setLockTaskPackages` for the rest's length);
`stopLockTask()` when the rest ends or the parent opens.

**Done when.** With `device 2 rest 2`: two minutes after unlock the rest
page covers whatever app was in front and Home does not leave it; after
two more minutes the launcher is back.

**As built.** `core/`: `Policy.pinnedAt`, the one answer `MainActivity` pins
by on both forms. `PlanClock` keeps what it is counting, so a flush as the
screen goes off adds the last seconds, and counts nothing in a rest.
`DeviceHold.apply` starts the page on each application, which also finds a
boot or the screen coming on in a rest; `ShinkanApp` shows `RestPage` and
steps the task back at the rest's end, unless a parent is on the door. What
was in front returns, the launcher when that was it.

The package is **not** put in `setLockTaskPackages` for the rest's length,
as this block first said. The check found that taking it out again ends a
locked task from the system's side: *Open now* threw the parent off the door
to the launcher, and the timed end only looked right. It now stays permitted
on the open form, which pins nothing by itself, and leaves by `stopLockTask`.
The same check found the last seconds of a rest, up to one tick of 15 s,
charged to the budget after it.

Checked on the emulator, 2026-11-04, by a 15-second reading of the top
activity, lock task and the plan state. `device 2 rest 2` with Maps in front:
the count rose 15 a reading with no door open; at 120 s the rest page covered
Maps, lock task `LOCKED`, and Home and Recents stayed on it; at the rest's
end Maps came back to the second, lock task `NONE`, Shinkan's task behind
it. `device 1 rest parent`: 25 s of `KEYCODE_SLEEP` went uncounted, the 6 s
before it counted; `adb reboot` in the rest came back pinned on *Resting
until a parent opens the doors* with the same state. `device 1 rest 1` twice:
*Open now* through the PIN left lock task `NONE` with the parent on the door
and `spent=0` after 20 s on the rest page; the second rest ended by the clock
as the first did. Not checked: a rest on a device with a screen lock, so the
rest page under a real keyguard.

### 7c. The open device: the device ceiling [§4.6]

**Builds.** `FilterService` registers `AudioManager.VOLUME_CHANGED_ACTION`
and, when `STREAM_MUSIC` exceeds `Policy.volumes[DEVICE]`, sets it back to
the ceiling.

**Done when.** With `volume device 30`, the system volume slider snaps
back to 30 % within a second; lower values hold.

**As built.** `plan/DeviceVolume`, registered by `FilterService` beside
`PlanClock.Screen`; `Policy.deviceCeiling`, the open device's alone; the
arithmetic is `Volume.opening`. The hold also clamps when applied, for a
stream already above a ceiling just set, which the broadcast alone misses.

Checked on the emulator, 2026-11-04, on the speaker's 15 steps, with
`volume device 30` (index 4): a stream at 12 came down to 4 on *Apply now*;
with Maps in front three presses up each read 4 within 0.8 s; down gave 3
and 2, up 3 and 4, and up again 4. On the closed form with the same line the
keys passed 4 freely. The volume keys were the check, not the slider.

### 8. Permissions of the usable apps [§4.5]

**Builds.** `permission <package> deny camera|microphone|location` lines in
`PolicyText`; `DeviceHold` applies `setPermissionGrantState` with
`PERMISSION_GRANT_STATE_DENIED` for the matching runtime permissions; the
door's closed-apps page gets the three switches per app.

**Done when.** Tests for the lines; on the emulator, the camera app with
camera denied shows the system's refusal.

**As built.** `core/`: `Capability` (location is its three permissions),
`Policy.denied`, `denying`, the `permission` line. `DeviceHold.applyPermissions`
over the packages with a launcher entry, for what each declares; anything
not refused and not `DEFAULT` is set back to `DEFAULT`. The switches are
chips under each app, on the open form alone and for what that app asks,
in a `FlowRow`, three in a row breaking *No location* otherwise.

Checked on the emulator, 2026-11-04: *No camera* tapped under Camera and
*Apply now* wrote `permission com.android.camera2 deny camera`,
`dumpsys package` read `granted=false` with `POLICY_FIXED`, and Camera opened
on its own "does not have critical permissions" with no prompt from the
system. Taken off, `POLICY_FIXED` went and the permission stayed refused
until asked for. `pm grant` from the shell got past a denial, and neither
the screen coming on nor a repeated set took it back: the denial is a value
of the system's policy engine (§9.4). Taking the denial off then cleared
`POLICY_FIXED` and left the grant. The chips were seen in English and Russian.

### 9. QR provisioning [§3.2]

**Builds.** `tools/provision_qr.py`: from a release APK's URL and SHA-256,
the JSON of `android.app.extra.PROVISIONING_*` for the receiver, rendered
as a QR PNG (a pure-Python QR encoder, no network). The setup page shows
the QR path beside the adb one.

**Done when.** A factory-reset emulator provisioned by the QR flow (six
taps on the welcome screen) ends on Shinkan's setup page with the hold
applied.

**As built.** `tools/provision_qr.py`, the encoder included, byte mode at
level M; `tools/test_provision_qr.py` reads its codes back with `zbarimg`.
`admin/ProvisioningActivity`, not in this block's first text: from Android 12
provisioning needs the app's two answers. The setup page names the QR way.

**The stand.** No emulator image carries Google's wizard: the Play image of
Android 37 was installed to see, and boots to the launcher with no
`setupwizard` package. So `tools/emulator/stand.py` keeps its own AVD,
`shinkan-stand`, wiped for each run, and plays the wizard's two parts: it
reads the PNG `provision_qr` wrote and hands the payload on through
`PROVISION_MANAGED_DEVICE_FROM_TRUSTED_SOURCE`, and it sends
`PROVISION_FINALIZATION` at the end. All between is the system's own
`managedprovisioning`. It is never a real device.

**Proved on it, 2026-11-04.** From a wipe, the code read back, the system
fetched the APK, verified its checksum, installed it, asked the mode, made it
the device owner and asked compliance: the tunnel up, restrictions set, Chrome
and the launcher suspended, Shinkan's PIN page on top, on both runs. With the PIN set the device came back from a reboot held, on the home.
Control: a code with a wrong checksum ended at "Can't set up device" with
"Provided hash does not match file hash", nothing installed, no owner. The
debug APK, served over http; a release's `https` address and the release
build were not run.

**What the stand found.** The payload lacked `ALLOW_OFFLINE`: the update of the
provisioning role holder failed and the setup stopped at "Can't set up device".
Added. The earlier refusal, "even a bare component name", came from a test
that passed the component as a string where the system takes a
`ComponentName`, and says nothing of the platform.

**Not proved.** Google's part: the six taps, its camera reading the code, how it
types the payload, and the provisioning role holder of a device with Play
services, which takes the flow over where it is installed and up to date. The
code is read by `zbarimg`, not a camera. 33 codes of versions 1 to 38 read back
by it. These stay unrun; the owner's word of 2026-11-04 is that no real device
is reset for this.

### 10. Release 1.0 [§11]

**Builds.** The fdroiddata recipe in `docs/fdroid/`, screenshots in
`fastlane/`, the changelog `fastlane/.../changelogs/<versionCode>.txt`,
the release build checked on the emulator by eye (R8 on; the receiver,
the aliases and the strings survive), the permission check, the tag.

**Done when.** `aapt2 dump permissions` on the release APK shows the seven
and nothing else; the release build on a clean emulator provisions, holds,
filters and plays; the tag is pushed by the owner or on the owner's word
(the owner, 2026-11-02: "pushed on my word counts").

**As released, 2026-11-02.** `v1.0` (versionCode 2) was tagged on
4eebb7e on the owner's word. The release check then went further on the
emulator booted on the host's GPU (`-gpu host`; the software GPU it chose
for itself draws no Chromium content and its decoder fails): the release
build, signed with the local debug key for the emulator alone, on a wiped
device, provisioned with the release receiver, the PIN set through the
console (`ctap`) applying the hold and cutting adb. It found two faults
that would reach phones: the browser door with no start page was entirely
white (a WebView that has loaded nothing draws no frame), and the player
stayed at 0:00 when the decoder failed mid-stream (Media3's fallback covers
a decoder that fails to start, not one that fails while decoding). Both
fixed in `v1.0.1` (versionCode 3): a blank page of the door's own, and a
second preparation with the software decoders. The fixed release, held,
showed the address bar, searched DuckDuckGo (safe search strict) and drew
its page; searched "cats" in the player and played a video, its frames
moving between two screenshots. `aapt2 dump permissions`: the seven and
androidx's own. The recipe in `docs/fdroid/` builds 1.0.1. Submitted to F-Droid on
2026-11-02: https://gitlab.com/fdroid/fdroiddata/-/merge_requests/55458
("New app: Shinkan", branch `io.github.iverlein.shinkan` of the fork
`iwaren/fdroiddata`); the fork's own pipeline cannot run (GitLab's user
verification), so the MR asks maintainers to trigger CI. **Closed by the
maintainer the same day** (linsui, 12:21 UTC): the app does not meet
F-Droid's policy of being maintained for more than three months. The
recipe stays; a fresh MR is opened once the repository is three months
old (not before February 2027), with the version then current.

### 11a–11d. The tunnel [§5.2, §5.4, §5.5]

**11a** routes all IPv4 through the VPN and relays TCP in user space
(a `protect`ed socket per connection, a small select loop; study
RethinkDNS's Go relay for the shape, write it in Kotlin). **11b** relays
UDP the same way and drops UDP 443 to blocked hosts so QUIC falls back to
TLS. **11c** reads the SNI of a TLS ClientHello (pure parser in `core/`,
tested on captured hellos) and refuses blocked names; refuses connections
to resolver addresses on port 53 and 853 other than the filter's own;
ships the known DoH hosts in the built-in list. **11d** passes the
player's TCP by uid (`getConnectionOwnerUid(IPPROTO_TCP, …)`).

**Done when.** Each: the checks of SPEC §10 for the filter, plus a speed
check (a 50 MB download through the relay within twice the direct time on
the emulator).

**11a as built.** `core/.../net/Tcp`: `Tcp4` and `TcpFlow`, the connection as a
state machine that returns what to do (`TcpTest`, 24 cases, among them a
300 KB transfer with one segment in twenty lost and sequence numbers across
the wrap). `filter/Relay`: one thread, a selector, what `TcpFlow` says done
to sockets. Written from the protocol, with no study of RethinkDNS's relay.

Checked on the emulator, 2026-11-04, under lockdown, from the shell's uid
(which got `EACCES` before) to a server on the host's LAN address (Shinkan's
uid does not reach 10.0.2.2): 50 MB of random data in 2.34 s against 2.62 s
direct, its SHA-256 equal, `tun0` up by 54.8 MB; eight such at once in 27.5 s,
all eight equal; a closed port read as `Connection refused`. Chrome on the open form drew a Wikipedia article
over TLS, 1.7 MB through `tun0`. On the closed form the parent's site and an ad
name were refused, `www.wikipedia.org` resolved, and the player played at
1080p from outside the tunnel. toybox `nc` to example.org printed nothing, the
same on a clean device with no relay.

Uploads first ran ten times slower than direct: 30 MB in 10.8 to 15.7 s
against 1.5 s, the device's `RetransSegs` up by 1232. Counting in `TcpFlow`
showed 376 segments held back and 824 gaps: a full socket was answered by
dropping a segment, and all in flight behind it then came as gaps. The window
told to the device now follows the room left (`TcpFlow.segment`'s `free`),
with an update once the socket drains (`drained`). 30 MB then took 1.45 s with
no retransmit and its SHA-256 equal, twice; eight downloads at once 16.8 s
against 27.5 s, all equal; an upload with a download beside it both equal;
one download 2.64 s; hellos and Chrome as before.

**11b as built.** `core/`: `SeenHosts` (the A records of an answer, read past
CNAMEs and compression) and `dropsDatagram`. `Relay` holds the datagrams'
sockets beside the connections. Checked on the emulator, 2026-11-04: echoes
through a server on the host's LAN address came back; a query sent straight
to 8.8.8.8:53 got the filter's NXDOMAIN (`85 83`) for a blocked name and an
answer (`81 80`) for another. With www.wikipedia.org looked up and then
blocked by the share page, UDP to its address on 443 was dropped and named in
the beta's log, on 3478 not; to www.mozilla.org and to an address never
looked up, on 443, not. Not checked: this block's speed, for want of a UDP
file transfer, and a browser really speaking QUIC through the relay.

**11c as built.** `core/`: `ClientHello` (a name, nothing, or more needed),
`KnownResolvers`, `Blocklist.refusesPort`, `Tcp4.reset`. `Relay` holds a 443
connection's first bytes. `ClientHelloTest` runs on two hellos captured from
OpenSSL, cut at every length and corrupted at random. Checked on the emulator,
2026-11-04, sending hellos of 1531 bytes, so two segments, to 1.1.1.1:443 from
the shell: www.mozilla.org got a TLS answer; www.example.net (a parent's site)
and dns.google (built in) got none and were named in the beta's log, nothing
reaching the far side; a hello cut in two with a second's pause went the same
way both for a blocked and an allowed name; plain text on 443 got its HTTP
answer. TCP to 1.1.1.1:853 and 8.8.8.8:53 read as refused at once: the first
try hung, the reset not acknowledging the SYN, which the kernel ignores, and
the fix serves 11a's refusals too. Chrome on the open form drew Wikipedia with
every 443 connection held and read, 11.5 MB through `tun0`, and said
`DNS_PROBE_FINISHED_NXDOMAIN` for a parent's site. The release passes R8 with
the seven permissions and androidx's own.

**11d** has nothing to build as things stand: Shinkan is outside its tunnel
(§5.5), so the player's TCP never reaches the relay, and it played under the
full route (11a). It comes back only if that changes.

### 12. IPv6 in the tunnel [§5.2]

**Builds.** `Udp6`, the IPv6 route and the relay for both families.

**As built.** Not a `Udp6`: `IpPacket` reads and writes both families under
`TcpSegment` and `UdpDatagram`, as `Tcp4` and `Udp4` are now named. `::/0`
beside `0.0.0.0/0`, the address `fd11:1::1`; `SeenHosts` learns AAAA too; the
relay's keys hold the whole address.

Checked on the emulator, 2026-11-04, against a server on the host's `::1`
through the emulator's `fec0::2`, with Wi-Fi off: Shinkan's uid does not reach
that gateway over Wi-Fi, as with 10.0.2.2. 50 MB byte for byte in 0.7 s, in
twenty runs in a row and in four right after Wi-Fi went off; a reader stalled
3 s, which closes the window to nothing, three times over IPv6 and twice over
IPv4; `echo6:ping` over UDP; Wi-Fi coming on in the middle of a transfer. With
no IPv6 upstream on Wi-Fi, 2606:4700:4700::1111 read as refused in 21 ms, a
dual-stack name answered in 0.6 s and Chrome drew a page. IPv4: 50 MB in 2.4 s,
equal.

**One result not explained.** The first IPv6 transfer through the relay, 8 s
after Wi-Fi went off, gave a wrong SHA-256; `tun0` took the full 54.8 MB. In
that run the bytes were not counted, so truncation and corruption cannot be
told apart. It did not come again in some forty transfers, the same conditions
repeated, so its cause is not known. Should it be seen again, count the bytes
and keep the file.

### 13. A plan of spans, with budgets inside them [§4.2, §4.4, §4.7, §8.1, §8.2]

**Builds.** The owner, 2026-11-04: a span and a budget standing side by side
is not the final design; each span of a day carries its own budget settings,
"from 6 to 9 YouTube is unlimited, from 10 to 19 it is 60 minutes followed by
30 of cooldown".

**As built.** `Stage.Span` holds `budgets`, and a span line takes them after
its doors: `10:00-19:00 browser player 60 rest 30`, `browser,player 45` for
shared minutes. `PlanState.uses` keeps each budget's seconds and rest by index,
written `b1=3600,2026-11-02T12:00`. A rest closes its own doors alone, fills
its budget when it ends, and the span's end clears all of it.
`Policy.budgets` is how each stands, and the home, the rest page and the door
read that alone. The editor adds budgets under a span.

The owner again the same day: the budget standing as a stage goes, and a budget
used up with no rest greys the app's button with a comment. `Stage` is gone:
`Plan(days, spans)`, and `resolve` finds the span by the clock, so `PlanState`
is the day, the span and the uses. `PolicyStore.policy` parses with no
fallback, so a stored line with no hours is turned into a span as it is read
(SPEC §4.4), never looser than 1.0; a state stored by 1.0 keeps its day and
span and loses its count and its rest, once. `BudgetNow.depleted` greys a door
with *Budget used up* and when it opens; on the open device
`Policy.depletedAt` suspends every app but the homes, and
`setShortSupportMessage` carries the words to the system's dialog.

**Checked** on `shinkan-test`, 2026-11-04. `browser player 1 rest 1`: one
minute of the player brought the rest, the home greyed YouTube with the ensō
and left Browser open, and 60 s later the door read *1 min left* again. Budgets
added in the editor, a door taken out of a span dropping its budget, *Apply
now* storing `00:10-15:30 browser 30 rest 30`. On the open device `device 1
rest 1`: lock task `LOCKED` on the rest page, `NONE` after it, the next round
counting. A policy in the form of 1.0, with a state of 1.0, read and opened in
the editor as a span, `09:00–00:00` with both budgets.

`device 1` with no rest, on the open device: Chrome, Maps and the camera
`suspended=true`, the launcher naming them *Disabled* and greying them, a tap
on Chrome bringing *Blocked by work policy* over *The time budget of this span
is used up.*, the phone and Settings left, lock task `NONE`, and at the span's
end, 16:19, every app resumed with no tap. On the closed device `browser player
1` greyed YouTube alone, *Budget used up*, *Opens Thu 12:10 AM*.

**The seam and the edit**, the owner, 2026-11-07: a span passing into the
next must be seamless for the child, and a change of a span on the parent door
must act on the app's state at once. Found on `shinkan-test` before the fix:
the seam itself broke nothing visible (a video played through, an apply took
some 50 ms), but up to 15 s of the old span's use went into the new span's
budget, and the next span started whole, a rest cut; and every applied plan
edit wiped the plan state, so 79 s used of a budget lowered to 1 minute gave
the child a fresh minute. Settled with the owner: use carries across a seam
between spans that meet, measured by the new span's budget, and an applied edit
carries the same way (SPEC §4.7, §8.2). `Policy.resolve` walks a stored state
through each seam (`carry`), `Policy.takeOver` carries it into an edited plan,
and `Policy.count` splits the seconds at the plan's edges; `PlanClock.flush`
counts from the state as stored.

Checked on `shinkan-test` the same day: 79 s used, the budget lowered from 30 to
1 and applied, the door read *Resting until 10:32* and the home *10 min of
rest*. On the closed device about 90 s of YouTube in `5 rest 5`, at the seam
into `1 rest 2`, the door gave way to the home with a rest to 10:29, two
minutes from the seam. On the open device a rest of `device 1 rest 3` begun
10:28:31 held its page across the 10:30 seam into `device 1 rest 5`, its end
moved to 10:33:31, lock task `LOCKED`.

### 14. The battery on the parent door [§8.2]

**Builds.** `core/Battery`: the system's level and scale as a percent, the
power (battery, charging, full) and *low* at 15 % and under with no power in.
`ui/BatteryLine`: a drawn cell filled to the level, a bolt while charging,
vermilion when low, under the hold's status; read from the sticky
`ACTION_BATTERY_CHANGED` and live while the door is open.

**Proved, 2026-11-07.** `BatteryTest`; on the emulator with `dumpsys battery`:
87 %, 12 % in vermilion, 40 % charging with the bolt, 9 % in Russian.

### 15. The hold taken on the device itself [§3.3, §8.3]

**Builds.** `core/adb/`: `Spake2` over `Ed25519` as BoringSSL does it (M and
N generated from their seeds, the password scalar raised to a multiple of
eight), `Pairing` (packets, HKDF, AES-128-GCM, peer info), `AdbKey` (adb's
key struct, a self-signed certificate), `AdbClient` (CNXN, STLS, `shell:`).
`admin/SelfHold`, `LoopbackPorts`, `PairingService`; `ui/SetupPage` with the
steps first.

**Proved, 2026-11-07, on `shinkan-test`.** `Spake2Test` (RFC 8032's public
key, BoringSSL's M and N, one key for one password), `PairingTest` (both
sides over pipes, right and wrong code, the key struct, the certificate, a
shell command through STLS). On the emulator, as a parent would: Wireless
debugging allowed on the network, *Show the notification* with the system's
prompt, the pairing dialog, the code typed into the notification's reply:
paired on the first try against the real adbd, `dpm` answered
`Success: Device owner set`, `dpm list-owners` read it, Wireless debugging
off, the key file gone, the notification said so; the PIN then applied the
hold as before. In Russian, a wrong code was told as one and nothing held,
and the next reply with the code still on screen took the hold.

**What the emulator found.** mDNS discovery gives an app targeting API 37
nothing without `ACCESS_LOCAL_NETWORK`; the loopback search replaced it.
Leaving Settings closes the pairing dialog, pulling the notifications down
does not. A broadcast receiver for the reply was killed by an ANR at ten
seconds while the search ran; the reply starts a foreground service.

**Changed the same day, at the owner's word that not every device has split
screen.** The notification is the way; the page's own code field shows only
while Shinkan shares the screen (`addOnMultiWindowModeChangedListener`). With
notifications refused, or switched off for the app or its pairing channel,
*Show the notification* says so and offers *Notification settings*. Proved
on `shinkan-test`: no field at full screen; two refusals, the system's prompt
gone on the third tap and the page's notice shown; notifications turned on
from its button, the notice gone on return and the notification posted;
split screen entered by Meta+Ctrl+Left beside the phone app showed the field,
and dragging the divider away took it off at once.

**Not proved.** A real device, and an OEM's Settings (Samsung's pairing
dialog, its own ports). A pairing typed into the page in split screen beside
Settings itself.

### 16. Games [§4.8, §4.4, §4.7, §8.1, §8.2, §9.4]

**Builds.** The owner, 2026-11-30: a third button, *Games*, with the games
behind it and more to be added later; a separate budget for games, which can
also be united with the other doors' ("45 minutes before the rest, of which 20
of games"), and separate budgets per game; the apps' requests to update
blocked; a game for a child with its ads blocked.

**As built.** `core`: `Door.GAMES`; `Policy.games` from `game` lines;
`Budget.games` by package; a door or a game in several budgets of a span, the
same seconds counted once by each (`InUse`, `Policy.count`), shut while any of
them is stopped; a budget `within` another fills with it (`refilled`, at a
rest's end and at *Open now*); `takeOver` measures a budget by the old budgets
inside it first; `gameOpenAt`, `gameUse`, `nextGameOpening`, and
`deviceRestingAt`, so that on the open device only a budget counting `device`
pins the rest page. `app`: `plan/GameSession` (resume, `setLockTaskPackages`
with the game, `startLockTask` on the open device, the launch intent in a task
of its own; `MainActivity.onResume` ends it); `PlanClock` counts the session;
`DeviceHold` suspends every game but the session's while the plan allows it,
and brings Shinkan back when it stops; `GamesPage`, the games by their own
icons behind the third door; the editor's *Games* section, every door offered
to every budget, the games offered when the span opens `games`.

The Games door first wore its games' launcher icons; at the owner's word the
same day it has a mark in the style of the globe and the screen: a gamepad
painted by Gemini from those two as references, keyed to a mask (machine rule 15:
no mark is drawn in code), the painting kept in `art/door_games.webp`.

**Found on the owner's tablet** (Galaxy Tab SM-X610, Android 16), the same
day, and fixed: a session applying the hold restarted the running filter with
`startForegroundService`, and `FilterService` called `startForeground` only for
a filter not yet up; the tablet raised *Shinkan beta isn't responding* after ten
seconds, where the emulator never did. It now calls it on every start. And a
reinstall there brought up an old Play Store task, unpinned, since that tablet
refuses to suspend Play and Settings: every application of the hold on the
closed device now brings the home to the front unless a game is played. Checked
on `shinkan-test`: a session with no ANR and the filter up; Settings opened
before the hold, then a reinstall, Shinkan in front and `LOCKED`; a door left
open through screen off and on.

**Also found on the tablet**, the same afternoon: Fish Pop, a Unity game, keeps
Back for itself, so a session could only end with the budget; the owner left it
by rebooting. On the closed device lock task now shows the Home button during a
session (`LOCK_TASK_FEATURE_HOME`), which leads to Shinkan, the home. Not on the
open device: there Home started a second Shinkan in a home task, which cannot end
the first one's pin (found on the emulator), so Back stays the only way out
(SPEC §9.4). And a switch to the open form after Shinkan's process had restarted
crashed it on every resume: `stopLockTask` from a new instance is refused with a
`SecurityException`; MainActivity now catches it. Checked on `shinkan-test`: Home
out of a session on the closed device, the game suspended, `LOCKED`; Home with no
session changes nothing; Back out of a session on the open device, `NONE`; the
switch after a restart with no crash.

**Play's review sheet**, the same afternoon on the tablet: LogicLike asked Play
for *rate this app*, which opened inside its pinned task. That tablet refuses to
suspend Play, and Play's network carries Fish Pop's licence check, so a game's
line may now hide packages for its sessions (`game com.logicappkids hide
com.android.vending`, `setApplicationHidden`). Checked on `shinkan-test` with
Chrome in Play's place (hidden for the session alone, LogicLike unaffected) and
on the tablet: Play hidden in LogicLike's session, the puzzle and Back with no
sheet, Play shown at the session's end, Fish Pop's licence check passing after
it, no crash.

**The lock screen over a game**, 2026-12-01, from the owner's tablet: Fish Pop
tapped on the closed device mostly opened on the device's lock screen, since the
home shows over the keyguard and the game does not; it did so whenever the screen
had been off long enough to lock. On a device with no PIN lock task now drops
`LOCK_TASK_FEATURE_KEYGUARD` for the session and has `LOCK_TASK_FEATURE_HOME`
alone. Dropped with a PIN too, the game opened but Home did nothing: the keyguard
turned off while secure makes Home ask it to verify the unlock, and it refuses;
so with a PIN the keyguard stays and the game opens on the PIN pad, as before
(SPEC §9.4). Checked on `shinkan-test` with the Clock as the game: with
`locksettings set-pin 1234` the lock screen over the game reproduced on main; with
the fix and a Swipe lock (`locksettings set-disabled false`) a sleep and wake left
the keyguard behind the home, the game opened over it with no lock screen
(`isKeyguardShowing=false`, lock task flags 4), stayed after a sleep and wake
inside it, and Home gave Shinkan, the game suspended, flags 32 and the keyguard
back behind the home; with the PIN the flags were 36 and the PIN pad came up as
before. The tablet turned out to have a device PIN (`CredentialType: PIN`), so the
fix could not act there: the owner set its screen lock to None the same day
(`CredentialType: NONE`, `locksettings get-disabled` true), which leaves no lock
screen for a game to open on, and the tablet went back to the closed form.

**A hide taken off during its session**, the same day: `applyHidden` walked only
the packages the policy hides, so a `hide` removed while its game's session ran
left the package hidden for good, nothing naming it any more (found with Play
hidden in LogicLike's session on the tablet). `PolicyStore.hidden` now keeps what
Shinkan hid; each application walks it beside the policy's packages, and release
shows both (SPEC §4.8, §9.2). Checked on `shinkan-test` with the Clock hiding
Chrome: the hide taken off during the session, the next application showed
Chrome and emptied the set; a plain session still hid Chrome and Back showed it.

**LogicLike's personal plan**, the same day, from the tablet: its games opened and
closed again within a second or two, while its other games played. The tablet's
log ruled Shinkan out step by step. With Play hidden in the session (`game
com.logicappkids hide com.android.vending`) LogicLike's billing check failed
(`RNIapModule: responseCode: 3`, billing unavailable); with the hide taken off it
answered (`responseCode: 0`, no purchases) and the games still closed; with
LogicLike taken off the games and opened from Samsung's launcher, no lock task,
they closed the same way. The filter refused none of its names (no NXDOMAIN) and
lock task refused no activity. It is LogicLike's own: a section that wants a
subscription the account does not have, or the repacked build. Nothing changed in
Shinkan; the hide went back on LogicLike's line.

**The games' own volume ceiling**, the same day, at the owner's word ("like
YouTube and the browser, set to 50 %"): `volume games` parsed already, since
`Door.GAMES` is a door, but held nowhere. `Policy.gameCeiling` reads it on both
forms; `GameSession` registers the clamp of the doors, now
`DeviceVolume.watch`, as a session starts and drops it as it ends; the parent's
*Volume* page offers *Games* once the policy names a game. A game's keys are its
own, so this is the clamp, not the doors' key handling (SPEC §4.6, §9.4).
Checked on `shinkan-test` with the Clock as the game and `volume games 50`
(speaker maximum 15, ceiling 7): the stream at 15 on the home came down to 7 as
the game opened, ten presses up inside it left 7, three down gave 4; Back into
Shinkan ended the session, the game suspended, and the keys on the home took the
stream to 15 again; the *Volume* page showed *Games, Ceiling: 50 %*.
On the owner's tablet the same day with Fish Pop (Unity): 15 on the home came down
to 7 as it opened, ten presses up left 7, three down gave 4, Home gave Shinkan and
the keys reached 15 again. The owner then found Samsung's panel slider in the game
could be dragged to the top before the clamp pulled it back, and asked for a bar of
the game's own, as the doors have. Tried on `shinkan-test`: a `MediaSession` of
remote playback (`setPlaybackToRemote` with a `VolumeProvider` whose maximum is the
ceiling's index, `STATE_PLAYING`) held for the session does take the keys
(`MediaSessionService: Adjusting …shinkan-game-volume… preferSuggestedStream=false`),
and the panel's first slider became the session's, full at the ceiling; but the
panel still drew the media stream's slider beside it, as draggable as before. Not
merged. A game's keys go to the game and then to the system, so short of an
accessibility service (SPEC §2.2) the clamp is what holds there.

**The games' volume keys**, the same day: the owner, asked, had nothing against
an accessibility service. `plan/GameKeys` filters key events alone (no event
types, no window content, `canRetrieveWindowContent` false): while
`GameSession.game` is set and `volume games` is in the policy, it takes
`KEYCODE_VOLUME_UP` and `_DOWN`, steps the stream with `Volume.step`, and shows
the doors' `VolumeBar` in a `TYPE_ACCESSIBILITY_OVERLAY` window (a `ComposeView`
with a lifecycle of its own), removed as the session ends; every other key, and
every key outside a session, passes. The clamp stays for the service off and for
a headset. SPEC §2.2 now allows this one service; the hold still uses none. No
permission is added (`BIND_ACCESSIBILITY_SERVICE` guards the service, the app
asks for nothing). The parent's *Volume* page says under *Games* whether the
keys are Shinkan's, and on the open device opens the accessibility settings.
Checked on `shinkan-test` with the Clock as the game and `volume games 50`: the
service turned on by `settings put secure enabled_accessibility_services`,
bound with `capabilities=8` and no event types, and the input filter's
`KeyboardInterceptor` on. Keys injected by `adb shell input keyevent` skip the
filter and the console's `event send` reached nothing, so real presses were
written to `/dev/input/event1` with `sendevent` under `adb root`: inside the
game five presses up took 4 to 7 and stopped, two down gave 5, each showing
Shinkan's bar full at the ceiling over the Clock and no system panel; after Back
the service passed the keys (`game null`) and the system's panel took the stream
to 10.

**Leaving a game that keeps Back**, the same day: on the owner's open-form tablet
Fish Pop (Unity) ignores Back, the open device's only way out, so a session held
until its budget ended. The owner asked for Shinkan to take Back in a game. Probed
on `shinkan-test` with `onKeyEvent` logging every key: a hardware Back written to
`/dev/input/event1` with `sendevent` reached the service (key 4), the 3-button
navigation bar's Back and `input keyevent BACK` did not; System UI injects its
Back, and injected keys skip the input filter. A tablet has no hardware Back, so
Back cannot be taken. The owner chose volume down held instead: `GameKeys` times
`KEYCODE_VOLUME_DOWN` in a session (`LEAVE_HOLD_MS` 2000, a `Handler` set on the
first down and cut on up; the input filter sees no repeats of a key it consumed),
with or without a games ceiling, and then starts `MainActivity`
(`FLAG_ACTIVITY_NEW_TASK`, `singleTask`, so Shinkan's own pinned task comes
forward) whose `onResume` ends the session. A short press stays a volume step.
Checked on `shinkan-test` with the patched Fish Pop as the game, `mode open`,
`volume games 50`: Back left the game in front; a 0.3 s press kept it; a 2.5 s
hold brought `MainActivity` to the top, lock task `NONE`, Fish Pop suspended.
The same with `volume games` taken out of the policy, where the keys pass to the
system: the short press stayed in the game, the hold left it.

**Checked** on `shinkan-test`, 2026-11-30, with a repacked LogicLike
(`com.logicappkids` 2.104.0, React Native) as the game. Closed device,
`browser,player,games 5 rest 2 games 2`: the home showed the third door with
LogicLike's icon and *2 min left*, the game `suspended=true` until tapped on the
Games page, then `suspended=false`, lock task `LOCKED`, no status or navigation
bar; the app's *Install updates* (`market://`, then `https://play.google.com`)
and the repacker's *Join now* (`https://telegram.me/…`) were both refused,
*Attempted Lock Task Mode violation*, result 101. At two minutes the game's task
ended, Shinkan took the screen, the game was suspended again, Games greyed
*Budget used up* and the browser and the player read *3 min left* (`b0=120
b1=120`, the same seconds counted once by each). Three minutes of YouTube spent
the 5: all three doors rested with the ensō, and at the rest's end the 5 and
the games' 2 were whole again. Open device, `device 10 rest 2 games 2
com.logicappkids 1`: the launcher's LogicLike gave the system's *disabled by
admin* dialog; a session from the Games door was `LOCKED`; at the game's own
minute it ended, lock task `NONE`, LogicLike greyed on the Games page while the
door stayed open. Back from the game's root screen ended a session (`NONE`,
suspended); its update screen and the repacker's banner keep Back for
themselves until closed by their ✕. The editor: the *Games* section with the
apps' own icons; a budget of LogicLike alone, 10 minutes, added in the dialog
and applied, stored as `00:00-23:59 device 30 games 20 com.logicappkids 10`.
The Games page in Russian at phone width.

### 17. Time given now [§4.9, §8.1, §8.2]

**Builds.** The owner, 2026-12-08: the parent adds a one-time budget that starts
at once and lasts a set time, for any combination of doors, each separately. The
same day the owner settled the two open points: the time is the wall clock's,
not minutes of use, and it is on top of the plan, which neither counts it nor
stops its own rests.

**As built.** `core`: `PlanState.grants`, a door and the end of its time, kept by
`resolve` while it runs and by `takeOver` across an edit; `Policy.grant`,
`endGrant`, `grantedUntil`, `grantable`; `openAt`, `doorsAt`, `gameOpenAt`,
`deviceRestingAt` and `depletedAt` read the grants; `countIn` drops the doors
granted from the use, the seconds that end at a grant's end still inside it; a
grant's end is in `nextChange`, so `count` splits use there. Stored as
`g-player=2026-12-08T19:55:45` in the state line. `app`: on the parent door the
grants under the budgets with *End*, *Give time now* in the row of *Open now* and
*Reset the counters*, a dialog of the `grantable` doors, each a check and its
minutes (1 to 1440); *Open until* on a door of the home and on a game.

**Proved.** `GrantTest`: a door opened outside every span and shut at its end;
each door its own minutes; a rest running on under a grant; granted time not
counted, and counted again from its end, a report across the end split there; one
door's grant leaving the others counted; *End*; a grant replaced; one across
midnight; the Games door's grant past a game's own budget, counting nothing; on
the open device the screen's grant unpinning its rest and lifting a budget used
up, a door's grant not; the state's text and an edit carrying the grants. On
`shinkan-test`, closed device with a plan outside the hour: the browser 1 minute
and YouTube 3 given in one dialog, both doors *Open until*, the browser shut on
time and its grant gone from the state while YouTube stayed open, the YouTube page
giving way to the home at its end (the edge at 19:55:46, the state clean). A
rest of `player 1 rest 30` with YouTube given 15 minutes: the door *Open until
8:21 PM*, the rest *until 8:35 PM* beside it on the parent door. Open device,
`device 1 rest 30`: the rest page pinned (`LOCKED`); *This device* given 2
minutes from the rest page's *Parent*, lock task `NONE` and the launcher in front;
at the grant's end the rest page in front and `LOCKED` again, the rest's end
unchanged. The parent door and the dialog in Russian at phone width.

### 18. The parent door in tabs, changes applied at once [§8.2]

**Builds.** The owner, 2026-12-08: the door's first part bloated, the order of
its sections random, tabs to sort it; the separate *Apply* makes no sense, since
a setting not to be changed is simply not touched.

**As built.** `ParentPage`: the title with *Close*, then *Now*, *Rules* and
*Device* (`PrimaryTabRow`, *Now* on each opening). *Now* holds the battery and
the plan now with its buttons, no longer the held line or the form's sentence;
*Rules* the day plans, games, closed apps (open device only), block list,
segments, start page and volume; *Device* the form, restrictions, theme, text,
icon and *Release*. The draft, *Apply now*, *Discard* and the dialog on leaving
are gone: one `commit` checks a change by its text, stores it, carries the plan
state across a plan change (`takeOver`) and applies the hold; a refusal is shown
at the section's top. The volume slider applies when let go; *Add a plan* opens
its first span's dialog; a plan's only span has no ✕. Twelve strings of the
draft gone, the three tabs' names added in both languages.

**Proved.** On `shinkan-test`, closed device: the three tabs; the browser's
ceiling switched on stored `volume browser 50` at the tap, the slider dragged
stored `volume browser 80` once, at its release; Saturday taken off the plan
and a new plan added through its span dialog stored `plan sat` with `08:00-12:00
browser player` at once; the form set to open made the launcher the home with
lock task `NONE`, set back to closed made Shinkan the home, `LOCKED`, the parent
left on the Form page both times. `store` then the screen off and on applied the
new policy (`next change at 22:00`). The tabs in Russian at phone width.

### 19. The form as a wide switch at the top of the parent door [§8.2, §4.1]

**Builds.** The owner, 2026-12-10: the form is the device's biggest choice and
sat on a page of its own at the end of the *Device* tab; it is wanted as one big
switch at the very start of the door.

**As built.** `FormSwitch` in `parent/Pages.kt` replaces `FormPage`: a pill the
door's width, 72 dp high, on `surfaceVariant`, its two halves *The closed
device* and *The open device* (each a `selectable` radio button, so `tap` finds
them by text), a vermilion thumb under the form in force that slides there on a
spring, its label in `onPrimary` and semi-bold, and the form's sentence under
the pill, crossfading with it. `ParentPage` draws it between the title and the
tabs, so it stands on every tab, and applies a tap through the door's one
`commit`. The *Form* section is gone from *Device*, with its strings
`section_form` and `summary_form_*` in both languages.

**Proved.** On `shinkan-test`, provisioned with a PIN: the switch on the *Now*
tab with the closed device in vermilion; *The open device* tapped made the
launcher the home with lock task `NONE`, the thumb and the sentence moved;
*The closed device* tapped made Shinkan the home, `LOCKED`. The *Device* tab
holds restrictions, theme, text, icon and *Release*. In Russian at phone width
each half wraps to two lines inside the pill.

## Open

Nothing waits for the owner.

## Decided

- 2026-12-10: the form as one wide switch at the top of the parent door, above
  the tabs, at the owner's word; the *Form* page on *Device* gone (SPEC §8.2,
  block 19).

- 2026-12-08: the parent door in three tabs, *Now*, *Rules* and *Device*, and
  no *Apply now*: every change holds as it is made, at the owner's word (SPEC
  §8.2, block 18).

- 2026-12-08: *Give time now* on the parent door, at the owner's word: any doors
  opened at once, each for its own minutes on the wall clock, on top of the plan,
  which does not count that time and keeps its rests running (SPEC §4.9, block 17).

- 2026-11-19: *All restrictions* on the restrictions page, at the owner's word:
  one switch over the list, on while any restriction is in force, with the count;
  off lifts every one (`restrict none`), on sets all thirteen of SPEC §4.3. The
  switch each and *Back to the default set* stay (SPEC §8.2). Checked on
  `shinkan-test`: from the default set (10 in the device policy, the debug build
  keeping adb) the switch off and *Apply now* left none in `dumpsys user`, on
  again and applied gave 12, `no_usb_file_transfer` and `no_config_credentials`
  among them; both warnings shown while off.

- 2026-11-14: *Reset the counters* on the parent door, at the owner's word:
  the count of the span under way cleared, every budget whole, a rest ended, a
  budget used up open again; the plan untouched (SPEC §8.2, `Policy.resetUse`).
  Shown once anything of the span is counted, beside *Open now* during a rest.
  Proved by `PlanTest` and on `shinkan-test`: on the closed device a rest to
  10:40 and 110 of 120 minutes became 60 and 120 minutes left, both doors open
  on the home; on the open device `device 60` used up, 18 packages suspended,
  none after the tap; a rest of `device 60 rest 30` pinned (`LOCKED`) gave lock
  task `NONE`, in Russian, the two buttons in one row at phone width. The
  stored state read `span=0` with no budget after each.

- 2026-11-07: spans that meet carry their use across the seam, measured by the
  next span's budgets; a gap or a new plan day starts whole. A plan edit
  applied on the door carries the state the same way instead of starting the
  day afresh; the draft and *Apply now* stay (SPEC §4.7, §8.2).

- 2026-11-04: on the open device the hours no span opens stay free: after a
  plan's last span and on a day with no plan the apps are usable and nothing is
  pinned, since a page pinned all day would also shut out the phone app. On the
  closed device those hours grey the doors (SPEC §4.7).
- 2026-11-04: a plan is spans, each with its own budgets; a rest fills its
  budget again until the span ends; no budget stands as a stage, what 1.0 wrote
  turned into a span as it is read; a budget used up with no rest greys the
  door with a comment, on the open device every app (SPEC §4.4, §4.7, block 13).
- 2026-11-04: the lockdown question of 2026-11-01 (the DNS-only tunnel left
  every other app no network) is gone with 11a: lockdown stayed on, and the
  open device's apps reach the network through the relay.
- 2026-11-01: device owner, not accessibility or overlays (SPEC §2.2).
- 2026-12-01: one accessibility service after all, for a game's volume keys and
  their bar alone, at the owner's word; never for the hold (SPEC §2.2, §4.6).
  The same day, at the owner's word, volume down held two seconds in it leaves
  a game that keeps Back (SPEC §4.8); Back itself never reaches the service.
- 2026-11-01: the app filters all the device's traffic itself, as the
  always-on lockdown VPN; `INTERNET` for the tunnel and nothing else
  (SPEC §2.1, §5).
- 2026-11-01: creators are blocked by a built-in player on NewPipe
  Extractor, not by reading screens or inspecting TLS (SPEC §7). Grayjay
  set aside: Source First is not free software.
- 2026-11-01: GPL-3.0-or-later.
- 2026-11-01: four icons from the name 真関, the crest by default, the
  choice on the parent door; the other four variants shown that day dropped
  (SPEC §8.5).
- 2026-11-01: two forms of the hold, the closed device first (Shinkan the
  whole home, two doors: browser and player), the open device second (the
  launcher kept, the named apps closed) (SPEC §4.1).
- 2026-11-01: ads and trackers blocked from a bundled list (Hagezi,
  StevenBlack) with the parent's categories; oisd set aside for want of a
  licence (SPEC §6.5). Sponsor segments skipped with SponsorBlock, the
  code from Tubular, the lookup by hash prefix as the second named request
  (SPEC §7.5). The browser is Shinkan's own WebView page with EasyList and
  EasyPrivacy: no F-Droid browser can be configured by the device owner, so
  the earlier managed-configuration block is dropped (SPEC §7.6).
- 2026-11-01: landscape on every page from the first real UI; two themes,
  rice paper (light) and sumi (dark) (SPEC §8.6). A parent-set volume
  ceiling, per door on the closed device, one for the open device (SPEC
  §4.6). A day plan of stages: clock spans with the doors open in them,
  budgets of minutes per door, rests in minutes or until a parent opens,
  shown as a closing ring (SPEC §4.7, §8.7).
- 2026-11-01: the roadmap sliced into blocks a session can build and
  verify alone; the debug build keeps adb so the emulator can be driven
  after the hold (SPEC §10); the filter tells Shinkan's own queries by uid
  from block 6a, so the player works before the full tunnel (SPEC §5.5).
