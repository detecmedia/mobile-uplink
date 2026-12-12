# Network reference

**Dokumentation:** [Deutsch](de/network-reference.md)

The first reference deployment is a Raspberry Pi that serves the local network and has three possible internet uplinks:

1. DSL through a tagged Ethernet/VLAN connection
2. USB tethering from an Android phone
3. Wi-Fi connection to the phone's hotspot

The user enables USB tethering or the phone hotspot manually. The Pi detects the resulting interface and chooses the active default route by metric. It does not need to reboot or rewrite the LAN configuration.

The Android companion app supplies phone-side facts that the Pi cannot reliably infer, such as whether Wi-Fi is enabled, whether mobile data is validated, and whether USB tethering is active.

## Current reference snapshot

The original live installation was observed with the following behavior:

| Interface | Current live behavior | Public target |
|---|---|---|
| `eth0.10` | DSL/VLAN, metric 200 | metric 200 |
| `usb0` | DHCP, metric 50 | metric 50 |
| `wlan0` | saved hotspot profile but `never-default` | metric 100 and default route allowed |

This difference is intentional in the repository: the live setup is preserved as a reference, while the public templates describe the desired generic failover behavior. No private addresses or credentials are included here.

## Stable internal DNS

Pi-hole is an internal service on LAN/VLAN 20. Its address must remain fixed
while the WAN changes. Configure the uplinks, DHCP client and Docker to use the
same internal Pi-hole address. Do not accept a phone-provided DNS server as the
global resolver: an old USB-tethering DNS can otherwise survive a return to DSL
and make local services such as MQTT appear intermittent.

