# Development workflow

## Grundregel

Änderungen werden zuerst in einem kurzen Feature-Branch umgesetzt, geprüft und
anschließend nach `main` gemergt. Nach dem erfolgreichen Merge wird der
temporäre Branch lokal und remote gelöscht. `main` ist der dauerhaft relevante
Stand des Projekts.

## Dokumentationspflicht

Jede funktionale Änderung wird im selben Commit oder im zugehörigen Merge-
Commit nachvollziehbar dokumentiert. Das betrifft insbesondere:

- Änderungen an Routing, Metriken und automatischen Netzwerk-Hooks
- Änderungen an der Android-App und ihren Berechtigungen
- neue HTTP-Endpunkte und deren Live-Antworten
- manuelle Deploy-Schritte und bekannte Einschränkungen

Live-Änderungen werden zusätzlich mit einer Sicherung der vorherigen Datei und
einem kurzen Hinweis in der Commit-Nachricht durchgeführt.

## Aktueller Netzwerkstand

`eth0.10` ist der persistente Speedport-Uplink mit Metrik 200. `usb0` wird per
DHCP erkannt und erhält über den DHCP-Hook eine Default-Route mit Metrik 50.
Damit wird USB bei aktiver Verbindung bevorzugt, während der Speedport als
Rückfallroute erhalten bleibt. `wlan0` ist ein manueller Hotspot-Uplink.

## Android-Status

Die App stellt im laufenden Foreground-Service lokal bereit:

```text
http://<handy-gateway>:8787/status
```

Die Antwort enthält den aktuellen WLAN-, Internet- und Transportstatus als
JSON. Der Server fragt diesen Endpunkt nur ab, wenn der jeweilige Uplink
erreichbar ist; die App muss den Server nicht dauerhaft aktiv kontaktieren.

## Build und Deploy

Der Debug-Build wird aus `android/` mit JDK 17 erstellt:

```text
./gradlew assembleDebug
```

Ein Deploy auf ein per USB an `server.lan` angeschlossenes Gerät erfolgt nur
bewusst und wird anschließend per ADB-Start und Statusprüfung verifiziert.
