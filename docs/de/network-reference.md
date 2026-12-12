# Netzwerk-Referenz

Die erste Referenzinstallation ist ein Raspberry Pi mit drei möglichen Internetwegen:

1. DSL über eine getaggte Ethernet-/VLAN-Verbindung
2. USB-Tethering eines Android-Handys
3. WLAN-Verbindung zum Hotspot des Handys

Der Benutzer aktiviert USB-Tethering oder den Handy-Hotspot manuell. Der Raspberry Pi erkennt die resultierende Schnittstelle und wählt die aktive Standardroute anhand der Metrik. Ein Neustart des Servers ist dafür nicht erforderlich.

## Öffentliche Zielkonfiguration

| Rolle | Schnittstelle | Aktivierung | Zielmetrik |
|---|---|---|---:|
| USB-Tethering | `usb0` | manuell am Handy, DHCP am Pi | 50 |
| WLAN-Hotspot | `wlan0` | manuell am Handy und Server | 100 |
| DSL/Ethernet | `eth0.10` | automatisch | 200 |

Die Live-Referenz kann davon abweichen. Öffentliche Vorlagen enthalten keine privaten IP-Adressen, WLAN-Schlüssel oder Gerätekennungen.

## Stabiler interner DNS

Pi-hole ist ein interner Dienst im LAN/VLAN 20. Seine Adresse bleibt fest,
auch wenn sich der WAN-Uplink ändert. Uplinks, DHCP-Client und Docker müssen
dieselbe feste Pi-hole-Adresse verwenden. Ein vom Handy gelieferter DNS-Server
darf nicht zum globalen Resolver werden: Sonst kann ein alter USB-DNS beim
Rückwechsel zu DSL erhalten bleiben und lokale Dienste wie MQTT scheinbar
unterbrechen.

