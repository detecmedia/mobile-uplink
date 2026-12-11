# Web status page installation

**Deutsch:** [README.de.md](README.de.md)

The web page is a small PHP application. It observes interfaces and routes;
it does not configure the whole server and it must not be exposed directly to
the public internet.

## Prerequisites

- Raspberry Pi or another Debian-like Linux host
- Nginx or Apache
- PHP 8.1+ with the CLI/FPM SAPI
- `iproute2`, `curl`, `dig`, `iw`, and `sudo`
- the network profiles from `server/deploy/network/`, adapted locally

The application expects these interface names by default:

| Purpose | Interface |
|---|---|
| Speedport/VLAN | `eth0.10` |
| USB tethering | `usb0` |
| phone hotspot | `wlan0` |

Change them in `server/web/index.php` only when the local network uses other
names.

## Install the application

Example for Nginx with PHP-FPM:

```sh
sudo install -d -o root -g www-data -m 0755 /var/www/mobile-uplink
sudo cp -a server/web/index.php /var/www/mobile-uplink/index.php
sudo chown -R root:www-data /var/www/mobile-uplink
sudo chmod 0644 /var/www/mobile-uplink/index.php
```

Create a site configuration that points the document root to
`/var/www/mobile-uplink` and forwards PHP files to the installed PHP-FPM
socket. Keep the site bound to the LAN address or put it behind the existing
VPN; do not use a public reverse proxy without authentication and TLS.

After enabling the site, verify locally:

```sh
curl -fsS http://127.0.0.1/status
curl -fsS http://127.0.0.1/status?format=json | jq .
```

The exact URL depends on the chosen virtual host. A `404` at `/status` is
normal unless the virtual host explicitly maps that path; the application
itself is normally served at `/`.

## Restricted ADB helper

The page can read phone battery/Wi-Fi/USB state and can request USB function
changes through a dedicated root-owned wrapper. Do not grant the web user a
general shell or unrestricted `sudo`.

The wrapper should validate a fixed command set, for example:

```text
adb -s <approved-device> shell svc usb getFunctions
adb -s <approved-device> shell svc usb setFunctions rndis,adb
adb -s <approved-device> shell svc usb setFunctions mtp,adb
adb -s <approved-device> shell settings get global wifi_on
adb -s <approved-device> shell dumpsys battery
```

Use a locally installed wrapper such as `/usr/local/sbin/server-lan-adb` and
an exact `sudoers` rule for the web service account. Never publish the device
serial, private keys, passwords, or the real sudoers file.

## Network installation order

1. Install and test the primary tagged Ethernet/VLAN profile.
2. Install the DHCP hook for `usb0` and verify that it receives an address.
3. Configure the phone hotspot profile for `wlan0` without embedding its
   password in Git.
4. Assign route metrics so only the intended uplink becomes the default.
5. Install the web page and verify its JSON output from the LAN.
6. Test the VPN from an outside network before changing the default metrics.

Useful checks:

```sh
ip -br address
ip -4 route
ip route get 1.1.1.1
curl -fsS http://<phone-gateway>:8787/status
curl -fsS http://<server-name>/status?format=json | jq .
```

The phone status endpoint is local to the current phone uplink. Its address
can change between USB tethering and a Wi-Fi hotspot, so production code must
discover the active gateway rather than hard-code one private address.

## Security and recovery

- keep the page LAN/VPN-only;
- do not expose port 8787 or the PHP page to the internet;
- validate every interface and route change after installation;
- keep a console/SSH fallback before changing routing;
- test a reboot and confirm the primary VLAN returns without enabling a
  mobile fallback automatically.
