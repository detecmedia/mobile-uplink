# Raspberry-Pi-Server

Dieser Teil enthält die generische Server-Seite:

- Erkennung der Internetwege und Routenpriorität
- USB-Tethering über `usb0`
- Handy-Hotspot über `wlan0`
- Weboberfläche für Status und Diagnose
- Kommunikation mit der Android-App

DSL/Ethernet bleibt der Standard. USB-Tethering und WLAN-Hotspot werden manuell aktiviert; die automatische Umschaltung erfolgt auf dem Raspberry Pi über die Routenmetriken.

Die öffentliche Konfiguration verwendet Platzhalter. Private Zugangsdaten und lokale Netzwerkinformationen werden nicht committed.

