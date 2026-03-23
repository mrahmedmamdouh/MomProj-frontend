# LiveKit Streaming Module — Setup Guide

## Overview

MomCare uses **LiveKit** (Apache 2.0) for in-app live video group therapy sessions.
No external meeting links needed — doctors start sessions and moms join directly in the app.

## Architecture

```
┌─────────────────────────────────────────────┐
│  LiveKit Server (Docker, port 7880)         │
│  WebRTC SFU — routes video/audio streams    │
└──────────────┬──────────────────────────────┘
               │ WebSocket + WebRTC
    ┌──────────┴──────────┐
    │                     │
┌───┴───┐           ┌────┴────┐
│Doctor │           │  Moms   │
│(host) │           │(1-7)    │
│Android│           │Android  │
│  iOS  │           │  iOS    │
└───┬───┘           └────┬────┘
    │                     │
    └──────────┬──────────┘
               │ REST API (JWT tokens)
┌──────────────┴──────────────────────────────┐
│  Ktor Backend (port 8080)                   │
│  StreamingService — generates LiveKit JWTs  │
│  POST /api/streaming/start/{sessionId}      │
│  POST /api/streaming/join/{sessionId}       │
│  POST /api/streaming/end/{sessionId}        │
│  GET  /api/streaming/room/{sessionId}       │
└─────────────────────────────────────────────┘
```

## 1. Backend — Already Integrated

StreamingService generates LiveKit-compatible JWT access tokens using the existing
Auth0 java-jwt library. No new backend dependencies needed.

Environment variables (set in docker-compose.yml):
```
LIVEKIT_API_KEY=devkey
LIVEKIT_API_SECRET=aGVsbG93b3JsZGhlbGxvd29ybGRoZWxsb3dvcmxk
LIVEKIT_URL=ws://livekit:7880
LIVEKIT_HTTP_URL=http://livekit:7880
```

## 2. Docker — LiveKit Server

Already added to docker-compose.yml. Start with:
```bash
docker-compose up -d
```

LiveKit server runs on:
- Port 7880: WebSocket signaling
- Port 7881: TCP media
- Port 7882: UDP media

## 3. Android — LiveKit SDK

Add to `composeApp/build.gradle.kts`:

```kotlin
dependencies {
    // LiveKit Android SDK (Apache 2.0)
    implementation("io.livekit:livekit-android:2.23.5")
    // Optional: CameraX support
    implementation("io.livekit:livekit-android-camerax:2.23.5")
}
```

Add to `settings.gradle.kts` repositories:
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Add to `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
```

## 4. iOS — LiveKit Swift SDK

Add to `Podfile` or Swift Package Manager:
```ruby
# Podfile
pod 'LiveKit', '~> 2.0'
```

Or via SPM:
```
https://github.com/livekit/client-sdk-swift.git
```

Add to `Info.plist`:
```xml
<key>NSCameraUsageDescription</key>
<string>MomCare needs camera access for live group therapy sessions</string>
<key>NSMicrophoneUsageDescription</key>
<string>MomCare needs microphone access for live group therapy sessions</string>
```

## 5. Flow

### Doctor starts a live session:
1. Doctor taps "Start Live" on a session card
2. App calls `POST /api/streaming/start/{sessionId}`
3. Backend validates doctor owns the session, sets status to IN_PROGRESS
4. Backend generates LiveKit JWT with host permissions
5. App connects to LiveKit using the token
6. Doctor sees pre-call screen → video grid → controls

### Mom joins a live session:
1. Mom sees "Join Live" on a session card (only when status = IN_PROGRESS)
2. App calls `POST /api/streaming/join/{sessionId}`
3. Backend validates mom has a CONFIRMED booking
4. Backend generates LiveKit JWT with participant permissions
5. App connects to LiveKit using the token
6. Mom sees video grid with doctor + other moms

### Doctor ends the session:
1. Doctor taps "End Session"
2. App calls `POST /api/streaming/end/{sessionId}`
3. App disconnects from LiveKit
4. Doctor is taken to attendance screen to mark ATTENDED/NO_SHOW
5. Completing attendance auto-increments each mom's session count

## 6. Security

- Room names are prefixed with `momcare_session_` + session ID
- Tokens are short-lived (6 hours)
- Doctor gets host token (canPublish + canSubscribe + canPublishData)
- Mom gets participant token (canPublish + canSubscribe)
- Only confirmed bookings can join
- Only the session's doctor can start/end

## 7. Production Deployment

For production, replace the dev LiveKit server with:

Option A: **LiveKit Cloud** (free tier: 5,000 min/month)
- Sign up at https://cloud.livekit.io
- Update LIVEKIT_API_KEY, LIVEKIT_API_SECRET, LIVEKIT_URL

Option B: **Self-hosted LiveKit**
- Deploy via Kubernetes (Helm chart available)
- Configure TURN servers for NAT traversal
- Set up TLS certificates

## 8. File Inventory

### Backend (2 new files):
- `service/streaming/LiveKitConfig.kt` — Configuration
- `service/streaming/StreamingService.kt` — Token generation + room management
- `routes/streaming/StreamingRoutes.kt` — 4 REST endpoints

### Frontend Shared (4 new files):
- `streaming/data/models/StreamingModels.kt` — Token + room info models
- `streaming/data/datasources/remote/StreamingDataSource.kt` — Ktor HTTP calls
- `streaming/presentation/StreamingContract.kt` — MVI state machine + ViewModel
- `streaming/di/StreamingModules.kt` — Koin DI

### Frontend Android (1 new file):
- `streaming/LiveSessionScreen.kt` — Full video UI (pre-call, in-call grid, controls, post-call)
