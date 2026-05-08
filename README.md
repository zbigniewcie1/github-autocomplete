# GitHub Autocomplete

Type-ahead search across GitHub users and repositories. One Compose Multiplatform codebase, ships to Android and iOS.

## A note on stack choice

The role is for native mobile development. The challenge brief allowed iOS+Swift or Android+Kotlin, so I went with Kotlin Multiplatform + Compose Multiplatform - it lets one project demo on both platforms without doubling the work. The architecture is conventional native (MVI + clean layers + Koin DI), so if a project requires a fully native split (Kotlin/Android + Swift/iOS), the domain, data, and ViewModel layers port over with minimal change and the UI is rewritten per platform. KMP here is the delivery vehicle, not the point.

## How it works

- 300 ms debounce, `flatMapLatest` to cancel in-flight requests on new input.
- Minimum 3 characters before a request fires.
- Users and repositories fetched in parallel (`coroutineScope { async }`), merged, sorted alphabetically by login/name (case-insensitive `sortKey`), capped at 50.
- Distinct UI states: typing hint (< 3 chars), loading, results list, empty (≥ 3 chars, zero matches), error. Errors split into `Network`, `RateLimit` (HTTP 403), and `Unknown`, each with a retry button.

## Architecture

- `domain/` - models, repository interface, use cases. No framework imports.
- `data/` - DTOs, mappers, Ktor-backed repository implementation.
- `network/` - `GitHubApiClient` (Ktor). Engine is `expect`/`actual`: OkHttp on Android, Darwin on iOS.
- `ui/` - Compose screens, MVI (`SearchState`, `SearchIntent`, `SearchEffect`), Koin-resolved ViewModels.
- `designSystem/` - shared theme + reusable components.
- `navigation/` - Compose Navigation 2.8+ with type-safe `@Serializable` routes.

## Reusability

`SearchPanel` (`ui/screens/search/SearchScreen.kt`) is a Composable that takes one callback - `onResultClick: (SearchResult) -> Unit` - and resolves its own `SearchViewModel` via Koin. The host owns what happens on selection. In this app it navigates to a detail screen; drop the same panel into another screen with a different callback and you get clipboard, share, analytics, etc., for free. The host needs Koin initialized (the demo does that in `KoinInitializer`), which is the only setup cost.

## Tests

Unit tests in `commonTest` (~68 test functions, 11 files). The pieces worth pointing at:

- `SearchViewModelTest` - virtual time + `StandardTestDispatcher`. Verifies the 300 ms debounce boundary (299 ms doesn't fire, 301 ms does), `flatMapLatest` cancellation on rapid input, the 3-char minimum, and error/retry transitions.
- `GitHubSearchRepositoryImplTest` - `ktor-client-mock` `MockEngine` for 200/403/500. Confirms parallel fetch, error mapping, and partial-failure behavior.
- `SearchGitHubUseCaseTest` - alphabetical sort and the 50-result cap (75 → 50).

Run: `./gradlew :composeApp:testDebugUnitTest` (Android + common), `./gradlew :composeApp:iosSimulatorArm64Test` (iOS sim).

## Run

- Android: `./gradlew :composeApp:installDebug`.
- iOS: open `iosApp/iosApp.xcodeproj` in Xcode, pick a simulator, Run.

## Tech

Kotlin 2.2.21, Compose Multiplatform 1.9.1, Ktor 3.3.1 (OkHttp + Darwin), Koin 4.1.1, kotlinx.coroutines 1.10.2, Coil 3, Detekt + Spotless. JDK 22.

## Out of scope

- No auth - unauthenticated GitHub Search API (~10 req/min). The 300 ms debounce keeps real usage well under the limit; 403 surfaces as `SearchError.RateLimit`.
- No persistence, no pagination beyond the merged-and-capped first 50, English only, dark theme only.
