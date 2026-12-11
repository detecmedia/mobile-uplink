# Raspberry Pi server

**Documentation:** [Deutsch / German](README.de.md)

This part contains the generic server-side implementation:

- uplink detection and route priority
- USB tethering (`usb0`)
- phone Wi-Fi hotspot (`wlan0`)
- web status page
- phone status API client

The reference installation keeps the Speedport available as a fallback and manually enables the phone uplinks. Credentials, phone identifiers and local VLAN details must be supplied through local configuration.

## Planned priority

1. USB tethering (`usb0`, metric 50)
2. Wi-Fi hotspot (`wlan0`, metric 100)
3. Speedport/DSL (`eth0.10`, metric 200)

## Installation

The public installation notes are available in [server/deploy/web/README.md](deploy/web/README.md). They cover the PHP web page, PHP-FPM/Nginx, the restricted command wrapper, and the network templates in `deploy/network/`.

Do not copy the live configuration from a private installation. Start with the
examples, replace the placeholders, validate the route metrics, and keep the
web page reachable only from the trusted LAN or VPN.

