# Status API

**Documentation:** [Deutsch / German](status-api.de.md)

The server and Android app need an authenticated, local-first status protocol.

Initial status fields:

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

The real deployment must add authentication, replay protection and a clearly visible stale-status timeout.

