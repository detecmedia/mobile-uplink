# Android-Begleit-App

Die App stellt den Netzwerkstatus des Handys für den Raspberry Pi bereit und warnt vor problematischen Kombinationen. Die Begriffe bleiben getrennt:

- normales WLAN des Handys
- WLAN-Hotspot des Handys
- USB-Tethering des Handys

## Reine Statusanzeige

Der Statusdienst läuft als dauerhafte Benachrichtigung weiter, auch wenn die App nicht sichtbar im Vordergrund ist. Er liest regelmäßig USB-Tethering, WLAN-Hotspot, normales WLAN, Akku und Internetstatus und stellt die Informationen lokal für den Server bereit.

Die App schaltet keine Netzwerkfunktion selbstständig ein oder aus. Dafür müssen die Android-Benachrichtigung und der laufende Statusdienst zugelassen sein.

## Beispielansicht

Die App zeigt den Handy-Uplink und darunter den tatsächlich vom Server gemeldeten
WAN-Weg. Die Darstellung folgt automatisch dem hellen oder dunklen Android-Theme.

![Statusansicht im Dark Mode](docs/assets/status-screen-dark.png)

Die englische Oberfläche erscheint automatisch, wenn die Android-Sprache nicht
Deutsch ist:

![Status screen in English](docs/assets/status-screen-en.png)

Englische Dokumentation: [README.md](README.md)

Die USB-Erkennung verwendet zusätzlich die lesende System-Property `sys.usb.config`. Die Statusanzeige bleibt damit auch ohne besondere Zusatzdienste möglich.
