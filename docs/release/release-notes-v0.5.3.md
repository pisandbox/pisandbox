**PiSandbox is a pocket Linux computer for learning to code.** It runs a real Debian 12 (bookworm, arm64) system
with Python 3.11, `apt` and `sudo` on your Android phone: no root, no account, and nothing to download on the first
start. It also simulates a 40-pin GPIO header, so the classic LED and button lessons work on screen.

This update is all about learning: a guided tour of the app, a step-by-step class that teaches the terminal and
Python from zero, and four new missions.

## What's new in 0.5.3
* **Class: Learn to code** (Lessons tab). Five units of small, friendly steps for any age and no experience:
  terminal basics (pwd, ls, cd, mkdir, cat, nano, running a script, ^C), Python's first words (print, maths,
  variables, input), decisions and loops (if, for, while), functions, and finally your own program that lights LEDs
  and reacts to a button on the GPIO board. Every step says exactly what to type and checks that it worked before you
  move on. **Type it** can type the command for you, and your progress is saved.
* **App tour.** A one-minute walk through the tabs, the extra keys and how to stop a program, on the first start
  (skippable) and any time from Settings → App tour.
* **Four new missions**: Morse code SOS (flash your own message too), a smooth PWM LED fade, a Simon memory game
  with four coloured LEDs and buttons, and a 4-LED binary counter.

## Highlights
* **Terminal** with an extra-keys row (^C, Esc, Tab, latching Ctrl/Alt, arrows) and an optional handheld Game mode.
* **Simulated GPIO**: `gpiozero`, the classic GPIO library many tutorials use, and the `gpio` command drive an
  on-screen header. Outputs light up as LEDs (in colour) and inputs are buttons you press and hold.
* **Nine missions** that stop politely on ^C, a **file browser** that can run `.py` files, a **browser** for web
  servers you start in Linux, and button / typing sounds you can switch off.
* Keeps running in the background, with a notification that has **Power off**.
* **Private by design**: no analytics, ads, crash reporting or third-party SDKs, and the app makes no network
  connections of its own. Read the [privacy policy](https://pisandbox.github.io/pisandbox/privacy.html).

Website: https://pisandbox.github.io/pisandbox/ · Full list of changes: [CHANGELOG.md](https://github.com/pisandbox/pisandbox/blob/main/CHANGELOG.md).

## Install
You need Android 8.0 or newer on a 64-bit ARM phone, and about **600 MB free** for the first start.

1. Download **`pisandbox-@VERSION@-release.apk`** (below) on the phone and open it.
2. When Android asks, let your browser or file manager **install unknown apps**: tap Settings, turn on
   *Allow from this source*, then go back and tap Install. On Samsung phones, turn off Auto Blocker while you
   install.
3. If Play Protect warns you, tap *More details → Install anyway*. The app targets Android 9 APIs on purpose.
4. Open PiSandbox. Setting up Linux takes 20–60 seconds the first time.

**Had a test (debug) build installed?** Copy anything you want to keep out of `/home/pi`, then uninstall the test
build. A release build cannot install over a debug-signed one. More help is in
[docs/INSTALL.md](https://github.com/pisandbox/pisandbox/blob/main/docs/INSTALL.md).

## Verify
```
sha256sum -c pisandbox-@VERSION@-release.apk.sha256      # or: sha256sum -c SHA256SUMS
apksigner verify --print-certs pisandbox-@VERSION@-release.apk
```
| File | SHA-256 |
|---|---|
| `pisandbox-@VERSION@-release.apk` (@APK_SIZE@) | `@APK_SHA256@` |
| `pisandbox-@VERSION@-rootfs-bookworm-arm64.tar.xz` | `@ROOTFS_SHA256@` |
| `pisandbox-@VERSION@-source.tar.gz` | `@SRC_SHA256@` |

Signing certificate SHA-256: `@CERT_SHA256@`

## Assets
* `pisandbox-@VERSION@-release.apk`: the app (versionCode @VERSION_CODE@).
* `pisandbox-@VERSION@-rootfs-bookworm-arm64.tar.xz`: the Debian rootfs inside the APK, byte for byte. Source
  builds download it with `PISANDBOX_ROOTFS=prebuilt scripts/fetch-assets.sh`, so they don't need to rebuild it.
* `pisandbox-@VERSION@-source.tar.gz`: the complete source of this release (`git archive`, tree `@TREE@`).
* `pisandbox-@VERSION@-proot-aarch64.tar.gz`: the PRoot 5.1.107.101 binaries (Termux aarch64 build, the same ones as
  in 0.5.2) that source builds stage into the APK. Termux no longer serves the old `.deb`, so they are pinned here
  (`pisandbox-proot` in `scripts/assets.lock`). The corresponding source is the pinned `host-proot-src` tarball.
* `SHA256SUMS`

## Licence and source
PiSandbox is free software under the GPL-3.0-or-later. It bundles PRoot (GPL-2.0-or-later), talloc
(LGPL-3.0-or-later), Debian 12 packages, gpiozero/colorzero (BSD-3-Clause) and the Termux terminal libraries
(Apache-2.0). See [THIRD_PARTY.md](https://github.com/pisandbox/pisandbox/blob/main/THIRD_PARTY.md); the exact Debian
package list is in `rootfs/manifest-bookworm-arm64.txt`. The written source offer is in the app under
Settings → About & licenses.

Raspberry Pi is a trademark of Raspberry Pi Ltd. PiSandbox is not affiliated with or endorsed by Raspberry Pi Ltd.
Debian is a registered trademark of Software in the Public Interest, Inc.
