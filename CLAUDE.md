# Inride Android Customer App — Project Memory

> Last updated: 2026-04-27  
> Maintained for Claude Cowork session continuity. Update this file whenever architecture or key logic changes.

---

## 1. PROJECT OVERVIEW

| Property | Value |
|---|---|
| **App** | Inride — Customer ride-hailing Android app |
| **Language** | Kotlin |
| **Min SDK** | 28 (Android 9.0) |
| **Target SDK** | 35 (Android 15) |
| **Architecture** | MVVM + Coroutines + Flow + Hilt DI |
| **UI Framework** | Hybrid: XML layouts + Jetpack Compose (ComposeView bridges) |
| **DI** | Dagger Hilt |
| **Maps** | Google Maps SDK (SupportMapFragment) |
| **Real-time** | Socket.IO WebSocket + EventBus |
| **Networking** | Retrofit 2.9 + OkHttp 4.12.0 (stable) |
| **State** | StateFlow / SharedFlow / LiveData |

---

## 2. FOLDER STRUCTURE

```
app/src/main/java/com/inride/client/
├── core/
│   ├── base/               BaseActivity, BaseViewModel, BaseResult (sealed)
│   ├── common/             MapStateListener, TouchableMapFragment, TouchableWrapper,
│   │                       Preferences, ZoomIcon
│   ├── database/           LocationModel, DatabaseAdapter, AndroidDatabaseManager (SQLite)
│   ├── di/                 NetworkModule, RepositoryModule (Hilt @Module)
│   ├── fcm/                GCMIntentService, NotificationConstant
│   ├── location/           IBaseLocationListener, SingleShotLocationProvider
│   ├── network/
│   │   ├── retrofit/       ApiClient, ApiInterface, Constants, AuthInterceptor,
│   │   │                   LocationValidationInterceptor
│   │   └── socket/         SocketManager, SocketSessionController, SocketConstant,
│   │                       CustomerRequestSocket, CustomerArrivedSocket
│   ├── receiver/           MyReceiver (connectivity/lifecycle)
│   └── util/               AppLogger, AppToast, Utils, Preferences, DateUtils, HomeUtil
│
├── data/
│   ├── cache/              ApiCacheManager (SharedPreferences TTL cache)
│   ├── remote/             ApiServiceNew, GoogleMapsApiService, OpenStreetApiService,
│   │                       PolylineApiService + response DTOs
│   └── repository/         ~25 repositories (HomeRepository, ChangeLocationRepository…)
│
├── domain/
│   └── models/             All domain models: Address, LocationModel, RegionFareModel,
│                           SettingResponse, FetchAddress, VerifyOTPResponse, RideResponse…
│
└── presentation/
    ├── home/
    │   ├── HomeActivity.kt              (5293 lines — MAIN SCREEN)
    │   ├── HomeViewModel.kt             (Hilt-injected, Flow-based)
    │   └── helper/                      (25+ helper classes — see §6)
    ├── arriving/                        ArrivingDriverActivity
    ├── lookingfordriver/                LookingForDriverActivity
    ├── placepicker/                     PlacePickerActivity
    ├── changelocation/                  ChangeDropLocationActivity
    ├── savedlocation/                   SavedLocationActivity
    ├── auth/                            SplashScreenActivity, ChooseLoginActivity,
    │                                    LoginMobileActivity, OTPConfirmActivity
    ├── wallet/                          WalletBalanceActivity
    ├── ridehistory/                     RideHistoryActivity
    ├── schedule/                        ScheduleRideActivity
    ├── supportchat/                     SupportChatActivity
    ├── ticket/                          TicketActivity
    ├── rating/                          RatingActivity
    ├── components/                      Reusable Compose components (PoppinsButton, etc.)
    └── theme/                           InRideTheme.kt
```

---

## 3. GOOGLE MAPS ARCHITECTURE

