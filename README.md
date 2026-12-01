# Glide Driver · UI/UX Preview

Native Android UI prototype built with Kotlin and Jetpack Compose. All displayed driver, schedule, employee, trip and fare details come from the isolated local fixture at `app/src/main/java/com/glide/driver/preview/DemoPreviewData.kt`. The prototype does not send data to Glide services or represent Neon records.

The UI uses Nunito Sans from Google Fonts through Compose's downloadable font support, with the Android sans-serif fallback. The map panel embeds Leaflet 1.9.4 and OpenStreetMap tiles with visible attribution. Map tiles and the font require a network connection on the preview device.

## Preview

For a quick, tap-through preview of the whole driver journey, open [`preview/index.html`](preview/index.html) in a desktop browser. It includes the onboarding, login, trip lifecycle, summary and main tabs. Google Fonts and Leaflet map tiles need an internet connection. This browser preview is separate from the Android app source.

Open this repository in Android Studio with JDK 17 and Android SDK Platform 35 installed. Sync Gradle and run the `app` configuration on an emulator or Android device. The launch screen is Home. Use **Preview booking** to walk through the local trip flow. In Profile, use **Preview login flow** to open login, OTP and face verification designs.

This environment has no detected Java, Gradle or Android SDK tools, so the app could not be built or launched here. No APK or device screenshots were generated.

## Screen navigation map

```text
Home ── Preview booking ── Booking request ── Trip details
 │                                      └── Accept / Reject
 ├── Trips ── Trip details                   │
 ├── Schedule                                 ▼
 ├── Earnings                         Navigate to pickup
 ├── Profile ── Login ── OTP ── Face          │
 │       ├── Notifications                    ▼
 │       └── Safety center              Arrived at pickup
 │                                               │
 └──────────────────────────────────── Employee boarding
                                                 │
                                          Active trip map
                                                 │
                                           Employee drop
                                                 │
                                          End trip confirm
                                                 │
                                            Trip summary
```

Bottom navigation remains available on Home, Trips, Schedule, Earnings and Profile. Flow screens use a back affordance and hide the bottom bar to preserve focus.

## Local interactions

- Duty toggle with confirmation.
- Preview booking request with accept and reject.
- Booking announcement replay through Android Text-to-Speech and a local voice preference.
- Trip details, pickup map design preview, arrival, boarding, active trip, drop-off, end confirmation and trip summary.
- Login, six-digit OTP and face-verification design screens. These are UI-only and do not authenticate or use the camera.
- Trip category filters, schedule timeline, earnings period selector and chart, profile preference, notification and safety screens.
- SOS confirmation is visual only and does not contact emergency services.

## Design boundaries

The Leaflet map uses preview coordinates and a straight illustrative path. It is not GPS, road-snapped routing, ETA or live navigation. Sample amounts and employee information are labeled as preview content. Backend repositories remain separate and no API, authentication, push, database or production tracking integration was added in this phase.
