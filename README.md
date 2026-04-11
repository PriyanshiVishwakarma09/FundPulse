# 📈 FundPulse — Mutual Fund Discovery & Tracking App

A production-grade Android application built with **Kotlin + Jetpack Compose** for discovering, analyzing, and tracking Mutual Funds. Built as an internship assignment demonstrating clean architecture, modern Android development practices, and polished UI/UX.

---

## 📸 Screenshots


| Explore | Fund Detail | Watchlist | Search |
|---------|------------|-----------|--------|
| <img src="ExploreScreen.png" width="220" alt="Explore"/> | <img src="StatsScreen.png" width="220" alt="Fund Detail"/> | <img src="WatchList.png" width="220" alt="Watchlist"/> | <img src="Screenshot 2026-04-11 163115.png" width="220" alt="Search"/> |

---

## 🏗️ Architecture

### Pattern: **MVVM + Clean Architecture**

```
app/
├── data/
│   ├── local/
│   │   ├── dao/          # Room DAOs (WatchlistDao, ExploreCacheDao)
│   │   ├── entities/     # Room entities
│   │   └── MFDatabase.kt # Room database
│   ├── remote/
│   │   ├── api/          # Retrofit API service
│   │   └── dto/          # Data Transfer Objects
│   └── repository/       # Repository implementations
├── di/                   # Hilt dependency injection modules
├── domain/
│   ├── model/            # Domain models (pure Kotlin)
│   ├── repository/       # Repository interfaces
│   └── usecase/          # (Ready for use cases)
└── presentation/
    ├── common/
    │   ├── components/   # Reusable Composables
    │   └── theme/        # Material3 Theme, Colors, Typography
    ├── explore/          # Explore screen + ViewModel
    ├── funddetail/       # Fund detail + chart screen
    ├── search/           # Search screen with debounce
    ├── viewall/          # Infinite scroll list screen
    ├── watchlist/        # Watchlist management screens + BottomSheet
    └── navigation/       # NavGraph (type-safe navigation)
```

### Data Flow
```
UI (Composable) → ViewModel → Repository Interface → 
  ├── Remote: Retrofit API (mfapi.in)
  └── Local:  Room Database (cache + watchlists)
```

---

## 🛠️ Tech Stack & Libraries

| Category | Library | Purpose |
|----------|---------|---------|
| **UI** | Jetpack Compose + Material3 | Declarative, modern UI |
| **DI** | Hilt (Dagger) | Dependency injection |
| **Networking** | Retrofit 2 + OkHttp | REST API calls |
| **Local DB** | Room | Watchlist persistence + explore cache |
| **Navigation** | Navigation Compose | Type-safe screen routing |
| **Image Loading** | Coil | Async image loading |
| **Charts** | Canvas API (custom) | NAV history line chart |
| **Animations** | Compose Animation + Lottie | Transitions & loading states |
| **Concurrency** | Kotlin Coroutines + Flow | Async operations & reactivity |
| **Splash** | SplashScreen API | Modern splash screen |

---

## ✨ Key Features

### 1. Explore Screen
- **4 categories**: Index Funds, Bluechip Funds, Tax Saver (ELSS), Large Cap
- **2×2 grid cards** per category with live NAV display
- Shimmer loading skeleton for all categories
- Pull-to-refresh support
- Clickable search bar navigation

### 2. Fund Detail Screen
- Hero section with fund metadata (AMC, type, category, NAV)
- **Custom Canvas line chart** — samples large datasets (years of daily data → ~200 points) for smooth rendering
- **Period selector**: 1M, 3M, 6M, 1Y, 3Y, ALL
- Dynamic bookmark icon — filled/outlined based on watchlist state (via Room Flow)
- Fund info details card

### 3. Watchlist (Portfolio Management)
- **Folder-based organization** — create/delete custom watchlists
- Empty state illustration for no watchlists AND empty folders
- Swipe-friendly delete with confirmation dialog
- Per-fund watchlist membership tracked via Room

### 4. Add to Watchlist Bottom Sheet
- Select/deselect **multiple existing folders** via checkboxes
- Inline **"Create New Watchlist"** input field
- Saves all changes atomically

### 5. View All Screen
- **Infinite scroll** — loads 20 items, auto-fetches more when near end
- Efficient LazyColumn rendering
- Loading indicator at bottom during pagination

### 6. Search
- **300ms debounce** — avoids excessive API calls
- Animated state transitions: Idle → Loading → Results/Empty/Error
- Real-time result count display

---

## 📦 Data Strategy

### API
Base URL: `https://api.mfapi.in/`
- `GET /mf/search?q={query}` — Search funds
- `GET /mf/{scheme_code}` — Fund details + full NAV history

### Caching (Explore Screen)
- Successful API responses are cached in Room (`explore_cache` table)
- **30-minute TTL** — fresh data served if cache is young
- **Stale-while-error** — if API fails, stale cache is served (offline support)

### Persistence (Watchlists)
- Watchlists and their funds stored in Room with **foreign key CASCADE** on delete
- Unique index on `(watchlistId, schemeCode)` prevents duplicates
- All watchlist state exposed as **Kotlin Flow** for reactive UI

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android device/emulator with API 26+

### Setup
```bash
git clone https://github.com/YOUR_USERNAME/mf-explorer.git
cd mf-explorer
```

Open in Android Studio → Let Gradle sync → Run on device/emulator.

**No API keys required** — uses the free, open [MFAPI](https://www.mfapi.in/).

### Build APK
```bash
./gradlew assembleDebug
# APK at: app/build/outputs/apk/debug/app-debug.apk
```

---

## 🎨 Design System

- **Dark theme**: Deep navy (`#0A0E1A`) base with emerald (`#00C896`) accent
- **Light theme**: Clean white/blue with primary blue (`#0066FF`)
- Custom gradient mesh headers, shimmer loading, animated transitions
- Material3 dynamic color support
- All components follow 8dp spacing grid

---

## 🌟 Brownie Point Features

| Feature | Status |
|---------|--------|
| Jetpack Compose (declarative UI) | ✅ |
| Search debouncing (300ms) | ✅ |
| Light / Dark theme support | ✅ |
| Chart performance optimization | ✅ (data sampling) |
| Shimmer loading states | ✅ |
| Empty states with illustrations | ✅ |
| Offline support via cache | ✅ |
| Smooth navigation animations | ✅ |

---

## 🧪 Testing

```bash
./gradlew test                  # Unit tests
./gradlew connectedAndroidTest  # Instrumented tests
```

Repository layer is structured for easy MockK/JUnit testing of business logic.

---

## 📁 Project Stats

| Metric | Value |
|--------|-------|
| Architecture | MVVM + Clean |
| Screens | 6 |
| Composables | 20+ |
| DI Modules | 3 |
| Room tables | 3 |

---

## 👤 Author
Priyanshi Vishwakarma
---
Data powered by [MFAPI.in](https://www.mfapi.in/) — free, open mutual fund API for India.
