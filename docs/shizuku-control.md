# Android control with Shizuku

**Deutsch:** [Steuerung mit Shizuku](shizuku-control.de.md)

## Why Shizuku is required

Modern Android restricts ordinary applications from switching Wi-Fi or
controlling tethering. `WifiManager.setWifiEnabled()` is restricted for apps
targeting Android 10 and newer. Tethering uses the system-level
`TetheringManager` API and requires privileged tethering permission.

RPI Uplink Switcher therefore treats Shizuku as an optional control backend. Without
Shizuku, the app still displays status and opens Android settings.

## Required phone app

Install the official **Shizuku** app:

<https://shizuku.rikka.app/download/>

On a non-rooted phone, start Shizuku through ADB or Wireless Debugging. It
normally has to be started again after every reboot.

## First-time setup

1. Install Shizuku.
2. Start it using Wireless Debugging or trusted USB-ADB.
3. Open RPI Uplink Switcher and choose **Shizuku verbinden / Berechtigung prüfen**.
4. Approve RPI Uplink Switcher in Shizuku.
5. Use **Status testen** before attempting any control command.

## Control backends

The app deliberately keeps three functions separate:

- **Wi-Fi radio:** the phone connects itself to a Wi-Fi network.
- **Wi-Fi hotspot:** the phone provides Wi-Fi for other devices.
- **USB tethering:** the phone provides internet over USB; the Pi sees `usb0`.

| Function | Candidate backend | Status |
|---|---|---|
| Read Wi-Fi state | Shizuku shell command | implemented/tested |
| Switch Wi-Fi | `cmd wifi set-wifi-enabled` via Shizuku | experimental |
| USB tethering | `svc usb setFunctions rndis,adb` via Shizuku | experimental |
| Start/stop hotspot | `TetheringManager` from a Shizuku user service | to be tested |

There is no stable generic `cmd connectivity tether` command on the reference
Samsung device. Commands must be tested per Android/vendor version.

On the reference device, the USB command may return exit code 0 while the
device immediately falls back to `sec_charging`. Only the state read after the
command counts as success, not the exit code alone.

## Safety rules

- Every control action is manual and visible in the app.
- USB must not be disabled until another reachable uplink is verified.
- A failed hotspot start must leave USB tethering unchanged.
- The server cannot silently issue commands without authenticated local control.
- Shizuku ADB privileges are not root privileges.

## Troubleshooting

- No Shizuku binder: start Shizuku again after reboot.
- Permission missing: approve RPI Uplink Switcher in Shizuku and repeat the status test.
- Read test works but control fails: use Android settings or a device-owner/system-app deployment.
