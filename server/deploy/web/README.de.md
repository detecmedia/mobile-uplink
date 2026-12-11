# Installation der Web-Statusseite

**English:** [README.md](README.md)

Die Webseite ist eine kleine PHP-Anwendung. Sie beobachtet Schnittstellen und
Routen, konfiguriert aber nicht den gesamten Server. Sie darf nicht direkt ins
öffentliche Internet gestellt werden.

## Voraussetzungen

- Raspberry Pi oder Debian-ähnliches Linux
- Nginx oder Apache
- PHP 8.1+ mit CLI/FPM
- `iproute2`, `curl`, `dig`, `iw` und `sudo`
- lokal angepasste Netzwerkvorlagen aus `server/deploy/network/`

Standardmäßig werden diese Schnittstellen erwartet:

| Zweck | Schnittstelle |
|---|---|
| Speedport/VLAN | `eth0.10` |
| USB-Tethering | `usb0` |
| Handy-Hotspot | `wlan0` |

Bei anderer lokaler Benennung muss die Zuordnung in `server/web/index.php`
angepasst werden.

## Anwendung installieren

Beispiel für Nginx mit PHP-FPM:

```sh
sudo install -d -o root -g www-data -m 0755 /var/www/mobile-uplink
sudo cp -a server/web/index.php /var/www/mobile-uplink/index.php
sudo chown -R root:www-data /var/www/mobile-uplink
sudo chmod 0644 /var/www/mobile-uplink/index.php
```

Eine Site-Konfiguration muss den Dokumentenstamm auf
`/var/www/mobile-uplink` setzen und PHP-Dateien an den installierten
PHP-FPM-Socket weiterleiten. Die Site nur an die LAN-Adresse binden oder über
das vorhandene VPN bereitstellen. Kein öffentlicher Reverse-Proxy ohne
Authentifizierung und TLS.

Lokal prüfen:

```sh
curl -fsS http://127.0.0.1/status
curl -fsS http://127.0.0.1/status?format=json | jq .
```

Die genaue URL hängt vom virtuellen Host ab; normalerweise läuft die Anwendung
unter `/`. Ein `404` unter `/status` ist daher nicht automatisch ein Fehler.

## Eingeschränkter ADB-Wrapper

Die Seite kann Akku-, WLAN- und USB-Zustand des Handys lesen und USB-Funktionen
über einen root-eigenen Wrapper anfordern. Der Webbenutzer darf keine freie
Shell und kein uneingeschränktes `sudo` erhalten.

Der Wrapper soll nur eine feste Befehlsmenge akzeptieren, zum Beispiel:

```text
adb -s <freigegebenes-geraet> shell svc usb getFunctions
adb -s <freigegebenes-geraet> shell svc usb setFunctions rndis,adb
adb -s <freigegebenes-geraet> shell svc usb setFunctions mtp,adb
adb -s <freigegebenes-geraet> shell settings get global wifi_on
adb -s <freigegebenes-geraet> shell dumpsys battery
```

Eine lokale Installation kann dafür `/usr/local/sbin/server-lan-adb` und eine
exakte `sudoers`-Regel für den Webdienst verwenden. Geräteseriennummern,
Passwörter, private Schlüssel und die echte sudoers-Datei gehören nicht ins
Repository.

## Reihenfolge der Netzwerkinstallation

1. Primäre getaggte Ethernet-/VLAN-Verbindung installieren und prüfen.
2. DHCP-Hook für `usb0` installieren und eine Adresse prüfen.
3. Handy-Hotspot für `wlan0` einrichten, ohne das Passwort in Git abzulegen.
4. Routenmetriken setzen und die gewünschte Standardroute prüfen.
5. Webseite installieren und JSON-Ausgabe aus dem LAN prüfen.
6. VPN aus einem fremden Netz testen, bevor Routenmetriken geändert werden.

Nützliche Prüfungen:

```sh
ip -br address
ip -4 route
ip route get 1.1.1.1
curl -fsS http://<handy-gateway>:8787/status
curl -fsS http://<server-name>/status?format=json | jq .
```

Der Handy-Endpunkt gehört zum jeweils aktiven Handy-Uplink. Seine private IP
kann sich zwischen USB-Tethering und WLAN-Hotspot ändern. Eine produktive
Implementierung darf daher keine einzelne private IP fest einprogrammieren.

## Sicherheit und Wiederherstellung

- Webseite nur im LAN/VPN erreichbar machen;
- Port 8787 und die PHP-Seite nicht ins Internet veröffentlichen;
- jede Änderung an Schnittstellen und Routen prüfen;
- vor Routingänderungen eine Konsole/SSH-Ausweichmöglichkeit behalten;
- Neustart testen und sicherstellen, dass VLAN/Speedport zurückkommt, ohne
  automatisch einen mobilen Fallback einzuschalten.
