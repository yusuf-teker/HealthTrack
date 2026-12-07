# HealthTrack Architecture & Code Map

This document is a quick guide to navigating, understanding, and debugging the HealthTrack Kotlin Multiplatform codebase.

## Module Overview

- **`:core`** — Pure multiplatform business logic, data models, local database, domain preference stores, HTTP client, and sync/analytics engines (shared by Android, iOS, Web, and JVM tests).
- **`:app:shared`** — Compose Multiplatform UI, MVI ViewModels, DI wiring, theme, reusable UI components, and platform bridges (`androidMain`, `iosMain`, `jsMain`, `wasmJsMain`).
- **`:app:androidApp`** — Android application entry point (`MainActivity`, `HealthTrackApplication`, GMS/HMS push services).
- **`:app:iosApp`** — iOS SwiftUI entry point & WidgetKit extension.
- **`:app:webApp`** — Web entry point.

---

## Where Does Everything Live?

### 1. Local Preferences & Session Storage (`:core`)
Previously everything lived inside `TokenStorage`. It is now cleanly split by domain (while keeping 100% of underlying `Settings` keys unchanged for seamless upgrades):

| Store | Package | Responsibility |
| --- | --- | --- |
| `TokenStorage` | `core.network` | Auth tokens (`accessToken`, `refreshToken`), active session (`sessionFlow`), guest/login/logout transitions, premium entitlement, FCM token, sync cursor |
| `UserProfilePreferences` | `core.preferences` | Weight, target weight, height, age, gender, fitness goal, WhatsApp report settings, custom Gemini API key |
| `ReminderPreferences` | `core.preferences` | Weight/workout/food reminder schedules, anti-spam backoff counters, daily caps, permission prompt cooldown |
| `PopupPreferences` | `core.preferences` | Onboarding & coachmark flags, daily recap / weekly summary / widget promo gates, dismissed tip banners |
| `DeviceSyncPreferences` | `core.preferences` | Health Connect / Apple Health / Huawei sync state, timestamps, 14-day sleep cache |
| `NutritionPreferences` | `core.preferences` | Hidden frequent foods, excluded & favorite ingredients, weekly meal planner quota, Rest Mode config |
| `SocialPreferences` | `core.preferences` | Friends count, pending push queue, unread badge, friend baselines, muted workout friends, challenge nudge cooldowns |

All preference stores are registered as shared Koin singletons in `CoreModule.kt` and also accessible via `tokenStorage.profile`, `tokenStorage.reminders`, `tokenStorage.popups`, `tokenStorage.deviceSync`, `tokenStorage.nutrition`, and `tokenStorage.social`.

### 2. Local Database & Networking (`:core`)
- `core/database/HealthDatabase.kt` — Offline-first SSOT backed by SQLite (`SqliteHealthRecordStore`) on Android/iOS/JVM and `Settings` on Web.
- `core/network/HealthApiClient.kt` — Ktor HTTP client grouped by domain (Auth, AI & Barcode, Sync, Subscriptions, Social, Huawei, Challenges).
- `core/network/HealthApiDtos.kt` — Request/response DTOs and `AiQuotaExceededException`.
- `core/network/ApiErrorHandling.kt` — Actionable localized HTTP error formatting.
- `core/sync/` — Sync & domain engines (`SyncEngine`, `DeviceHealthSyncManager`, `GamificationManager`, `FriendActivityMonitor`, `ChallengeRepository`, `DailyMealPlanEngine`, `WeeklyMealPlanGenerator`, `WorkoutProgramGenerator`, `WidgetSnapshotBuilder`, `DailyRecapBuilder`, `WeeklySummaryBuilder`).

### 3. App Shell & Navigation (`:app:shared`)
The top-level app shell is split into small, focused files:
- `App.kt` — Entry point (`App()`), `HealthTab`, root screen router, and `MainDashboardShell`.
- `app/AppNavigationState.kt` — Single state holder for all full-screen modals, popups, and deep-link handoffs.
- `app/AppTopBar.kt` — Brand mark `"H"`, Planora `"P"` switcher, streak pill, Analytics, Leaderboard, and Profile buttons.
- `app/AppBottomBar.kt` — IME-aware 4-tab bottom navigation bar.
- `app/AppSideEffects.kt` — Reminder sync, FCM registration, friend polling, BLE scale listener, lifecycle `ON_RESUME`/`ON_PAUSE`, widget & Huawei deep links, and popup evaluation.
- `app/AppGlobalOverlays.kt` — Force update dialog, friend banner, BLE scale popup & banner, motivational toast, confetti overlay, daily/weekly recaps, widget promo & quick-log sheet.

### 4. Feature Modules (`:app:shared/feature/<name>/presentation/`)
Each feature follows strict MVI separation:
- `<Feature>Mvi.kt` — Immutable `State`, `Intent`, and one-off `Effect`.
- `<Feature>ViewModel.kt` — Business logic and reactive database/preference observation.
- `<Feature>ScreenRoot.kt` — Koin ViewModel injection + lifecycle state collection + effect handling.
- `<Feature>Screen.kt` — Pure, stateless Compose UI.
- `<Feature>Previews.kt` — Light/Dark and multi-state Compose Previews.

### 5. Dependency Injection
- `core/di/CoreModule.kt` — All `:core` singletons with explicit named constructor arguments.
- `app/shared/di/AppModule.kt` — All feature `ViewModel`s with explicit named constructor arguments.

---

## Quick Verification Commands

```bash
# Core multiplatform unit tests (JVM)
./gradlew :core:jvmTest

# Shared module Android host unit tests
./gradlew :app:shared:testAndroidHostTest

# Compile Android GMS & HMS debug builds
./gradlew :app:androidApp:compileGmsDebugKotlin :app:androidApp:compileHmsDebugKotlin
```
