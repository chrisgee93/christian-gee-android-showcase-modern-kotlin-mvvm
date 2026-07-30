# Christian Gee Android Showcase: Modern Kotlin MVVM

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-API%2029%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack%20Compose](https://img.shields.io/badge/Jetpack%20Compose-2026.06.01-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM-0A66C2)](https://developer.android.com/topic/architecture)
[![Android CI](https://github.com/chrisgee93/christian-gee-android-showcase-modern-kotlin-mvvm/actions/workflows/android-ci.yml/badge.svg)](https://github.com/chrisgee93/christian-gee-android-showcase-modern-kotlin-mvvm/actions/workflows/android-ci.yml)

A modern Android showcase app demonstrating product browsing, product details, offline caching, and a state-driven login flow with persisted session management.

## What this project demonstrates

- **Modern Android stack**: Kotlin 2.4.10, AGP 9.3.1, Jetpack Compose (BOM 2026.06.01)
- **Clean architecture style**: presentation, domain, and data separation with use cases
- **MVVM + state-first UI**: screen behavior driven by immutable `UiState`
- **Coroutines + Flow**: async operations, debounce search, and reactive state updates
- **Paging 3**: incremental product loading with debounced query-driven paging
- **Offline-first paging cache**: `RemoteMediator` + Room-backed Paging source for resilient loading
- **Navigation patterns**: login -> products -> product details
- **Session flow**: login, auto-login on relaunch, and logout with confirmation dialog
- **Motion design**: route transitions, list entrance animations, microinteractions, and details screen staggered reveals
- **CI workflow**: automated lint, unit tests, and debug build via GitHub Actions

## Feature summary

### Login and session

- Inline validation for username/email and password
- Auth state machine: `Idle`, `Loading`, `Success`, `Error`
- Login button enabled only when form is valid
- Encrypted persisted session with `EncryptedSharedPreferences`
- Auto-login when a prior session exists
- Logout confirmation: **"Are you sure you want to log out?"**

Demo credentials:

- Username/Email: `chris@example.com`
- Password: `Password123!`

### Products list

- Search with debounce
- Paging 3 product feed (`limit/skip`) with append loading state
- Room-backed default feed caching via `RemoteMediator` for improved offline resilience
- Grid/list layout toggle
- Pull-to-refresh
- Offline banner when cached data is being shown

### Product details

- Tapping a product opens a dedicated details screen
- Displays richer API fields from DummyJSON (description, price, rating, stock, brand, category, discount, image)

### Motion and interaction polish

- Route transitions between login, products, and product details
- Product card entrance animations on first load/filter result changes
- Press microinteractions on cards and top action buttons
- Product details hero image enter/parallax and staggered content reveal

### Accessibility

- Semantic heading on products title for better screen reader structure
- Explicit content descriptions for key actions (logout, layout toggle)
- Live region announcements for offline/error messaging
- Accessible loading descriptions for initial and append paging states
- Product cards expose button role and descriptive click labels

## Screenshots

<img src="Screenshots/Login.png" alt="Login" width="360" />
<img src="Screenshots/Products%20Grid.png" alt="Products Grid" width="360" />
<img src="Screenshots/Products%20List.png" alt="Products List" width="360" />
<img src="Screenshots/Products%20Filter.png" alt="Products Filter" width="360" />
<img src="Screenshots/Product%20Details.png" alt="Product Details" width="360" />

## Data flow

1. `ProductsViewModel` debounces search query updates and exposes a paged flow.
2. For the default feed, `Pager` uses a Room `PagingSource` plus `ProductRemoteMediator` to sync DummyJSON (`https://dummyjson.com/products`) into local cache.
3. For search queries, paging requests use DummyJSON search endpoint (`https://dummyjson.com/products/search`).
4. Paging data is mapped into domain models and rendered via `LazyPagingItems`.
5. UI reacts to paging load states for initial loading, append loading, errors, and retry.
6. Product details are fetched via `GET /products/{id}` for the selected item.
7. Login/logout updates encrypted session state, which drives startup navigation behavior.

## Coroutines usage in this project

- ViewModels use `viewModelScope.launch` for async work (login, logout, loading products/details)
- Search uses `Flow` with `debounce` + `distinctUntilChanged` for responsive filtering
- Repository/local data logic uses suspend functions and coroutine dispatching for network/database operations
- Unit tests use `kotlinx-coroutines-test` to validate async state transitions deterministically

## Libraries and tools used

- **UI**: Jetpack Compose, Material 3
- **DI**: Hilt
- **Networking**: Retrofit + Gson
- **Pagination**: AndroidX Paging 3 (runtime + compose)
- **Images**: Coil 3
- **Persistence**: Room (runtime, ktx, paging)
- **Security**: AndroidX Security Crypto
- **Concurrency**: Kotlin Coroutines + Flow
- **Testing**: JUnit4, MockK, Compose UI test APIs

## Running the project

### Prerequisites

- Android Studio (latest stable)
- JDK 17
- Android SDK 36 installed
- Emulator/device running Android 10+ (API 29+)

1. Open the project in Android Studio.
2. Sync Gradle.
3. Run on an emulator/device with internet access.

Useful commands:

- `.\gradlew.bat assembleDebug`
- `.\gradlew.bat testDebugUnitTest`

## CI workflow (GitHub Actions)

Workflow file: `.github/workflows/android-ci.yml`

- Triggers on pull requests to `master`
- Triggers on pushes to `master` and `feature/**`
- Runs:
  - `lintDebug`
  - `testDebugUnitTest`
  - `assembleDebug`

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
