# RPI Uplink Switcher

**Documentation:** [Deutsch / German](README.de.md)

**Development workflow:** [English](docs/development-workflow.md) · [Deutsch](docs/development-workflow.de.md)

**Beginner guide:** [Getting started](docs/getting-started.md) · [Deutsch](docs/getting-started.de.md)

Raspberry Pi internet failover using USB tethering or a mobile Wi-Fi hotspot, with an Android companion app and web-based connection monitoring.

![RPI Uplink Switcher beginner topology](docs/assets/beginner-topology.en.svg)

Detailed project overview: [architecture diagram](docs/assets/social-preview.svg)

RPI Uplink Switcher is for homes, small labs, and remote Raspberry Pi installations
with a poor or unreliable internet connection. When the normal line is not
good enough, USB tethering or a phone Wi-Fi hotspot can be enabled manually as
an alternative uplink. The Raspberry Pi remains the only known gateway inside
the local network.

## Why use it?

- supplement a poor internet line with Android USB tethering or a phone
  hotspot;
- keep all DHCP clients using the Raspberry Pi as their gateway;
- switch only the Raspberry Pi's upstream between Ethernet, USB, and Wi-Fi,
  without reconfiguring the clients;
- inspect routes, interfaces, traffic, and phone status in a web page;
- use the Android app to report Wi-Fi, hotspot, USB, internet, battery, and
  charging state;
- explicitly plan, disable, or filter IPv6 behind the Raspberry Pi so clients
  cannot bypass the gateway through an uncontrolled IPv6 path;
- build a reproducible setup without publishing passwords or private network
  details.

## Quick start

1. Read the [English getting-started guide](docs/getting-started.md) or the
   [German guide](docs/getting-started.de.md).
2. Adapt the public templates in `server/deploy/network/` to the local VLAN,
   interfaces, and gateways.
3. Install the web page using the [web installation guide](server/deploy/web/README.md)
   or its [German version](server/deploy/web/README.de.md).
4. Install the Android companion app and test `/status` from the Pi.

The public repository deliberately contains templates and examples only. Do
not commit Wi-Fi passwords, tokens, private keys, phone serial numbers, or
private IP plans.

## Questions and support

Questions, bug reports, and improvement ideas are welcome in
[GitHub Issues](https://github.com/detecmedia/rpi-uplink-switcher/issues).

The normal line and the phone uplinks are alternative upstream paths. The Pi
continues to advertise its own LAN gateway through DHCP, so clients keep using
the Pi while only its upstream route changes.

## Repository layout

- `server/` — Raspberry Pi network configuration, web interface and installation templates
- `android/` — Android companion app
- `protocol/` — status and control API shared by the app and server
- `docs/` — architecture, security and deployment notes

Personal live configuration is deliberately excluded. Use the templates and document local values separately.

## Search terms

Raspberry Pi internet failover · Android USB tethering · phone Wi-Fi hotspot ·
NetworkManager · VLAN routing · mobile uplink · home server fallback · web
network monitoring

