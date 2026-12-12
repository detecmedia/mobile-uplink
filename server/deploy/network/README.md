# Network configuration

These files are public installation templates for a Raspberry Pi with one primary uplink and two manually enabled phone fallbacks.

## Uplink roles

| Role | Interface | Activation | Target priority |
|---|---|---|---:|
| USB tethering | `usb0` | manual on the phone, automatic DHCP on the Pi | 50 |
| Phone Wi-Fi hotspot | `wlan0` | manual on the phone and Pi connection | 100 |
| Speedport/DSL fallback | `eth0.10` | automatic | 200 |

The live reference system currently uses legacy ifupdown for the base Ethernet and USB interface, while NetworkManager stores the VLAN and Wi-Fi connection profiles. The public project keeps these concerns explicit and must not publish credentials.

## Stable internal DNS

The Pi-hole DNS server belongs to the internal LAN/VLAN 20 and must not follow
the changing WAN. Configure every uplink and Docker to use the fixed internal
DNS address `${INTERNAL_DNS}` (the live example uses `192.168.2.11`). The DHCP
client template in [`dhclient.conf.example`](dhclient.conf.example) overrides
DNS servers advertised by a phone or router, so an old USB-tethering DNS cannot
remain active after switching back to DSL.

For Docker, install [`daemon.json.example`](daemon.json.example) as
`/etc/docker/daemon.json` and restart Docker during a planned maintenance
window. The Pi-hole container itself must use its own fixed address as its
container DNS to avoid a resolver loop.

If Pi-hole provides DHCP/DNS on VLAN 20, declare that network in Compose as
well; do not attach it only with a one-time `docker network connect` command.
Otherwise a later container recreation can remove the VLAN-20 interface and
clients may receive a lease from an unintended DHCP server.

```yaml
services:
  pihole:
    networks:
      pihole_vlan20:
        ipv4_address: ${INTERNAL_DNS}

networks:
  pihole_vlan20:
    external: true
```

## Private values

Replace all placeholders before installation:

- `${PRIMARY_ADDRESS}`
- `${PRIMARY_GATEWAY}`
- `${HOTSPOT_SSID}`
- `${HOTSPOT_PASSWORD}`
- local DNS servers

Never commit a real Wi-Fi password, token, phone serial number or private key.

The `dhclient-usb0-default-route` hook keeps the DHCP-provided USB-tethering
gateway as the preferred default route (metric 50). It is deliberately based
on the gateway supplied by DHCP; no phone-specific address is hard-coded.