### Files
| File | Role |
|---|---|
| `presentation/home/helper/MapHelper.kt` | Map init, camera, polyline, marker ops, reverse geocode |
| `presentation/home/helper/MarkerHelper.kt` | Marker add/remove/update, bitmap generation + caching |
| `presentation/home/helper/AddCustomerHelper.kt` | Source/destination customer markers |
| `presentation/home/helper/ArriveHelper.kt` | Arrived/schedule marker bitmaps + caching |
| `core/common/TouchableMapFragment.kt` | SupportMapFragment wrapper — detects user touch |
| `core/common/TouchableWrapper.kt` | FrameLayout intercepting touch/release |
| `core/common/MapStateListener.kt` | Debounced camera settle/unsettled callbacks (500ms Timer) |
| `core/common/ZoomIcon.kt` | Loads driver icon via Glide at zoom-appropriate size |
| `domain/models/driveNearby/MapUtils.kt` | `getCarBitmap()` — decode + scale car icon (result cached) |

### Map Initialization Sequence (HomeActivity)
```
onCreate()
  └─ initializeMapEarlyIfNeeded()       [guarded by isMapInitRequested flag]
       ├─ prewarmMapRenderer()           MapsInitializer.initialize(LATEST)
       ├─ mapFragment.getMapAsync(this)  async request
       ├─ startMapPlaceholderZoomOut()   shows static placeholder image
       └─ [200ms Handler] callFetchAddress()

onMapReady(GoogleMap)
  ├─ mapHelper.onMapReady(p0)
  │    ├─ setPadding (42% screenHeight)
  │    ├─ setMapStyle(loadRawResourceStyle(R.raw.map_style))
  │    ├─ moveCamera(zoom=16)                                   ← instant, no duration
  │    ├─ [500ms Handler] updateTabAddress()
  │    └─ MapStateListener setup + camera listeners
  ├─ fadeOutMapPlaceholderSafe()                                ← respects 1000ms min display
  └─ setOnMapLoadedCallback → callGetSetting() + callApiWhereToNearMe()
```

### Placeholder System
- `@id/mapPlaceholder` — ImageView with `@drawable/map` (static screenshot)
- Shown immediately on activity start (no animation — just visible)
- `PLACEHOLDER_MIN_DISPLAY_MS = 1000L` — always visible for at least 1 second
- Hidden via `fadeOutMapPlaceholderSafe()` called from `onMapReady` (not `onMapLoadedCallback`)
- Fade-out: 120ms alpha animation
- Same system applied in `ArrvingDriverActivity`

### Key Timing Constants
| Constant | Value | Location |
|---|---|---|
| Camera move (initial) | instant (moveCamera) | MapHelper.onMapReady |
| Camera animation (with polyline) | 800ms | MapHelper.setupGoogleMap |
| Placeholder min display | 1000ms | HomeActivity.PLACEHOLDER_MIN_DISPLAY_MS |
| updateTabAddress delay | 500ms | MapHelper.onMapReady |
| fetchAddress delay | 200ms | HomeActivity.onCreate |
| Reverse geocode debounce (camera idle) | 150ms | MapHelper setOnCameraIdleListener |
| Reverse geocode cooldown | 60,000ms | LocationDataHelper |
| Reverse geocode distance threshold | 200m | LocationDataHelper |
| Marker watcher coroutine interval | 3,000ms | HomeActivity.markerWatcherJob |
| MapStateListener settle time | 500ms | MapStateListener (Timer) |

---

## 4. LOCATION FLOW

### Sources
1. **FusedLocationProviderClient** — used in HomeActivity for current location (high accuracy)
2. **ForegroundLocationService** — continuous tracking, 50m min distance, posts `EventCurrentLocation` via EventBus
3. **LocationHelper** — `LocationManager` with GPS_PROVIDER + NETWORK_PROVIDER, 30s/20m filters
4. **SingleShotLocationProvider** — one-time GPS fix

### Flow
```
ForegroundLocationService
  └─ EventBus.post(EventCurrentLocation)
       └─ HomeActivity.onEvent(EventCurrentLocation)
            └─ LocationDataHelper.onLocationChanged(location)
                 ├─ Updates currentLatitude/currentLongitude
                 ├─ Saves to Preferences (KEY_LATITUDE, KEY_LONGITUDE)
                 ├─ If drift > 200m AND cooldown > 60s → filterReverseGeoCodeData()
                 └─ Clears markersCurrentLocation
```

### Reverse Geocoding Chain
`filterReverseGeoCodeData()` → tries in order:
1. Cached address (`Preferences.KEY_CURRENT_LOCATION`) — skip if fresh
2. **OpenStreetGeoCodeHelper** (Nominatim API)
3. Fallback to **Google Geocode API** if OSM fails

