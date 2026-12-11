# Mobile Uplink

**Documentation:** [Deutsch / German](README.de.md)

**Development workflow:** [English](docs/development-workflow.md) · [Deutsch](docs/development-workflow.de.md)

**Beginner guide:** [Getting started](docs/getting-started.md) · [Deutsch](docs/getting-started.de.md)

Raspberry Pi internet failover using USB tethering or a mobile Wi-Fi hotspot, with an Android companion app and web-based connection monitoring.

![Mobile Uplink architecture](docs/assets/social-preview.svg)

Mobile Uplink is for homes, small labs, and remote Raspberry Pi installations
that must stay reachable when the normal DSL connection is unreliable. The
phone uplinks are enabled manually; the Pi selects the best available route
without rebooting.

## Why use it?

- keep a Raspberry Pi gateway online during a DSL outage;
- prefer Android USB tethering, then a phone Wi-Fi hotspot;
- keep the Speedport/VLAN connection as a fallback;
- inspect routes, interfaces, traffic, and phone status in a web page;
- use the Android app to report Wi-Fi, hotspot, USB, internet, battery, and
  charging state;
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

The intended setup keeps the phone uplinks primary when manually enabled: USB tethering first, phone Wi-Fi hotspot second, and DSL/Ethernet as the Speedport fallback. The Raspberry Pi selects the best active uplink automatically.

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

