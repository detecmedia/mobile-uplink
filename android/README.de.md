# Android-Begleit-App

Die App stellt den Netzwerkstatus des Handys für den Raspberry Pi bereit und warnt vor problematischen Kombinationen. Die Begriffe bleiben getrennt:

- normales WLAN des Handys
- WLAN-Hotspot des Handys
- USB-Tethering des Handys

## Automatische Sicherheitsregel

Der Statusdienst läuft als dauerhafte Benachrichtigung weiter, auch wenn die App nicht sichtbar im Vordergrund ist. Alle fünf Sekunden prüft er USB-Tethering und WLAN-Hotspot. Sobald einer dieser Uplinks aktiv ist und das normale WLAN gleichzeitig noch eingeschaltet ist, fordert die App über Shizuku das Ausschalten des normalen WLANs an.

Die App schaltet dabei weder USB-Tethering noch den Hotspot ein oder aus. Ist Shizuku nicht gestartet oder nicht autorisiert, bleibt der Zustand sichtbar; es wird keine automatische Änderung erzwungen. Dafür müssen die Android-Benachrichtigung und der laufende Statusdienst zugelassen sein.

Englische Dokumentation: [README.md](README.md)

Die USB-Erkennung verwendet zusätzlich die lesende System-Property `sys.usb.config`. Wenn Shizuku läuft, wird außerdem `svc usb getFunctions` gelesen. So bleibt die Statusanzeige auch bei gestopptem Shizuku möglich.