After success: `searchHelper.refreshCurrentLocationCache()` is called to update the in-memory search cache.

---

## 5. STATE MANAGEMENT

### HomeViewModel Flows
```kotlin
_fetchAddressState: MutableSharedFlow<BaseResult<FetchAddress>>
_homeTabListState:  MutableSharedFlow<BaseResult<HomeTabListModel>>
_settingsState:     MutableSharedFlow<BaseResult<SettingResponse>>
_regionFareState:   MutableSharedFlow<BaseResult<RegionFareModel>>
```

### Loading Strategy
- `fetchAddressAndTabsParallel()` — `async`/`await` parallel coroutines for address + tabs
- `prefetchBackgroundData()` — non-blocking settings/wallet/region preload
- ViewModelScope ensures cleanup on Activity destroy

### Compose UI State
| State | Purpose |
|---|---|
| `WhereToUiState` | Pickup/dropoff card |
| `PlacePickerState` | "Set on map" overlay visibility |
| `PromoCodeSheetState` | Promo bottom sheet |
| `PaymentUiState` | Payment method display |
| `InAppPopupUiState` | Promotional banners |

---

## 6. HOME ACTIVITY HELPER CLASSES

| Helper | Responsibility |
|---|---|
| `MapHelper` | Map init, camera, polylines, reverse geocode, marker ops |
| `MarkerHelper` | Marker lifecycle, bitmap generation + caching, driver marker updates |
| `AddCustomerHelper` | Source/destination markers with ETA text |
| `ArriveHelper` | Arrived/schedule bitmap markers + bitmap/descriptor caching |
| `LocationDataHelper` | Location change handler, reverse geocode triggers |
| `PermissionHelper` | Runtime location permission requests |
| `ApiHelper` | All API calls (settings, region fare, addresses, ride) |
| `BottomSheetHelper` | BottomSheetBehavior configuration & callbacks |
| `DriverHelper` | Driver ETA updates, driver list management |
| `SearchAutocompleteHelper` | Places autocomplete suggestions |
| `SearchHelper` | Search bar state and results; in-memory location cache |
| `WhereToHelper` | Pickup/drop source & destination coordination |
| `VehicleSelectionHelper` | Vehicle/region selection logic |
| `RideStatusHelper` | Active ride state transitions |
| `ScheduleHelper` | Scheduled ride logic |
| `CancelRideHelper` | Cancel flow |
| `PromoHelper` | Promo code application |
| `TabHelper` | Home tabs (Activity/More) |
| `SideDrawerHelper` | Navigation drawer |
| `NotificationHelper` | In-app notification display |
| `NoRegionDriverHelper` | "No drivers available" state |
| `UserDataHelper` | Profile & session data |
| `SocialHelper` | Social share / referral |
| `AnnimationHelper` | Marker animation (bus location update) |
| `MarkeetingHelper` | Marketing banners / in-app popups |
| `BackButtonHelper` | Back press behaviour (500ms debounce guard) |
| `OpenStreetGeoCodeHelper` | OSM Nominatim reverse geocode |

---

## 7. API ARCHITECTURE

### Retrofit Instances
| Instance | Base URL | Purpose |
|---|---|---|
| `ApiServiceNew` | Dynamic (Firebase Remote Config) | Main backend |
| `GoogleMapsApiService` | `https://maps.googleapis.com/` | Places autocomplete, geocoding |
| `OpenStreetApiService` | `https://nominatim.openstreetmap.org/` | Reverse geocoding fallback |
| `PolylineApiService` | `https://routing.openstreetmap.de/` (configurable) | Route polylines |

### OkHttp Client Config
- Connection pool: 10 connections, 5-min keepalive
- Read timeout: 15s, Connect timeout: 10s
- Interceptors: AuthInterceptor, LocationValidationInterceptor, Dynamic base URL,
  Logging (DEBUG), CurlInterceptor (DEBUG)

### Key API Endpoints
| Method | Endpoint | When Called |
|---|---|---|
| POST | `/v8/general/operater-settings` | `callGetSetting()` — after map tiles load |
| POST | `/v8/general/region-fare` | `callApiWhereToNearMe()` — after map tiles load |
| POST | `/v8/general/fetch-user-address` | `callFetchAddress()` — 200ms after onCreate |
| POST | `/v8/general/city-address` | Autocomplete search |
| POST | `/v8/general/request-ride` | Ride booking |
| GET | `maps/api/place/autocomplete/json` | Search suggestions |
| GET | `maps/api/geocode/json` | Reverse geocoding fallback |
| GET | `/nominatim/v1/reverse` | OSM reverse geocoding |

