# Android companion app

The app reports the phone's network state to the Raspberry Pi and warns the user about problematic combinations, for example:

- USB tethering active while phone Wi-Fi is still enabled
- hotspot active without validated mobile internet
- server heartbeat missing

Directly toggling Wi-Fi is restricted for ordinary Android apps. The first version therefore focuses on reliable status reporting and audible/user-visible warnings.

