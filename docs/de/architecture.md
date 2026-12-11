# Architektur

```text
DSL/Ethernet ─┐
USB-Tethering ├─> Raspberry-Pi-Routing ─> LAN-Clients
WLAN-Hotspot ┘           │
                         ├─> Weboberfläche
Android-App ─────────────┘
```

## Verbindungspriorität

1. USB-Tethering als erster manueller Uplink
2. WLAN-Hotspot als zweiter manueller Uplink
3. DSL/Ethernet als Rückfallroute

Das Handy wird manuell in den jeweiligen Modus versetzt. Der Raspberry Pi konfiguriert die erkannte Schnittstelle per DHCP und wählt die Standardroute anhand der Routenmetriken.

Die DHCP-Clients im internen Netz behalten den Raspberry Pi als Gateway. Nur
der Upstream des Pi ändert sich. IPv6 darf dabei nicht unkontrolliert parallel
am Pi vorbei laufen; es muss im lokalen Netz bewusst deaktiviert, gefiltert oder
vollständig über den Pi geroutet werden.

## Android-App

Die App liefert Informationen, die der Raspberry Pi allein nicht zuverlässig kennen kann:

- WLAN aktiviert oder deaktiviert
- USB-Tethering aktiv oder inaktiv
- mobile Daten aktiv und Internet validiert
- Akku- und Ladestatus
- Zeitpunkt des letzten Heartbeats

Bei einem problematischen Zustand kann die App akustisch und sichtbar warnen.

WireGuard gehört nicht zum Kern des Projekts. Es kann optional den gerade verfügbaren Internetweg verwenden, ist aber keine Kommunikationsmöglichkeit bei vollständig ausgefallenem Internet.