### Caching (ApiCacheManager — SharedPreferences TTL)
| Key | TTL |
|---|---|
| `cache_operator_settings` | 24h |
| `cache_city_address` | 6h |
| `cache_settings` | 1h |
| `prefetch_address` | 5 min |

---

## 8. SOCKET / REAL-TIME

- **Library:** Socket.IO client (Java)
- **Manager:** `SocketManager.kt` — singleton connection lifecycle
- **Session:** `SocketSessionController.kt`
- **Events via EventBus:**
  - `SocketConnectionStatusEvent` — connect/disconnect
  - `CustomerArrivedSocket` — driver arrival
  - `CustomerRequestSocket` — chat messages
  - `EventCurrentLocation` — location updates from ForegroundLocationService
- **Key Socket events:** `get_driver_eta_response`, `chat_list`, `socket_welcome`

---

## 9. PERMISSIONS

```xml
ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, ACCESS_BACKGROUND_LOCATION
INTERNET, CAMERA, RECORD_AUDIO
WRITE_EXTERNAL_STORAGE, READ_CONTACTS
WAKE_LOCK, POST_NOTIFICATIONS
```

- Runtime permission flow: `PermissionHelper.kt` + `LocationPermissionActivity.kt`
- Uses `ActivityResultContracts` (modern API)

---

## 10. BITMAP / MARKER GENERATION

All marker bitmap creation runs on the main thread (View inflate/measure/draw cannot move to background in Android). Repeat-generation cost is eliminated via in-memory caches.

| Method | Location | Cache |
|---|---|---|
| `createStoreMarker()` | MarkerHelper | `storeMarkerCache` — keyed by ETA string (e.g. "5") |
| `getArriveTextBitmapSvg()` | ArriveHelper | `arriveTextBitmapCache` — keyed by "text:fontSize" |
| `getScheduleDateTextBitmapSvg()` | ArriveHelper | `scheduleTextBitmapCache` — keyed by "text:fontSize" |
| `bitmapDescriptorFromVector()` | ArriveHelper | `vectorDescriptorCache` — keyed by resId |
| `getCarBitmap()` / `getCarDescriptor()` | MapUtils | `cachedDescriptor` — singleton per process |

`ZoomIcon.loadIconWithSize/Category()` uses **Glide** (async) to load driver vehicle icons from URL — already non-blocking.

Cache lifecycle: `MarkerHelper.clearCaches()` (which delegates to `ArriveHelper.clearCaches()`) is called from `HomeActivity.onDestroy()`.

---

## 11. NAVIGATION

| Screen | Class | Entry Point |
|---|---|---|
| Splash | SplashScreenActivity | App launch |
| Home | HomeActivity | After login / splash |
| Search pickup | EditLocationSearchPickupPlaceActivity | From home search bar |
| Place picker (map) | PlacePickerActivity | "Set on map" button |
| Change drop | ChangeDropLocationActivity | Modify destination |
| Saved locations | SavedLocationActivity | From search |
| Looking for driver | LookingForDriverActivity | After booking |
| Driver arriving | ArrivingDriverActivity | Driver accepted |
| Ride history | RideHistoryActivity | Side menu |
| Wallet | WalletBalanceActivity | Tab / side menu |
| Support chat | SupportChatActivity | During ride |
| Schedule ride | ScheduleRideActivity | Schedule button |
| Rating | RatingActivity | After ride completes |

---

## 12. KEY DEPENDENCIES

```
google-maps: play-services-maps, play-services-location:21.0.1, maps-utils:3.4.0, places:3.0.0
retrofit: 2.9.0, okhttp: 4.12.0 (stable), gson: 2.9.0
coroutines: 1.7.3
hilt: android + ksp
compose-bom: 2024.10.01
socket.io-client-java: 2.1.2
eventbus: 3.2.0
glide: 4.14.2 (View-based image loading — driver icons, profile images)
coil-compose: 2.5.0 (Compose image loading — PicassoImage composable uses AsyncImage internally)
lottie: 6.0.0
shimmer: 0.5.0
firebase-bom: 33.0.0 (messaging, crashlytics, analytics, perf, firestore, config)
navigation-ktx: 2.5.3
```

