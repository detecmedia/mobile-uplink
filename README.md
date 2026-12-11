# Mobile Uplink

**Documentation:** [Deutsch / German](README.de.md)

**Development workflow:** [English](docs/development-workflow.md) · [Deutsch](docs/development-workflow.de.md)

**Beginner guide:** [Getting started](docs/getting-started.md) · [Deutsch](docs/getting-started.de.md)

Raspberry Pi internet failover using USB tethering or a mobile Wi-Fi hotspot, with an Android companion app and web-based connection monitoring.

The intended setup keeps the phone uplinks primary when manually enabled: USB tethering first, phone Wi-Fi hotspot second, and DSL/Ethernet as the Speedport fallback. The Raspberry Pi selects the best active uplink automatically.

## Repository layout

- `server/` — Raspberry Pi network configuration, web interface and installation templates
- `android/` — Android companion app
- `protocol/` — status and control API shared by the app and server
- `docs/` — architecture, security and deployment notes

Personal live configuration is deliberately excluded. Use the templates and document local values separately.

