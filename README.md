# SERVD — Android App

> **The reputation layer for hospitality professionals.**  
> Waiters, bartenders, and sommeliers collect verified customer reviews via QR code — building a portable SERVD Score that follows them to any job.

---

## Screenshots

| Auth | Home | Rankings | Search | Profile |
|------|------|----------|--------|---------|
| Login / Register | Marketing landing | Live leaderboard | Filter staff | QR code + stats |

---

## Features

- **Global Leaderboard** — real-time rankings by city → country → world
- **SERVD Score** — verified rating from real customer reviews
- **Firebase Auth** — email/password login & registration
- **Offline-first** — Room SQLite cache; works with no network
- **QR Review Link** — profile screen generates your personal review QR
- **Staff Search** — filter by name, role, venue, or city
- **Animated Landing** — count-up stats, swipe carousel, scroll-triggered animations

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 2.2.10 |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation-Compose (2-level nav host) |
| Architecture | MVVM + Repository pattern + sealed UiState |
| Local DB | Room 2.7.1 (offline-first cache) |
| Networking | Retrofit 2.11 + Gson → FastAPI backend |
| Auth | Firebase Authentication (email/password) |
| Image loading | Coil (Unsplash photos) |
| QR generation | ZXing 3.5.3 |
| Splash screen | AndroidX Core-SplashScreen |
| DI | Manual (ServdApp + ServdViewModelProvider) |
| Testing | JUnit 4 + kotlinx-coroutines-test |

---

## Architecture

```
UI (Composables)
    └── ViewModel (StateFlow<UiState>)
            └── ServdRepository (interface)
                    ├── Room DAO     — local cache
                    ├── Retrofit API — remote (FastAPI)
                    └── SampleData   — offline fallback
```

- `ui/theme/Color.kt` — single source of truth for all brand colors (like CSS `:root` vars)
- `ui/components/ServdUi.kt` — reusable composables (ServdScreen, BrandCard, GoldButton…)
- `ServdApp` — application-scoped DI container
- `ServdViewModelProvider` — one factory for all ViewModels

---

## Setup

### Prerequisites
- Android Studio Hedgehog or later
- JDK 11+
- A Firebase project with **Email/Password** auth enabled

### Steps

1. **Clone**
   ```bash
   git clone https://github.com/Dishantpaudel/Servd_Android.git
   cd Servd_Android
   ```

2. **Firebase** — download `google-services.json` from your Firebase console and place it in `app/`

3. **Unsplash key** — create `local.properties` in the project root:
   ```
   unsplash.access.key=YOUR_KEY_HERE
   ```

4. **Backend** — point `RetrofitClient.BASE_URL` to your FastAPI server.  
   Default is `http://10.0.2.2:8000/api/v1/` (Android emulator → localhost).  
   Without a backend the app falls back to sample data automatically.

5. **Run** — sync Gradle and hit Run in Android Studio.

---

## Running Tests

```bash
./gradlew testDebugUnitTest
```

- `ValidatorsTest` — 6 tests covering email/password validation
- `RankingsViewModelTest` — 2 tests with a fake repository (offline-first + error state)

---

## Project Structure

```
app/src/main/java/com/example/servd/
├── data/
│   ├── local/          # Room (StaffEntity, StaffDao, ServdDatabase)
│   ├── Models.kt       # Network data classes
│   ├── ServdApi.kt     # Retrofit interface
│   ├── ServdRepository.kt
│   └── SampleData.kt   # Offline fallback roster
├── ui/
│   ├── auth/           # AuthScreen + AuthViewModel
│   ├── components/     # ServdUi.kt, QrImage.kt, UnsplashImage.kt
│   ├── navigation/     # ServdNavGraph.kt
│   ├── rankings/       # RankingsViewModel
│   ├── screens/        # Landing, Rankings, Search, Profile, StaffDetail
│   ├── staff/          # StaffViewModel
│   └── theme/          # Color.kt, Theme.kt, Type.kt
├── utils/
│   └── Validators.kt
├── MainActivity.kt
└── ServdApp.kt
```

---

## CS212 — Graded Requirements

| # | Requirement | Implementation |
|---|-------------|---------------|
| 1 | Screens & navigation | 4-tab bottom nav + auth gate + staff detail screen |
| 2 | Internet data | Retrofit → FastAPI + Unsplash API |
| 3 | Local storage | Room offline-first leaderboard cache |
| 4 | User interaction | Login/register, search, tap-to-detail, sign-out, swipe carousel |
| 5 | Architecture | MVVM + Repository interface + StateFlow + DI |
| 6 | Firebase | Email/password auth — live and verified |
| 7 | Unit tests | 8 tests — ValidatorsTest + RankingsViewModelTest |

---

## License

MIT
