# Raspberry-Pi-Server

Dieser Teil enthält die generische Server-Seite:

- Erkennung der Internetwege und Routenpriorität
- USB-Tethering über `usb0`
- Handy-Hotspot über `wlan0`
- Weboberfläche für Status und Diagnose
- Kommunikation mit der Android-App

USB-Tethering und WLAN-Hotspot werden manuell aktiviert. Wenn einer aktiv ist,
bevorzugt der Raspberry Pi den Handy-Uplink automatisch; der Speedport bleibt
als Rückfallroute erhalten.

## Zielreihenfolge

1. USB-Tethering (`usb0`, Metrik 50)
2. WLAN-Hotspot (`wlan0`, Metrik 100)
3. Speedport/DSL (`eth0.10`, Metrik 200)

## Installation

Die ausführliche [Installations- und Netzwerkdokumentation](deploy/web/README.de.md) beschreibt die Weboberfläche mit PHP-FPM/Nginx, den eingeschränkten Befehls-Wrapper und die Netzwerkvorlagen unter `deploy/network/`.

Keine Live-Konfiguration aus einer privaten Installation kopieren. Mit den
Beispielen beginnen, Platzhalter ersetzen, Routenmetriken prüfen und die
Webseite nur im vertrauenswürdigen LAN oder VPN erreichbar machen.

Die öffentliche Konfiguration verwendet Platzhalter. Private Zugangsdaten und lokale Netzwerkinformationen werden nicht committed.