**Removed:** Picasso — all image loading uses Glide (Views) or Coil (Compose).

**Pending upgrades (deferred):**
- `navigation-ktx` 2.5.3 → 2.8.x
- `firebase-bom` 33.0.0 → latest
- `compose-bom` 2024.10.01 → latest stable
- Glide `annotationProcessor` → `ksp`

---

## 13. KNOWN ISSUES LOG

### [2026-04-26] Google Map slow to load
- **Root cause:** `animateCamera` in `onMapReady` delayed `onMapLoadedCallback`; `setMapStyle()` blocked main thread; two API calls competed with tile network; all marker bitmaps created synchronously on main thread.
- **Key files:** `MapHelper.kt`, `HomeActivity.kt`
- **Status:** Fixed — `moveCamera` (instant), API calls deferred to `onMapLoadedCallback`, async style load, typeface cache, car bitmap cache, debounce increase.

### [2026-04-26] Double back-tap on vehicle list opens side menu
- **Root cause:** First back tap dismissed vehicle list and returned false. Second tap (~100ms later) found list GONE, fell into DrawerLayout `super.onBackPressed()`, opening the side drawer.
- **Key file:** `BackButtonHelper.kt`
- **Fix:** 500ms debounce guard (`lastBackPressMs` + `BACK_DEBOUNCE_MS`) at top of `handleBackPressedWithResult()`. Also added `suppressHamburgerTapFor(600)` to block hamburger taps for 600ms after back press.
- **Status:** Fixed.

### [2026-04-26/27] Full performance audit — all tasks complete

| # | Task | File(s) | Status |
|---|---|---|---|
| 1 | AppLogger — BuildConfig.DEBUG guard; release errors routed to Crashlytics | `AppLogger.kt` | ✅ Done |
| 2 | Remove StrictMode.permitAll() | `HomeActivity.kt` | ✅ Done |
| 3 | Guard timerDriver with cancel-first | `ArrvingDriverActivity.kt` | ✅ Done |
| 4 | Replace saveSync()/.commit() with save()/.apply() post-login | `SplashScreenActivity.kt` | ✅ Done |
| 5 | Remove debug "BEEANIIIII" log | `ArrvingDriverActivity.kt` | ✅ Done |
| 6 | Cache Preferences.get() in SearchHelper — in-memory location cache | `SearchHelper.kt`, `ApiHelper.kt` | ✅ Done |
| 7 | Replace markerWatcherRunnable Handler with lifecycleScope coroutine | `HomeActivity.kt` | ✅ Done |
| 8 | Move EventBus from onStart/onStop to onCreate/onDestroy | `HomeActivity.kt` | ✅ Done |
| 9 | OkHttp alpha → stable 4.12.0; remove Picasso & duplicate deps | `build.gradle` | ✅ Done |
| 10 | Migrate all image loading from Picasso → Glide (Views) + Coil (Compose) | `ListItemComposables.kt`, `ArrvingDriverActivity.kt`, `HomeUtil.kt`, `SelectorBitmapLoader.kt` | ✅ Done |
| 11 | Cancel Handler chains in onDestroy | `ArrvingDriverActivity.kt` | ✅ Done |
| 12 | Map placeholder — 1000ms min display, triggered from onMapReady (not onMapLoadedCallback) | `HomeActivity.kt`, `ArrvingDriverActivity.kt` | ✅ Done |
| 13 | Marker bitmap caching — eliminate repeat layout inflate/draw on every watcher tick | `MarkerHelper.kt`, `ArriveHelper.kt`, `HomeActivity.kt` | ✅ Done |

### [2026-04-27] Autocomplete fires for "Current Location" source + tabs shimmer on sheet close

**Bug 1 — Autocomplete fires in EditLocationSearchPickupPlaceActivity**
- **Root cause:** `handleSearchQuery()` in `EditLocationSearchPickupPlaceActivity` only guards `query.length <= 3`. No check for "Current Location" placeholder text. Adding a space to "Current Location " (17 chars) bypassed the length guard and fired the Google Places Autocomplete API.
- **Key file:** `EditLocationSearchPickupPlaceActivity.kt`
- **Fix:** Added `isCurrentLocationText()` equivalent guard for `sourceType == "source"`: trimmed query is matched against `getString(R.string.current_location)` and `Preferences.KEY_CURRENT_LOCATION` (resolved GPS address). On match → `clearResults()` + `showSearchResults = false`, no API call.
- **Status:** Fixed.

