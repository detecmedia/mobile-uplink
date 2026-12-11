# Android-Steuerung mit Shizuku

**English:** [Shizuku control](shizuku-control.md)

## Warum Shizuku erforderlich ist

Moderne Android-Versionen erlauben einer normalen App nicht, WLAN oder
Tethering frei zu schalten. `WifiManager.setWifiEnabled()` ist für Apps ab
Android 10 eingeschränkt. Tethering läuft über `TetheringManager` und benötigt
privilegierte Tethering-Rechte.

RPI Uplink Switcher verwendet Shizuku deshalb als optionales Steuerungs-Backend. Ohne
Shizuku zeigt die App weiterhin Statuswerte an und kann Android-Einstellungen
öffnen.

## Was installiert werden muss

Die offizielle **Shizuku**-App muss installiert werden:

<https://shizuku.rikka.app/download/>

Auf einem nicht gerooteten Handy muss Shizuku über ADB oder Wireless-Debugging
gestartet werden. Nach einem Neustart muss Shizuku normalerweise erneut
gestartet werden.

## Ersteinrichtung

1. Shizuku installieren.
2. Über Wireless-Debugging oder vertrauenswürdiges USB-ADB starten.
3. RPI Uplink Switcher öffnen und **Shizuku verbinden / Berechtigung prüfen** wählen.
4. RPI Uplink Switcher im Shizuku-Dialog erlauben.
5. **Status testen** wählen, bevor Steuerbefehle versucht werden.

## Steuerungs-Backends

Die App unterscheidet ausdrücklich drei verschiedene Funktionen:

- **WLAN-Funk:** Das Handy verbindet sich selbst mit einem WLAN.
- **WLAN-Hotspot:** Das Handy stellt ein WLAN für andere Geräte bereit.
- **USB-Tethering:** Das Handy stellt Internet über USB bereit; der Pi sieht `usb0`.

| Funktion | Möglicher Weg | Stand |
|---|---|---|
| WLAN-Status lesen | Shizuku-Shell-Befehl | implementiert/getestet |
| WLAN schalten | `cmd wifi set-wifi-enabled` über Shizuku | experimentell |
| USB-Tethering | `svc usb setFunctions rndis,adb` über Shizuku | experimentell |
| Hotspot schalten | `TetheringManager` aus einem Shizuku-User-Service | noch zu testen |

Auf dem Referenz-Samsung gibt es keinen stabilen generischen Befehl
`cmd connectivity tether`. Befehle müssen je Android- und Hersteller-Version
getestet werden.

Beim Referenzgerät kann der USB-Befehl mit Exit 0 angenommen werden, während
das Gerät anschließend trotzdem auf `sec_charging` zurückfällt. Deshalb gilt
erst der danach gelesene USB-Zustand als Erfolg, nicht nur der Exit-Code.

## Sicherheitsregeln

- Jede Steuerung wird manuell und sichtbar in der App ausgelöst.
- USB wird erst abgeschaltet, wenn ein anderer erreichbarer Uplink geprüft ist.
- Wenn der Hotspot nicht startet, bleibt USB-Tethering unverändert.
- Der Server darf ohne authentifizierte lokale Steuerungsanfrage keine Befehle
  still ausführen.
- Shizuku mit ADB besitzt nicht automatisch Root-Rechte.

## Fehlersuche

- Kein Shizuku-Binder: Shizuku nach dem Neustart erneut starten.
- Berechtigung fehlt: RPI Uplink Switcher in Shizuku erlauben und den Statustest wiederholen.
- Lesetest funktioniert, Steuerung nicht: Android-Einstellungen oder eine
  Device-Owner/System-App-Installation verwenden.
