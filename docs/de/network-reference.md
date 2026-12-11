# Netzwerk-Referenz

Die erste Referenzinstallation ist ein Raspberry Pi mit drei möglichen Internetwegen:

1. DSL über eine getaggte Ethernet-/VLAN-Verbindung
2. USB-Tethering eines Android-Handys
3. WLAN-Verbindung zum Hotspot des Handys

Der Benutzer aktiviert USB-Tethering oder den Handy-Hotspot manuell. Der Raspberry Pi erkennt die resultierende Schnittstelle und wählt die aktive Standardroute anhand der Metrik. Ein Neustart des Servers ist dafür nicht erforderlich.

## Öffentliche Zielkonfiguration

| Rolle | Schnittstelle | Aktivierung | Zielmetrik |
|---|---|---|---:|
| DSL/Ethernet | `eth0.10` | automatisch | 50 |
| USB-Tethering | `usb0` | manuell am Handy | 100 |
| WLAN-Hotspot | `wlan0` | manuell am Handy und Server | 150 |

Die Live-Referenz kann davon abweichen. Öffentliche Vorlagen enthalten keine privaten IP-Adressen, WLAN-Schlüssel oder Gerätekennungen.

