# D.E.N.N.I.S.

**Dynamic Entity Networked for Navigation and Intelligent Support**

An offline-first, energy-aware personal and household companion for Android (`Kotlin 2.3`, `Jetpack Compose Material 3`, `Room`), built around the **Human-in-the-Loop Handshake** and transparent `"Why?"` explicability.

## Core Architecture (v0.1)

- **Two-Space Design (`Sanctum` & `Hearth`):**
  - **Sanctum (Sovereign Floor):** State-aware Operating Mode Router (`Mode 1: Protocol Alpha / Zero-Day`, `Mode 2: Maintenance`, `Mode 3: Architect`) with inspectable `"Why?"` rationales, weekly **Safe-to-Spend** pulse, 5-second **`CashTag`** expense logger (with one-time shock exclusion), and 1-tap **Partner Relief Brief** sharing via Android's native share sheet.
  - **Hearth (Family & Meals):** Kid-friendly **No-Battle Safe Meal Picker** (auto-filtered to 5–10 minute Zero-Day meals during Mode 1), routine checklists, zone tracking, and CSV export.
- **100% Local-First Storage:** Backed by Android `Room` (`SQLite`) with zero mandatory cloud dependencies.

## Build & Test

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```