**Bug 2 — Home tabs show shimmer after closing the search sheet**
- **Root cause (primary):** `SearchHelper.handleSourceTextChanged()` and `handleDestinationTextChanged()` both set `isLoading = hasMinChars` unconditionally. So typing "Current Location" (16 chars ≥ 3) set `isLoading = true` even though `isCurrentLocationText()` prevented the API call. When the user closed the search sheet, `onBackClick` did NOT reset `isLoading`, leaving the tab content area with shimmer indefinitely.
- **Key files:** `SearchHelper.kt`, `HomeActivity.kt`
- **Fix (SearchHelper):** Changed `isLoading = hasMinChars` → `isLoading = willSearch` where `willSearch = hasMinChars && !isCurrentLocationText(text)`. `isLoading` is now only `true` when autocomplete actually fires. Same fix applied to `handleDestinationTextChanged`.
- **Fix (HomeActivity onBackClick):** Added `isLoading = false`, `isStartSearchActive = false`, `isStartSearchInProgress = false`, `isDestinationSearchActive = false`, `isDestinationSearchInProgress = false` to the `whereToState.copy(...)` call in `onBackClick`. Also calls `refreshWhereToTabs()` after copy to guarantee tab content is shown.
- **Status:** Fixed.

### [2026-04-27] Cache get-ride-reason API response on Rating screen

- **Problem:** `/engagement/get-ride-reason` (~786ms) was called on every `RatingScreenActivity` open, even though the reason categories almost never change.
- **Key files:** `RatingRepository.kt`, `RatingViewModel.kt`, `ApiCacheManager.kt`, `RepositoryModule.kt`
- **Fix:** Two-level cache added to `RatingRepository`:
  - **L1 (memory, companion object):** Instant. Survives within the same process session. Same locale check.
  - **L2 (disk, SharedPreferences via `ApiCacheManager`):** 24h TTL. Survives app restarts. Locale-aware (`cache_ride_reasons_locale` key invalidates when language changes).
  - On warm cache: `BaseResult.Success` is returned immediately — no network call, no shimmer flash.
  - On stale cache (>12h): data shown instantly, silent background refresh fires afterward.
  - On cold cache: shows shimmer (`BaseResult.Loading`), fetches from network, saves to both caches.
- **DI:** `RepositoryModule.provideRatingRepository` updated to inject `@ApplicationContext Context`.
- **Cache invalidation:** `ApiCacheManager.invalidateAll()` clears ride reasons cache (called on logout/language change).
- **Status:** Done.

### [2026-04-27] Immediate navigation on "Done" in Rating screen

- **Problem:** Tapping "Done" blocked the user for ~786ms waiting for `rate_the_driver` API before navigating to HomeActivity.
- **Key files:** `RatingScreenActivity.kt`, `RatingViewModel.kt`
- **Fix:**
  - Added `submitRatingFireAndForget(params)` and `updatePolyLineFireAndForget(params)` to `RatingViewModel` using `GlobalScope.launch(Dispatchers.IO)`. GlobalScope is used intentionally so the API call outlives `viewModelScope` (which is cancelled after the Activity's `onDestroy()`).
  - Refactored `RatingScreenActivity.submitRating()`: prefs are cleared, both APIs are fired via the fire-and-forget methods, then the Activity immediately calls `startActivity(HomeActivity)` + `finish()`. The user is on HomeActivity in ~0ms.
  - Removed `_isSubmitting` Compose state and the loading spinner from the "Done" button (no longer needed — navigation is instant).
  - Removed `observeRatingState()` entirely (lifecycle-aware observer would never fire after `finish()` anyway).
  - Renamed `handlePolyLineUpdate()` → `firePolyLineUpdateAsync()` to reflect the new async behaviour.
- **Status:** Done.

### Pending / Deferred
- `getArriveTextBitmap()` caching (older Canvas-only method — verify if still called before fixing)
- Dependency upgrades: navigation-ktx, Firebase BOM, Compose BOM, Glide annotationProcessor → ksp
