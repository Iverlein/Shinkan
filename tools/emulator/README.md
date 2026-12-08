# The emulator tool

`emulator.py` creates, boots, snapshots, provisions, drives and restores
`shinkan-test`, the one emulator this project is tested on (SPEC §10).
Python 3, standard library only; `adb` on `PATH`, `avdmanager` and
`emulator` from the SDK (`ANDROID_HOME`, else `sdk.dir` in
`local.properties`, else `~/Android/Sdk`). Run it from the repository root:

```bash
python3 tools/emulator/emulator.py create        # the AVD shinkan-test; nothing when it exists
python3 tools/emulator/emulator.py start         # boot with the window, from the snapshot clean (--cold: a full boot)
python3 tools/emulator/emulator.py snapshot      # save clean; refused unless nothing is installed on top of the image
python3 tools/emulator/emulator.py restore       # load clean through the console; works when adb is cut
python3 tools/emulator/emulator.py install       # the debug APK; refused when Shinkan beta is there
python3 tools/emulator/emulator.py provision     # dpm set-device-owner of the beta's receiver, then open it
python3 tools/emulator/emulator.py shot out.png  # a PNG: by adb when up, else by the console
python3 tools/emulator/emulator.py tap Parent    # tap the centre of the node whose text is "Parent" (--desc: or its description)
python3 tools/emulator/emulator.py type --field 1 --clear - < policy.txt   # type lines into the first text field, emptied first
python3 tools/emulator/emulator.py store policy plan.txt   # write the beta's policy (or blocklist, or plan state; - for stdin), then restart it
python3 tools/emulator/emulator.py stop          # quit; nothing is saved
```

`--serial` (before the subcommand) defaults to `emulator-5554`; the console
port is the serial's number. A serial that is not `emulator-PORT` is refused:
the tool never drives a real device.

A session's cycle: `start` (or `restore` when it runs), `install`,
`provision`, then `tap` and `shot` as the block needs, and `restore` at the
end. Build the APK first: `./gradlew :app:assembleDebug`.

## Traps

- **Never `install -r` over the provisioned app.** It fires
  `MY_PACKAGE_REPLACED`, `ReapplyReceiver` applies the hold, and the hold's
  `no_debugging_features` cuts adb. `install` refuses when the package is
  there; `restore` first.
- **`dpm set-device-owner` alone applies no policy**: the hold is applied
  when the PIN is set at the first opening, by QR provisioning and by
  `ReapplyReceiver`. After `provision` the app asks for the PIN to be set
  (`isDeviceOwnerApp` is true) and adb still works.
- **`-snapshot clean` alone saves the state back into `clean` on exit.**
  `start` always adds `-no-snapshot-save`; never boot the AVD by hand without
  it.
- **Never `adb reconnect offline` while the emulator boots**: it drops an
  emulator that is still offline from the adb server for good, and only a new
  server finds it (`adb kill-server`, then the command again).
- **adb cut, console up.** `adb shell settings put global adb_enabled 0`
  takes the device offline within a second; `restore` and `shot` go through
  the console (port 5554, `auth` with `~/.emulator_console_auth_token`). The
  console's screenshot shows the display cutout and the round corners, which
  `screencap` leaves out.
- **`pm enable` / `pm disable`** of a third-party component need `adb root`.
- **The window is placed by sway**, not by the tool (machine rule 9, the
  emulator at the left of workspace 11); never move or resize it. On a
  snapshot boot the emulator re-fits its window once the snapshot has loaded,
  some 12 s after it maps; the machine's placer re-applies the geometry for
  that.
- **`dpm` refuses a device with accounts**, which is why the image has no
  Play. Right after a snapshot load it may refuse a device with none
  ("already some accounts"): `provision` retries for a minute.
- **The host from the beta.** Shinkan's own uid does not reach the
  emulator's host alias 10.0.2.2 (its SYN goes out on Wi-Fi and is never
  answered, while root's is), though it reaches the internet. Serve a test
  page through `adb reverse tcp:8000 tcp:8000` and open
  `http://127.0.0.1:8000/` (the beta allows cleartext there).
- **`am force-stop` does not reach a device owner**, and on the closed
  device the home comes back the moment its process ends. To make the app
  read a store written behind its back, `store` writes the file first and
  then kills the process from its own uid (`run-as … kill`).
- **`store` does not apply the hold.** It restarts the app, which reads the
  new policy, but the suspensions and the home stay as they were until the
  hold is applied again: the screen coming on does it, `adb shell input
  keyevent SLEEP`, then `WAKEUP`. The parent door has no *Apply now*; a change
  there applies as it is made. `ReapplyReceiver` is not exported, so `am
  broadcast` to it reaches nothing and still says `result=0`.
- **Setting the PIN applies the hold**: lock task, the restrictions, the
  suspensions and the filter with lockdown. The beta skips
  `no_debugging_features`, so adb stays; the shell's traffic then goes
  through the relay, TCP alone (SPEC §9.4).
- **The parent door closes after two minutes without a touch.** For the
  check of it, the beta reads a shorter idle time from a system property:
  `adb shell setprop debug.shinkan.door_idle 15` (seconds; `0` or unset is
  the two minutes). The PIN page's keypad is driven by `tap 4`, `tap OK`.

- **Typing into a field.** `adb shell input text` types no newline and a
  Compose field takes no Ctrl+A from `input keycombination`; `type --field
  N --clear` empties the field by its length (Del and Forward-Del) and
  joins lines with Enter. A Back meant to hide the keyboard when none is up
  goes to the page: on the parent door it leaves the section.
- **`tap` takes the first node with the text**: the same button on two
  cards (*Add a span* on each plan) needs `adb shell input tap X Y`, read
  off a `shot`.

