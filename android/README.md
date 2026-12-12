# Android companion app

The app reports the phone's network state to the Raspberry Pi and warns the user about problematic combinations, for example:

- USB tethering active while phone Wi-Fi is still enabled
- hotspot active without validated mobile internet
- server heartbeat missing

Directly toggling Wi-Fi is restricted for ordinary Android apps. The first version therefore focuses on reliable status reporting and audible/user-visible warnings.

## Read-only status reporting

The foreground status service keeps running when the app is not visible. It regularly reads USB tethering, Wi-Fi hotspot, normal Wi-Fi, battery and Internet state and makes the information available locally to the server.

The app does not switch any network function by itself. Android notification permission and the running status service must be allowed.

## Example screen

The app shows the phone uplink and, below it, the actual WAN path reported by
the server. The appearance follows the Android light or dark theme.

![Status screen in dark mode](docs/assets/status-screen-dark.png)

The German strings are used only when Android is set to German; all other
device languages use the English default:

![Status screen in English](docs/assets/status-screen-en.png)

German documentation: [README.de.md](README.de.md)

USB detection also reads the read-only system property `sys.usb.config`, so status reporting does not require an additional privilege service.

