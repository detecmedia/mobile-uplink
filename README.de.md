# RPI Uplink Switcher

**Entwicklungsworkflow:** [Deutsch](docs/development-workflow.de.md) · [English](docs/development-workflow.md)

**Einsteiger-Anleitung:** [Deutsch](docs/getting-started.de.md) · [English](docs/getting-started.md)

Raspberry-Pi-Internet-Fallback über USB-Tethering oder den WLAN-Hotspot eines Mobiltelefons – mit Android-Begleit-App und Weboberfläche zur Überwachung.

![Mobile-Uplink-Einsteiger-Netzwerk](docs/assets/beginner-topology.svg)

Zusätzlich: [kompakte Architektur-Grafik](docs/assets/social-preview.svg)

RPI Uplink Switcher richtet sich an Heimnetze, kleine Labore und entfernte
Raspberry-Pi-Installationen mit einer schlechten oder unzuverlässigen
Internetleitung. Wenn die normale Leitung nicht ausreicht, wird am Handy
manuell USB-Tethering oder ein WLAN-Hotspot als alternative Internetverbindung
aktiviert. Der Raspberry Pi bleibt dabei das einzige bekannte Gateway im
internen Netz.

## Wofür ist das gedacht?

- eine schlechte Internetleitung durch USB-Tethering oder einen Handy-Hotspot
  ergänzen;
- alle DHCP-Clients dauerhaft über den Raspberry Pi als Gateway betreiben;
- nur den Upstream des Raspberry Pi zwischen Ethernet, USB und WLAN wechseln,
  ohne die Clients neu zu konfigurieren;
- Routen, Schnittstellen, Datenverkehr und Handystatus per Webseite prüfen;
- WLAN, Hotspot, USB, Internet, Akku und Ladestatus aus der Android-App
  übertragen;
- IPv6 im Netz hinter dem Raspberry Pi ausdrücklich planen, abschalten oder
  filtern, damit keine unkontrollierte IPv6-Verbindung am Gateway vorbei
  entsteht;
- eine reproduzierbare Installation ohne Veröffentlichung privater Daten
  aufbauen.

## Schnellstart

1. Die [deutsche Einsteiger-Anleitung](docs/getting-started.de.md) lesen.
2. Die öffentlichen Vorlagen unter `server/deploy/network/` an lokales VLAN,
   Schnittstellen und Gateways anpassen.
3. Die [Webinstallation](server/deploy/web/README.de.md) durchführen.
4. Die Android-Begleit-App installieren und `/status` vom Pi aus prüfen.

Das Repository enthält absichtlich nur Vorlagen und Beispiele. WLAN-Passwörter,
Tokens, private Schlüssel, Handy-Seriennummern und private IP-Pläne gehören
nicht in Git.

## Fragen und Unterstützung

Fragen, Fehlerberichte und Verbesserungsvorschläge können gerne als
[GitHub-Issue](https://github.com/detecmedia/rpi-uplink-switcher/issues) eingereicht
werden.

Die normale Leitung und die Handy-Uplinks sind alternative Upstream-Wege. Der
Raspberry Pi verteilt intern weiterhin seine eigene Gateway-Adresse per DHCP.
Die Clients behalten deshalb ihre Verbindung zum Pi; nur die vom Pi verwendete
Internetroute ändert sich.

## Dokumentation

- [English documentation](README.md)
- [Deutsche Architektur](docs/de/architecture.md)
- [Deutsche Netzwerkkonfiguration](docs/de/network-reference.md)
- [Deutsche Server-Dokumentation](server/README.de.md)
- [Deutsche API-Dokumentation](protocol/status-api.de.md)

## Struktur

- `server/` — Raspberry-Pi-Netzwerk, Weboberfläche und Installation
- `android/` — Android-Begleit-App
- `protocol/` — gemeinsames Status- und Steuerprotokoll
- `docs/` — Architektur, Sicherheit und Deployment

Persönliche Live-Konfigurationen werden nicht veröffentlicht. Zugangsdaten, Tokens, private Schlüssel, Handy-IDs und private Netzwerkinformationen gehören ausschließlich in lokale Konfigurationsdateien.

## Suchbegriffe

Raspberry Pi Internet-Failover · Android USB-Tethering · Handy-WLAN-Hotspot ·
NetworkManager · VLAN-Routing · mobiler Uplink · Heimserver-Fallback ·
Netzwerküberwachung per Weboberfläche

