# Raspberry Pi server

**Documentation:** [Deutsch / German](README.de.md)

This part contains the generic server-side implementation:

- uplink detection and route priority
- USB tethering (`usb0`)
- phone Wi-Fi hotspot (`wlan0`)
- web status page
- phone status API client

The reference installation uses a primary DSL uplink and manually enabled mobile fallbacks. Credentials, phone identifiers and local VLAN details must be supplied through local configuration.

## Planned priority

1. DSL/Ethernet
2. USB tethering
3. Wi-Fi hotspot

