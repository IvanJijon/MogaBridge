# MogaBridge

<p align="center">
  <img src="logo.png" alt="MogaBridge logo" width="160">
</p>

Bring a **MOGA Pocket** (Mode A) back to life on modern Android; a small fight against programmed obsolescence, no root required.

**Independent project; not affiliated with, endorsed by, or connected to PowerA, MOGA, or their partners.** “MOGA” / “PowerA” name the hardware only.

If this tool saved you time, I don’t accept personal donations; please consider supporting anti-racism work in Europe instead:

[![Donate to ENAR](https://img.shields.io/badge/Donate-ENAR-black?style=for-the-badge)](https://www.enar-eu.org/donate/)

---

## Install

1. Download the APK from [Releases](https://github.com/IvanJijon/MogaBridge/releases/latest).
2. On the phone, allow installs from that source if Android asks (unknown apps).
3. Open the APK and install, then launch **MogaBridge**.

Or build from source with Android Studio / `./gradlew :app:assembleRelease`.

---

## What you need

- **MOGA Pocket** with fresh AAA batteries
- Android phone with Bluetooth (tested on Xiaomi / Android 12)
- This app installed (see above)

Mode A talks over RFCOMM; the pad will **not** appear as a normal system gamepad.

---

## 1. Connect

1. Turn on the PowerA controller; LED should **blink blue** (pairing mode).
2. In the phone’s **system Bluetooth settings**, find the controller and **pair** it (first time on that phone).
3. Open **MogaBridge** and grant Bluetooth if asked.
4. Wait for **Game mode** and live button feedback on screen.

On a new phone the app stays on “Looking for MOGA…” until the pad is paired in system Settings; after that it goes straight to connecting.

<p align="center">
  <img src="screenshots/01-connection.jpg" alt="Connecting to the MOGA Pocket" width="320">
  &nbsp;
  <img src="screenshots/02-game-mode.jpg" alt="Game mode, MOGA active" width="320">
</p>

Keep the app in **Recents** while you play; swiping it away ends the Bluetooth session on purpose.

---

## 2. Enable the IME

Pad input is injected through an Android **input method** (IME). Stock Android cannot expose a real system gamepad without root.

1. Tap **Keyboard settings** → turn on **MogaBridge Controller** → return (dot **green** / Enabled).
2. Tap **Change input method** → choose **MogaBridge Controller** (dot **green** / Selected).

<p align="center">
  <img src="screenshots/03-method-input.jpg" alt="Choose MogaBridge Controller as input method" width="320">
  &nbsp;
  <img src="screenshots/04-input-method-selected.jpg" alt="IME enabled and selected, both status dots green" width="320">
</p>

Leave that IME selected while you play.

---

## 3. Pick a profile

| Profile | Best for |
|---------|----------|
| **Nintendo** (default) | A↔B / X↔Y, Nintendo muscle memory |
| **Xbox** | A/B/X/Y match an Xbox layout |
| **Gamepad** | Generic gamepad keys plus D-pad / WASD |
| **Letters** | Debug only; types letters so you can see presses |

<p align="center">
  <img src="screenshots/05-profiles-and-tester.jpg" alt="Control layout profiles and controller tester" width="320">
</p>

Then try it with an emulator; keep MogaBridge in Recents, pick **Gamepad** or **Xbox**, and bind controls while pressing the Pocket.

**Limits:** sticks are digital (not analog); keys only reach apps that accept IME focus; swipe from Recents ends the session.

---

## Why / scope

PowerA abandoned the old Mode A host story. MogaBridge is an independently written host so owned Pocket hardware stays useful.

Tested on a **MOGA Pocket** only. Other Mode A pads may work; reports welcome (**Pro**, **Pro Power**, **Hero Power** on the **A** switch; Pocket is Mode A-only). Later PowerA HID-only pads (e.g. XP5-X Plus, XP-Ultra) are out of scope.

### Why Mode A still helps Pro & Hero

Those models also have **Mode B** (standard HID), but people still use Mode A hosts because:

- **Triggers:** on some Android/Windows setups, Mode B maps L2/R2 oddly (e.g. gas/brake), so games ignore them; Mode A exposes triggers cleanly.
- **Pairing / lag:** Mode B on these older pads often pairs poorly or feels laggy on newer Android; Mode A’s RFCOMM stream tends to stay solid (commonly noted on r/EmulationOnAndroid).

Built with inspiration from the Mode A community ([MogaSerial](https://github.com/Zel-os/MogaSerial), [moga-uinput](https://github.com/jakobend/moga-uinput), [esp32_moga](https://github.com/sensboston/esp32_moga), [sensboston/MOGA](https://github.com/sensboston/MOGA)). Original code; not a redistributed proprietary host.

---

## Legal

MogaBridge is an independently written host for **interoperability**; it speaks Mode A using publicly documented community knowledge so owned hardware keeps working. See US [17 U.S.C. § 1201(f)](https://www.copyright.gov/title17/92chap12.html#1201) and EU [Directive 2009/24/EC](https://eur-lex.europa.eu/eli/dir/2009/24/oj/eng) Art. 6.

---

## License

MogaBridge is **[free software](https://www.gnu.org/philosophy/free-sw.en.html)** under the [GNU General Public License v3.0 or later](LICENSE) ([GPL-3.0-or-later](https://spdx.org/licenses/GPL-3.0-or-later.html)).

It is also **[kopimi](https://www.kopimi.com/)**; please copy, share, fork, and keep old pads alive.

Built with help from [Cursor](https://cursor.com/) as an AI coding assistant.

Contributions via issues/PRs are welcome.
