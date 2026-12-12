# Getting started for a small Raspberry Pi failover network

**Deutsch:** [Einsteiger-Anleitung](getting-started.de.md)

This guide is intentionally written for people who are comfortable following
careful steps but do not work with Linux networking every day.

![RPI Uplink Switcher topology](assets/network-topology.svg)

## What this project does

The Raspberry Pi remains the gateway for the home network. When USB tethering
is enabled on the phone, the Pi sees `usb0` and prefers it. The phone Wi-Fi
hotspot is the second manually enabled phone uplink. The Speedport remains the
fallback route.

The project does not require a reboot when changing uplinks.

## IPv6 on the internal network

The failover logic initially covers IPv4. Check whether router
advertisements or global IPv6 addresses still reach the clients directly. If
IPv6 is not intentionally routed through the Raspberry Pi, disable it behind
the Pi or block it with an appropriate firewall policy. Otherwise a client may
use a different internet path even when the IPv4 route is correct.

## Hardware and cables

- Raspberry Pi with Ethernet and a supported Linux distribution
- Speedport/router with an available LAN connection
- managed switch only if VLAN separation is needed
- Android phone and USB cable for tethering
- a second computer for the first setup

## Switch and VLAN example

![Switch VLAN port map](assets/switch-vlan-port-map.svg)

The picture is an example, not a universal switch configuration. Confirm the
VLAN ID, tagged/untagged mode, and port numbers in the switch manual. A common
mistake is making both ends untagged or tagging a port that the Speedport does
not understand.

## First checks

Run these commands on the Pi and keep the output if something goes wrong:

```sh
ip -br address
ip route
ping -c 3 192.168.2.1
```

You should see the Pi's LAN address and, when USB tethering is enabled, an
address on `usb0`. Never copy private addresses from this example blindly.

## USB tethering test

1. Enable USB tethering on the phone.
2. Wait for `usb0` to appear.
3. Check `ip -4 address show usb0`.
4. Check `ip route get 1.1.1.1`.

The selected route should point to `usb0`. If it does not, inspect the DHCP
lease and the USB route hook in `server/deploy/network/`.

## Web status and phone app

The app runs a small local status endpoint while its foreground service is
active:

```text
http://<phone-gateway>:8787/status
```

The server polls this endpoint only when the phone link is reachable. The app
does not need to upload status continuously. Treat the endpoint as local
network traffic and protect it before exposing it beyond the LAN.

The Android app currently works as a read-only status display. It does not
switch Wi-Fi, hotspot or USB tethering by itself.

## If it does not work

- No `usb0`: check the cable, USB tethering, and Android notification/status.
- `usb0` has an address but no default route: inspect the DHCP lease and route
  metric; do not reboot repeatedly.
- VLAN missing: check that the switch profile is persistent and autoconnect is
  enabled.
- Web page says offline: compare the interface name in the page configuration
  with `ip -br address`.
