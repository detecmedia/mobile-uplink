# Mobile Uplink

**Entwicklungsworkflow:** [Deutsch](docs/development-workflow.de.md) · [English](docs/development-workflow.md)

**Einsteiger-Anleitung:** [Deutsch](docs/getting-started.de.md) · [English](docs/getting-started.md)

Raspberry-Pi-Internet-Fallback über USB-Tethering oder den WLAN-Hotspot eines Mobiltelefons – mit Android-Begleit-App und Weboberfläche zur Überwachung.

![Architektur von Mobile Uplink](docs/assets/social-preview.svg)

Mobile Uplink richtet sich an Heimnetze, kleine Labore und entfernte
Raspberry-Pi-Installationen, die auch bei einer gestörten DSL-Verbindung
erreichbar bleiben sollen. Die Handy-Uplinks werden manuell aktiviert; der Pi
wählt die beste verfügbare Route ohne Neustart.

## Wofür ist das gedacht?

- Raspberry-Pi-Gateway bei einer DSL-Störung online halten;
- USB-Tethering und danach Handy-WLAN-Hotspot bevorzugen;
- Speedport/VLAN als Rückfallroute behalten;
- Routen, Schnittstellen, Datenverkehr und Handystatus per Webseite prüfen;
- WLAN, Hotspot, USB, Internet, Akku und Ladestatus aus der Android-App
  übertragen;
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

DSL/Ethernet bleibt die Hauptverbindung. USB-Tethering und WLAN-Hotspot werden am Handy manuell aktiviert; der Raspberry Pi erkennt die verfügbaren Leitungen und wählt automatisch die aktive Route.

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

