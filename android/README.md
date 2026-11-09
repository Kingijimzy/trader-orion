# Orion Trading Intelligence — Android Foundation

Kotlin + Jetpack Compose mobile/tablet UI foundation for Orion. Orion Chat is the default entry point; supporting spaces are accessible from the hamburger drawer and tablet rail.

## Included
- Chat-first black/grey interface with a custom animated orb and responsive composer.
- Mobile drawer navigation and wider-tablet navigation rail.
- Trading Desk, Strategy Studio, Options Lab, Orion Wallet, Research & Signals, and Settings & Risk screens.
- Shared data cards, rows, charts, custom Canvas icons, animated transitions, and reduced-motion-aware page changes.
- Explicit demo/sample labeling; no network or trading integration.
- Wallet caution dialog: key handling is not implemented and must remain device-side in a production design.
- GitHub Actions workflow builds debug APK and runs local unit-test task; APK is uploaded as an artifact.

## Build
Requires Android SDK, JDK 17, and Gradle 8.9-compatible environment.

```sh
gradle --no-daemon :app:assembleDebug
```

Open this directory in Android Studio for SDK setup and deployment. CI workflow: `.github/workflows/android.yml`; it builds the debug APK, runs tests, and archives the APK. The emulator UI tests require an Android runner/emulator and may need a dedicated matrix/runner setup if GitHub-hosted runner support is unavailable.

## Prototype status and limitations
This is a UI foundation, not a complete trading product. Market figures and performance are fabricated. No Bybit API, Python backend, database, chat model, wallet generation, signing, exchange orders or blockchain calls exist. The wallet screen must not be used to store real funds. Prior to real integrations, design and independently review the security model, credentials handling, risk limits and transaction signing UX.

## Responsive targets
Phone-first Compose layout; screens adapt using width classes, with navigation rail on wider tablet layouts and scrollable page content on both form factors.
