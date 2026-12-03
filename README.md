# MogaBridge

Bring a **MOGA Pocket** (Mode A) back to life on modern Android — a small fight against programmed obsolescence, no root required.

**Independent project — not affiliated with, endorsed by, or connected to PowerA, MOGA, or their partners.** “MOGA” / “PowerA” name the hardware only.

---

## User guide

### What you need

- A **MOGA Pocket** with **fresh AAA** batteries (flashing **red** PowerA = replace batteries first)
- An Android phone with Bluetooth (tested on Xiaomi / Android 12)
- This app installed

The controller will **not** show up as a normal paired gamepad in system Bluetooth settings for everyday use. MogaBridge talks Mode A over RFCOMM directly.

### 1. Connect the controller

1. Open **MogaBridge**.
2. Grant Bluetooth permissions if asked.
3. If the PowerA LED is **off**, press PowerA once so it **blinks blue** (wake / discoverable). You do **not** need to hold it the whole time.
4. Wait until the badge shows **Game mode** and the on-screen pad lights up when you press buttons.

<p align="center">
  <img src="screenshots/01-connection.jpg" alt="Connecting to the MOGA Pocket" width="320">
  &nbsp;
  <img src="screenshots/02-game-mode.jpg" alt="Game mode — MOGA active" width="320">
</p>

**Tips**

- Keep the app in Recents while you play — swiping it away stops the Bluetooth session on purpose.
- If connection fails repeatedly, tap **Try again**, check batteries, and wake the pad again.
- Don’t leave a failing app hammering reconnects; that makes a weak pad worse.

### 2. Enable the virtual keyboard (IME)

Games and emulators receive pad input through Android’s **input method** (same idea as classic “virtual keyboard” Mode A hosts). Stock Android cannot create a real system gamepad without root.

In **System config**:

1. Tap **Enable MogaBridge keyboard** → turn on **MogaBridge Controller** in system settings → return to the app.  
   Status dot should turn **green** / “Enabled”.
2. Tap **Select MogaBridge input method** → choose **MogaBridge Controller**.  
   Status dot should turn **green** / “Selected”.

<p align="center">
  <img src="screenshots/03-method-input.jpg" alt="Choose MogaBridge Controller as input method" width="320">
  &nbsp;
  <img src="screenshots/04-input-method-selected.jpg" alt="IME enabled and selected — both status dots green" width="320">
</p>

Leave that IME selected while you use an emulator or any app that should receive keys.

### 3. Pick a control layout profile

| Profile | Best for |
|---------|----------|
| **Nintendo** (default) | A↔B and X↔Y on `BUTTON_*` — Nintendo muscle memory |
| **Xbox** | Face A/B/X/Y → `BUTTON_A/B/X/Y` 1:1 |
| **Gamepad** | Classic IME — `BUTTON_*` + D-pad / WASD |
| **Letters** | Smoke-test in Search/Notes (types visible characters) |

Change profiles anytime on the main screen; the choice is saved as your **default** for next launch, and the IME picks up the new map immediately.

<p align="center">
  <img src="screenshots/05-profiles-and-tester.jpg" alt="Control layout profiles and controller tester" width="320">
</p>

### 4. Use with an emulator

1. Connect until **Game mode**.
2. Confirm IME **enabled** + **selected** (green dots).
3. Choose **Gamepad** or **Xbox** (usually).
4. Switch to your emulator (**keep MogaBridge open** in Recents).
5. In the emulator’s input settings, bind controls while pressing the Pocket — it should see keyboard/gamepad key events from the IME.

The **Controller tester** section in MogaBridge still shows live presses so you can confirm the pad while switching apps.

**Limits (Android, not us being lazy)**

- Sticks are sent as **digital** directions (D-pad / keys), not true analog axes, via IME.
- Keys only go to apps that accept the IME / have a focus path that receives `KeyEvent`s.
- Swiping MogaBridge out of Recents ends the session; open the app again to reconnect.

### On-screen sections

1. **Connection** — link badge + status  
2. **System config** — IME enable/select + green/gray status  
3. **Control layout profiles** — Letters / Gamepad / Xbox / Nintendo  
4. **Controller tester** — live buttons and sticks  

---

## Why this exists

PowerA abandoned the old Pivot / Mode A host story. Working Pocket hardware was headed for e-waste (**programmed obsolescence**). MogaBridge is an independently written modern-Android host so owners can keep using the pads they already have — unofficial and not affiliated with PowerA/MOGA.

**Hardware:** I developed and tested this with a **MOGA Pocket** only. Other Mode A controllers may work; I can’t test them myself. Issues, PRs, and “I tried model X” reports are very welcome.

---

## Works today

Connection, live pad UI, and IME input with profiles are ready for emulator smoke-testing on a **MOGA Pocket**. No separate host keep-alive is needed — the pad’s idle heartbeat is enough.

---

## Code map (short)

| Piece | Role |
|-------|------|
| `MainActivity` | Permissions, UI shell |
| `MogaBridgeApp` | Process-wide `MogaLink` |
| `MogaLink` | Discovery / bond / RFCOMM / Mode A session |
| `MogaScreen` | Compose UI |
| `MogaImeService` | IME → `KeyEvent` into the focused app |
| `ImeProfile` | Letters / Gamepad / Xbox / Nintendo maps |
| `PacketParser` | 12-byte frames → `MogaState` |

---

## Inspiration

Built with inspiration from the wider Mode A community and modern ports of the idea (hosts that keep these pads useful on current platforms), including projects such as [MogaSerial](https://github.com/Zel-os/MogaSerial), [moga-uinput](https://github.com/jakobend/moga-uinput), [esp32_moga](https://github.com/sensboston/esp32_moga), [sensboston/MOGA](https://github.com/sensboston/MOGA), and classic Pivot-era Mode A apps. MogaBridge is original code for today’s Android — not a redistribution of abandoned proprietary hosts.

---

## Legal note (not legal advice)

The goal is **interoperability**: an independently written program that speaks the Mode A protocol so owned hardware works again. Jurisdictions differ; relevant starting points include:

- **US:** [17 U.S.C. § 1201(f)](https://www.copyright.gov/title17/92chap12.html#1201) (reverse engineering for interoperability under the DMCA)
- **EU:** [Directive 2009/24/EC](https://eur-lex.europa.eu/eli/dir/2009/24/oj/eng) Art. 6 (decompilation when indispensable for interoperability)

This is **not legal advice**. If you need certainty for your situation, talk to a lawyer in your jurisdiction.

---

## License

MogaBridge is **[free software](https://www.gnu.org/philosophy/free-sw.en.html)** under the [GNU General Public License v3.0 or later](LICENSE) ([GPL-3.0-or-later](https://spdx.org/licenses/GPL-3.0-or-later.html)).

It is also **[kopimi](https://www.kopimi.com/)** — please copy, share, fork, and keep old pads alive.

Contributions via issues/PRs are welcome.
