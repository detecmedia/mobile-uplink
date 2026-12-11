# Mobile Uplink

**Entwicklungsworkflow:** [Deutsch](docs/development-workflow.de.md) · [English](docs/development-workflow.md)

**Einsteiger-Anleitung:** [Deutsch](docs/getting-started.de.md) · [English](docs/getting-started.md)

Raspberry-Pi-Internet-Fallback über USB-Tethering oder den WLAN-Hotspot eines Mobiltelefons – mit Android-Begleit-App und Weboberfläche zur Überwachung.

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

