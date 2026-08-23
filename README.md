# ControlHub

**Remote Desktop · Terminal Access · Server Monitoring** — all in one Android app.

ControlHub is a production-ready Android application that combines essential system administration tools into a single, modern interface. Manage your servers, connect via RDP/SSH, browse files over SFTP, monitor server health, and integrate with Tailscale — all from your phone or tablet.

---

## Features

| Category | Capabilities |
|----------|-------------|
| **Remote Desktop** | RDP connections with native FreeRDP rendering, landscape mode, touch gestures |
| **Terminal Access** | Full SSH terminal emulator with syntax highlighting, tabbed sessions, search |
| **File Management** | SFTP file browser with upload/download, drag-and-drop, transfer queue |
| **Server Monitoring** | Real-time CPU, memory, disk, network charts with configurable alerts |
| **Tailscale** | Native integration for mesh VPN peer discovery and connection |
| **Local Network** | mDNS/Zeroconf device discovery, Wake-on-LAN support |
| **Security** | Biometric lock, Android Keystore encryption, encrypted credential vault |

---

## Tech Stack

- **Kotlin 2.0** with Jetpack Compose (Material 3)
- **Hilt** for dependency injection
- **Room** for local persistence
- **Apache MINA SSHD** for SSH/SFTP
- **FreeRDP** for RDP rendering
- **Retrofit + OkHttp** for REST APIs
- **Ktor** for WebSocket monitoring streams
- **Coroutines + Flow** for async operations

---

## Project Structure

```
ControlHub/
├── .github/
│   ├── workflows/
│   │   ├── build-apk.yml          # Main CI/CD pipeline
│   │   ├── nightly-build.yml      # Nightly debug builds
│   │   └── dependency-update.yml  # Weekly dependency scan
│   └── dependabot.yml
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/controlhub/app/
│   │   │   │   ├── ControlHubApplication.kt
│   │   │   │   ├── HiltTestRunner.kt
│   │   │   │   ├── core/
│   │   │   │   │   ├── crypto/        # Encryption & credential vault
│   │   │   │   │   ├── di/            # Hilt modules
│   │   │   │   │   ├── protocol/      # SSH/RDP/SFTP protocol handlers
│   │   │   │   │   └── util/          # Extensions & helpers
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/         # Room database & DAOs
│   │   │   │   │   ├── model/         # Data classes & entities
│   │   │   │   │   ├── remote/        # API clients
│   │   │   │   │   └── repository/    # Data repositories
│   │   │   │   ├── service/           # Foreground services
│   │   │   │   ├── receiver/          # Broadcast receivers
│   │   │   │   ├── ui/                # Compose UI screens
│   │   │   │   │   ├── dashboard/
│   │   │   │   │   ├── connections/
│   │   │   │   │   ├── terminal/
│   │   │   │   │   ├── remote/
│   │   │   │   │   ├── files/
│   │   │   │   │   ├── monitoring/
│   │   │   │   │   ├── settings/
│   │   │   │   │   └── components/    # Shared UI components
│   │   │   │   └── viewmodel/         # ViewModels
│   │   │   └── res/
│   │   ├── test/                      # Unit tests
│   │   └── androidTest/               # Instrumented tests
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradlew
```

---

## Build & CI/CD

### GitHub Actions Workflows

| Workflow | Trigger | Purpose |
|----------|---------|--------|
| **build-apk.yml** | Push, PR, tags, manual | Full pipeline: lint → test → build → sign → release |
| **nightly-build.yml** | Daily 02:00 UTC | Debug APK + smoke tests on develop |
| **dependency-update.yml** | Weekly Monday | Scan for outdated/vulnerable deps |

### Required Secrets

Configure these in **Settings → Secrets and variables → Actions**:

| Secret | Description |
|--------|-------------|
| `KEYSTORE_BASE64` | Base64-encoded release keystore (.jks) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias inside the keystore |
| `KEY_PASSWORD` | Key password |
| `GOOGLE_SERVICES_JSON` | (Optional) Base64-encoded google-services.json |
| `SENTRY_AUTH_TOKEN` | (Optional) Sentry token for crash reporting |

### Local Build

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires signing config)
./gradlew assembleRelease \
  -PsigningKeystorePath=/path/to/keystore.jks \
  -PsigningKeystorePassword=*** \
  -PsigningKeyAlias=controlhub \
  -PsigningKeyPassword=***

# Run tests
./gradlew test

# Generate coverage report
./gradlew jacocoTestReport
```

---

## Minimum Requirements

- **Android 8.0** (API 26) minimum
- **Android 14** (API 34) target
- **JDK 17** for building

---

## License

Proprietary — All rights reserved.
