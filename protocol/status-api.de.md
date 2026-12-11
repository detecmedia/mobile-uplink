# Status-API

Die Android-App meldet ihren Zustand authentifiziert und lokal an den Raspberry Pi.

Beispiel:

```json
{
  "device": "phone",
  "timestamp": "2026-12-11T00:00:00Z",
  "online": true,
  "usb_tethering": false,
  "hotspot_enabled": false,
  "wifi_enabled": false,
  "wifi_hotspot": false,
  "mobile_data": true,
  "internet_validated": true,
  "battery_percent": 68,
  "charging": true
}
```

Der Server muss einen veralteten Heartbeat eindeutig als „nicht prüfbar“ anzeigen. Authentifizierung und Replay-Schutz sind Pflichtbestandteile der produktiven Implementierung.

