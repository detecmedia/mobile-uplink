# Development workflow

## Rule

Changes are developed in a short-lived feature branch, verified, and merged
into `main`. After a successful merge, the temporary branch is deleted locally
and remotely. `main` is the permanent project state.

## Documentation requirement

Every functional change is documented in the same commit or its merge commit,
especially:

- routing, metrics, and automatic network hooks
- Android app and permission changes
- new HTTP endpoints and live responses
- deployment steps and known limitations

Live changes also keep a backup of the previous file and explain the change in
the commit message.

## Current network state

`eth0.10` is the persistent Speedport uplink with metric 200. `usb0` is
configured by DHCP and receives a metric-50 default route from the DHCP hook.
USB therefore wins while available, while Speedport remains the fallback.
`wlan0` is a manually enabled phone-hotspot uplink.

## Android status

While its foreground service is running, the app provides:

```text
http://<phone-gateway>:8787/status
```

The endpoint returns the current Wi-Fi, internet, and transport state as JSON.
The server polls it only when the uplink is reachable; the app does not need to
push data continuously.

## Build and deployment

Build the debug APK from `android/` with JDK 17:

```text
./gradlew assembleDebug
```

Deployment to a device connected by USB to `server.lan` is intentional and is
followed by an ADB launch and status verification.
