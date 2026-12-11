# Android companion app

The app reports the phone's network state to the Raspberry Pi and warns the user about problematic combinations, for example:

- USB tethering active while phone Wi-Fi is still enabled
- hotspot active without validated mobile internet
- server heartbeat missing

Directly toggling Wi-Fi is restricted for ordinary Android apps. The first version therefore focuses on reliable status reporting and audible/user-visible warnings.

## Automatic safety rule

The foreground status service keeps running when the app is not visible. Every five seconds it checks for USB tethering or a Wi-Fi hotspot. If either uplink is active while the phone's normal Wi-Fi radio is still enabled, the app requests that Wi-Fi be disabled through Shizuku. It does not start or stop tethering or the hotspot. Shizuku must be running and authorized; otherwise the state remains visible but no automatic change is made.

German documentation: [README.de.md](README.de.md)

USB detection also reads the read-only system property `sys.usb.config`. When Shizuku is running, it additionally reads `svc usb getFunctions`, so status reporting still works when Shizuku is stopped.

