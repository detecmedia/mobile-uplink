# Einsteiger-Anleitung für ein Raspberry-Pi-Failover-Netzwerk

**English:** [Getting started](getting-started.md)

Diese Anleitung richtet sich an Nutzer, die sorgfältig Schritt für Schritt
arbeiten können, aber nicht täglich Linux-Netzwerke administrieren.

![Topologie RPI Uplink Switcher](assets/network-topology.svg)

## Was das Projekt macht

Der Raspberry Pi bleibt das Gateway des Heimnetzes. Wird USB-Tethering am Handy
eingeschaltet, erkennt der Pi `usb0` und bevorzugt diese Verbindung. Der
WLAN-Hotspot ist der zweite, manuell einschaltbare Handy-Uplink. Der Speedport
bleibt als Rückfallroute vorhanden.

Ein Neustart beim Wechsel der Verbindung ist nicht erforderlich.

## IPv6 im internen Netz

Die Umschaltung betrifft zunächst IPv4. Prüfe deshalb, ob Router
Router Advertisements oder globale IPv6-Adressen weiterhin direkt an die
Clients verteilen. Wenn IPv6 nicht vollständig über den Raspberry Pi geplant
ist, muss es im Netz hinter dem Pi deaktiviert oder mit einer passenden
Firewall-Regel ausgeschlossen werden. Sonst kann ein Client trotz korrekter
IPv4-Route einen anderen Internetweg verwenden.

## Hardware und Kabel

- Raspberry Pi mit Ethernet und unterstütztem Linux
- Speedport/Router mit freiem LAN-Anschluss
- Managed Switch nur bei benötigter VLAN-Trennung
- Android-Handy und USB-Kabel für Tethering
- zweiter Computer für die Ersteinrichtung

## Switch- und VLAN-Beispiel

![Switch-VLAN-Port-Zuordnung](assets/switch-vlan-port-map.svg)

Die Grafik ist ein Beispiel und keine allgemeingültige Switch-Konfiguration.
VLAN-ID, Tagged-/Untagged-Modus und Portnummern müssen zum eigenen Switch
passen. Ein häufiger Fehler ist, beide Seiten untagged zu konfigurieren oder
einen Port zu taggen, den der Speedport nicht versteht.

## Erste Prüfungen

Auf dem Pi ausführen und die Ausgabe bei Problemen aufbewahren:

```sh
ip -br address
ip route
ping -c 3 192.168.2.1
```

Zu sehen sein müssen die LAN-Adresse des Pi und bei aktivem USB-Tethering eine
Adresse auf `usb0`. Private Beispieladressen niemals ungeprüft übernehmen.

## USB-Tethering testen

1. USB-Tethering am Handy einschalten.
2. Warten, bis `usb0` erscheint.
3. `ip -4 address show usb0` prüfen.
4. `ip route get 1.1.1.1` prüfen.

Die ausgewählte Route muss auf `usb0` zeigen. Falls nicht, DHCP-Lease und den
USB-Routen-Hook unter `server/deploy/network/` prüfen.

## Webstatus und Handy-App

Die App stellt während ihres Foreground-Dienstes lokal bereit:

```text
http://<handy-gateway>:8787/status
```

Der Server fragt diesen Endpunkt nur ab, wenn die Handy-Verbindung erreichbar
ist. Die App muss den Status nicht dauerhaft hochladen. Vor einer Öffnung über
das LAN hinaus muss der Endpunkt geschützt werden.

Für die optionale Handy-Steuerung zuerst [Android-Steuerung mit Shizuku](shizuku-control.de.md)
lesen, bevor experimentelle Befehle aktiviert werden.

## Wenn es nicht funktioniert

- Kein `usb0`: Kabel, USB-Tethering und Android-Status/Benachrichtigung prüfen.
- `usb0` hat eine Adresse, aber keine Defaultroute: DHCP-Lease und Metrik
  prüfen; nicht immer wieder neu starten.
- VLAN fehlt: prüfen, ob das Switch-Profil persistent ist und Autoconnect aktiv
  ist.
- Webseite meldet offline: Interface-Namen in der Webseiten-Konfiguration mit
  `ip -br address` vergleichen.
