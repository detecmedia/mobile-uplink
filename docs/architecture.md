# Architecture

**Dokumentation:** [Deutsch](de/architecture.md)

```text
DSL/Ethernet ─┐
USB tethering ├─> Raspberry Pi route selector ─> LAN clients
Wi-Fi hotspot ┘             │
                            ├─> web status page
Android companion app ──────┘
```

WireGuard is intentionally outside the core project. It is an optional consumer of whichever uplink is currently available, not a way to communicate when all uplinks are down.

DHCP clients on the internal network keep the Raspberry Pi as their gateway;
only the Pi's upstream route changes. IPv6 must be deliberately disabled,
filtered, or routed through the Pi so it cannot create an uncontrolled path
around the gateway.

## Uplink priority

1. USB tethering as the first manually enabled uplink
2. Phone Wi-Fi hotspot as the second manually enabled uplink
3. DSL/Ethernet as the Speedport fallback

