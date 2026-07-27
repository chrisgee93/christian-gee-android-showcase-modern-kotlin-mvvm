# Christian Gee Android Showcase: Modern Kotlin MVVM

A modern Android showcase app demonstrating product browsing, product details, offline caching, and a state-driven login flow with persisted session management.

## What this project demonstrates

- **Modern Android stack**: Kotlin 2.4.10, AGP 9.3.1, Jetpack Compose (BOM 2026.06.01)
- **Clean architecture style**: presentation, domain, and data separation with use cases
- **MVVM + state-first UI**: screen behavior driven by immutable `UiState`
- **Coroutines + Flow**: async operations, debounce search, and reactive state updates
- **Offline-first behavior**: network-first product loading with Room cache fallback
- **Navigation patterns**: login -> products -> product details
- **Session flow**: login, auto-login on relaunch, and logout with confirmation dialog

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
- Grid/list layout toggle
- Pull-to-refresh
- Offline banner when cached data is being shown

### Product details

- Tapping a product opens a dedicated details screen
- Displays richer API fields from DummyJSON (description, price, rating, stock, brand, category, discount, image)

## Screenshots

![Login](Screenshots/Login.png)
![Products Grid](Screenshots/Products%20Grid.png)
![Products List](Screenshots/Products%20List.png)
![Products Filter](Screenshots/Products%20Filter.png)
![Product Details](Screenshots/Product%20Details.png)

## Data flow

1. App fetches product list from `https://dummyjson.com/products`.
2. On success, products are mapped to domain models and saved to Room.
3. On network failure, cached products are loaded from Room.
4. Product details are fetched via `GET /products/{id}` for the selected item.
5. Login/logout updates encrypted session state, which drives startup navigation behavior.

## Coroutines usage in this project

- ViewModels use `viewModelScope.launch` for async work (login, logout, loading products/details)
- Search uses `Flow` with `debounce` + `distinctUntilChanged` for responsive filtering
- Repository/local data logic uses suspend functions and coroutine dispatching for network/database operations
- Unit tests use `kotlinx-coroutines-test` to validate async state transitions deterministically

## Libraries and tools used

- **UI**: Jetpack Compose, Material 3
- **DI**: Hilt
- **Networking**: Retrofit + Gson
- **Images**: Coil 3
- **Persistence**: Room
- **Security**: AndroidX Security Crypto
- **Concurrency**: Kotlin Coroutines + Flow
- **Testing**: JUnit4, MockK, Compose UI test APIs

## Running the project

1. Open the project in Android Studio.
2. Sync Gradle.
3. Run on an emulator/device with internet access.

Useful commands:

- `.\gradlew.bat assembleDebug`
- `.\gradlew.bat testDebugUnitTest`
