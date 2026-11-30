# น้องรับตังค์ — Android prototype v1.0

Cute purple/gold/pink Android notification-to-speech prototype. Rounded UI uses Android's rounded sans-serif fallback; the Mali font is the design target but could not be bundled because the build environment has no network access.

## Features
- Notification Listener Access setup shortcut
- Toggle voice alerts on/off
- Thai Text-to-Speech initialization
- Sample speech button
- Option to only speak notifications containing detected amount text
- Lightweight local notification history (up to recent entries)
- Heuristic detection of transfer/incoming-payment keywords

## Build
Open in Android Studio, sync Gradle, run on Android 8.0+.

## Notes / safety
This app parses notification text, not bank APIs, and does not verify deposits. Bank wording varies; test carefully. It stores a small local notification history in app preferences. Android Notification Access exposes notification content. Clear the history in-app when desired. Notification text can be spoofed; verify funds inside your bank app before fulfilling orders.
