# Network configuration

These files are public installation templates for a Raspberry Pi with one primary uplink and two manually enabled phone fallbacks.

## Uplink roles

| Role | Interface | Activation | Target priority |
|---|---|---|---:|
| USB tethering | `usb0` | manual on the phone, automatic DHCP on the Pi | 50 |
| Phone Wi-Fi hotspot | `wlan0` | manual on the phone and Pi connection | 100 |
| Speedport/DSL fallback | `eth0.10` | automatic | 200 |

The live reference system currently uses legacy ifupdown for the base Ethernet and USB interface, while NetworkManager stores the VLAN and Wi-Fi connection profiles. The public project keeps these concerns explicit and must not publish credentials.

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