- **Chromium and this host's emulator.** The emulator renders in software
  (it judges the host's GPU drivers buggy) and serves guest Vulkan from
  lavapipe: Chromium (the browser door's WebView, Chrome) then draws no
  page content, and Chrome's Vulkan device crashed the emulator on
  2026-11-02, after which every boot died with `kvm_user_backed_ram_map:
  error registering slot: File exists`, through a KVM module reload and a
  recreated AVD, until emulator 37.2.13. `start` passes `-feature -Vulkan`
  and restores `clean` reliably. On the host's GPU (`-gpu host`) WebView
  and video work, but a snapshot loaded under it crashes the renderer
  (`glTexParameteri … null ctx`): check the browser and the release on a
  wiped cold boot, `emulator -avd shinkan-test -port 5554 -no-boot-anim
  -no-snapshot-save -no-snapshot-load -wipe-data -gpu host`, which deletes
  `clean`; take it again afterwards (a wiped boot with the default flags,
  then `snapshot`). On the software GPU the beta draws its WebView with
  `adb shell setprop debug.shinkan.webview_software 1`.
- **Video on the emulator.** Its H.264 decoder (`c2.goldfish.h264.decoder`)
  fails mid-stream; the player then prepares again with Android's software
  decoders by itself (since 1.0.1).
- **A slow or broken line for the player.** The console's `network speed`
  is accepted and shown by `network status` but slows nothing: the player
  still buffers at the host's speed. To take the line away, `adb shell svc
  wifi disable` and `svc data disable` (adb stays, it does not go over the
  guest's network); `enable` brings it back. Media3's
  `androidx.media3.exoplayer.util.EventLogger`, added to the player in a
  debug build for the session, logs every state and error under
  `EventLogger`.
- **The release check** (`ROADMAP` 10): on a wiped device, `adb shell
  settings put secure stylus_handwriting_enabled 0` before the hold, or
  the keyboard takes the console's taps for a stylus; then the PIN, the
  doors and the soft keyboard's keys by `ctap`.
- **The release build cuts adb** once its PIN is set. Drive it through the
  console: `ctap X Y` (the console's `event mouse`; raw multitouch events
  through `event send` arrive without their positions) and the soft
  keyboard's keys by `ctap`, since `event text` and console key events
  reach no field; `shot` and `restore` go through the console by
  themselves.
- **A crashed emulator lingers** at its crash dialog and holds the AVD's
  lock (`Running multiple emulators with the same AVD`). Stop that one
  process by its `-avd shinkan-test` command line, never every qemu: another
  project's emulator may be running.
- **`-wipe-data` deletes the snapshots** with the data.

## The stand of the QR flow

`stand.py` runs SPEC §3.2 on the AVD `shinkan-stand`, `emulator-5560`, separate
from `shinkan-test` and wiped by every `reset`. Run them one at a time: the
window layout has one place for an emulator.

```bash
python3 tools/emulator/stand.py create
python3 tools/emulator/stand.py reset    # about a minute
python3 tools/emulator/stand.py flow     # the debug APK; --apk and --package for another
python3 tools/emulator/stand.py stop
```

`flow` serves the APK from the host, writes the code, reads it back with
`zbarimg`, starts the system's provisioning, taps its three pages, finalizes and
prints ten checks; it fails when one does. What it took to get there:

- **No image has a wizard**, Play or not. The stand plays its two parts: the
  hand-off and `PROVISION_FINALIZATION`. Without the second, provisioning stops
  on the launcher with the owner set and the hold not applied.
- **A finished setup is recorded twice.** `device_provisioned` and
  `user_setup_complete` are settings; `setup-complete` in
  `/data/system/device_policies.xml` (binary: `abx2xml`, `xml2abx`) is the
  system's own and is never cleared, so the settings alone give "device is
  already set up". Hence root, so the image is `google_apis`: the Play images
  are user builds.
- **Settings reach the disk late.** Stopping the framework right after
  `settings put` brings the old values back, which writes the record again.
  `reset` waits five seconds, and it waits for the first-boot setup to end
  before clearing anything: that comes after `boot_completed`.
- **`--ecn`, not `--es`, for the component.** A string is refused as "Invalid
  parameter found!", which reads as a fault of the payload.
- **The host is its LAN address**, not 10.0.2.2: the download runs under an
  app's uid, and 10.0.2.2 answers root's shell alone.
- **Never tap *Reset*** on "Can't set up device" in a script: `reset` is the way
  back.

## The checks of SPEC §10

A block's emulator check, in order. Each line is a thing to see, not a log
line to trust.

1. `./gradlew :core:test` passes.
2. `restore` prints `no Shinkan on the device`.
3. `install`, then `provision`: `Success: Device owner set to package
   io.github.iverlein.shinkan.beta/...`; the app opens on the PIN to be
   set, not the setup page (`shot`); the PIN typed twice (`tap 4` …
   `tap OK`) applies the hold and shows the home.
4. The hold: `adb -s emulator-5554 shell dumpsys device_policy` names
   `ShinkanAdmin` as the device owner, and once the hold is applied, the
   user restrictions of the policy and the suspended packages
   (`setPackagesSuspended` returns the packages it could not suspend; read
   it).
5. The filter: `adb shell dumpsys connectivity` shows Shinkan's VPN with
   lockdown; `adb shell ping -c 1` of a blocked name fails to resolve and of
   an unblocked name resolves; `adb logcat` shows no error from
   `FilterService`.
6. The debug build keeps adb after the hold: `no_debugging_features` is
   skipped under `BuildConfig.DEBUG` (since block 3b); `adb get-state` says
   `device` after the PIN is set.
7. The pages: `tap` and `shot` through what the block built.
8. `restore` prints `no Shinkan on the device`.
