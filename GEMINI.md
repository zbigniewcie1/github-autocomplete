# GEMINI.md

Project-specific context for Gemini (Code Assist, CLI). Mirrors the role of `CLAUDE.md` in the sibling Tubro project.

## Project overview

GitHub user + repository autocomplete component shipped to Android and iOS from a single Compose Multiplatform codebase. Single Gradle module (`composeApp`). Built as a code-challenge artifact demonstrating senior-level KMP architectural patterns.

## Tech stack

| Layer | Tool | Version |
|---|---|---|
| Language | Kotlin | 2.2.21 |
| UI | Compose Multiplatform | 1.9.1 |
| Networking | Ktor (content-negotiation, kotlinx-serialization, logging) | 3.3.1 |
| DI | Koin (core, compose, viewmodel) | 4.1.1 |
| Navigation | androidx.navigation:navigation-compose (KMP) | 2.9.1 |
| Image loading | Coil 3 (multiplatform + Ktor3 fetcher) | 3.0.4 |
| Async | kotlinx.coroutines + Flow | 1.10.2 |
| Test | kotlin-test, kotlinx-coroutines-test, Turbine, ktor-client-mock | matched |
| Quality | Detekt 1.23.8, Spotless 8.0.0 + ktlint 1.3.1 | |
| JDK | required | 22 |
| Android | compileSdk 36, targetSdk 35, minSdk 26 | |

## Architecture

- **Clean architecture** — strict `domain` / `data` / `presentation` / `ui` packages. Domain has zero framework deps; data depends on domain; presentation depends on domain; UI depends on presentation.
- **MVI** — `AutocompleteState` (immutable data class with computed properties), `AutocompleteIntent` (sealed user actions), `AutocompleteEffect` (sealed one-shot side effects). ViewModel exposes `StateFlow<State>` + `Flow<Effect>` (Channel-backed).
- **Repository pattern** — `GitHubSearchRepository` interface in domain, Ktor-backed impl in data with `expect/actual` engine factory (OkHttp Android / Darwin iOS).
- **Compose Navigation 2.8+** — type-safe `@Serializable` routes.
- **Koin DI** — `appModule` aggregates `dataModule` + `presentationModule`. Initialized once per platform: `Application.onCreate()` on Android, `iOSApp.init()` on iOS.

## Project structure

```
composeApp/src/
├── commonMain/kotlin/com/zbigniewcieslinski/githubautocomplete/
│   ├── App.kt KoinInitializer.kt
│   ├── di/AppModule.kt
│   ├── domain/
│   │   ├── model/{SearchResult, AutocompleteError}.kt
│   │   ├── repository/GitHubSearchRepository.kt
│   │   └── useCase/SearchGitHubUseCase.kt
│   ├── data/
│   │   ├── api/GitHubApiClient.kt           (expect engine factory)
│   │   ├── api/dto/{User,Repository,...}Dto.kt
│   │   ├── api/mapper/{User,Repository}Mapper.kt
│   │   ├── repository/GitHubSearchRepositoryImpl.kt
│   │   └── di/DataModule.kt
│   ├── presentation/
│   │   ├── state/{AutocompleteState,AutocompleteIntent,AutocompleteEffect}.kt
│   │   ├── viewmodel/AutocompleteViewModel.kt
│   │   └── di/PresentationModule.kt
│   └── ui/
│       ├── theme/{Color,Theme,Type}.kt
│       ├── component/{GitHubAutocomplete,SearchTriggerSurface,ActiveSearchTopBar}.kt
│       ├── component/state/{InitialHintState,LoadingState,EmptyState,ErrorState,TypeHintState}.kt
│       ├── component/result/{SearchResultList,SearchResultItem}.kt
│       ├── screen/{HomeScreen,ResultDetailScreen}.kt
│       └── navigation/{Routes,AppNavHost}.kt
├── commonMain/composeResources/{values/strings.xml, drawable/}
├── androidMain/   iosMain/   commonTest/
iosApp/iosApp/{iOSApp.swift, Info.plist}
.github/workflows/ci.yml
config/detekt/detekt.yml
```

## Build & run

```bash
./gradlew :composeApp:compileDebugKotlinAndroid       # Android compile
./gradlew :composeApp:compileKotlinIosArm64           # iOS arm64 compile
./gradlew :composeApp:installDebug                    # install on device/emulator
./gradlew :composeApp:testDebugUnitTest               # run common + Android tests
./gradlew :composeApp:iosSimulatorArm64Test           # iOS simulator tests
./gradlew :composeApp:detekt :composeApp:spotlessCheck
```

iOS app: open `iosApp/iosApp.xcodeproj` in Xcode (regenerate via the KMP wizard if missing) and run on simulator.

## Conventions

- **No comments** unless the WHY is non-obvious (hidden constraint, subtle invariant, workaround). Identifiers should be self-documenting.
- **No backwards-compat hacks** when modifying code. Delete unused declarations rather than leaving `_` prefixes or "removed" comments.
- **One file per data class** for domain models — do not bundle multiple types in `*Models.kt` files.
- **commonTest forbids** — no MockK, no `java.util.UUID`, no `System.currentTimeMillis()`, no `Thread.sleep()`, no `MutableList.removeIf()`. Use Fakes from `testing/` package, `kotlinx.coroutines.test`, Turbine, `kotlin.time.Clock` injected for testability.
- **State pattern** — `data class State` with computed `get()` properties for UI-derived flags (e.g. `showInitialHint`, `showResults`). No sealed `UiState<T>` here — single immutable state with fields.
- **Effects** — `Channel<Effect>(BUFFERED)` exposed via `receiveAsFlow()` for one-shot UI events. Collected in Composables via `repeatOnLifecycle(STARTED)` (lifecycle-aware) inline — no helper extracted unless reused.
- **Repository result type** — `Result<List<X>>` with `AutocompleteError : Throwable()` sealed class as the failure payload. The `kotlin.Result` type works because errors extend `Throwable`.
- **Naming**:
  - `*UseCase` suffix for `domain/useCase/{feature}/` action classes
  - `*Repository` interface in domain, `*RepositoryImpl` in data
  - `*ViewModel`, `*State`, `*Intent`, `*Effect` for presentation MVI elements
  - DI modules end in `Module` and live in `di/` subpackages of each layer

## Brand & theme

Dark theme only. Color palette (Material 3 mapping):

| Hex | Material role | Use |
|---|---|---|
| `#141721` | background, surface | screen background |
| `#1F2330` | surfaceVariant | (only used for the active search bar) |
| `#62D579` | primary | green accents, `[USER]` pill, "A MILLION MAKERS." headline |
| `#6814E9` | secondary | purple, `[REPO]` pill |
| `#797C86` | onSurfaceVariant | muted text, secondary lines |
| `#FFFFFF` | onBackground, onSurface | primary text |
| `#FF6B6B` | error | error states (off-palette but Material requires error color) |

Brand voice: bracketed monospace `[code-style]` subtitles + uppercase Black-weight `displaySmall` headlines, two-beat rhythm. Examples: `[Search 100M+ developers and repositories]` / **THREE LETTERS.** / **A MILLION MAKERS.**

## Out of scope (intentional)

- No persistence — results live in memory only
- No auth — unauthenticated GitHub API only (10 req/min Search rate limit; mitigated by 300ms debounce + flatMapLatest cancellation)
- No pagination beyond the merged-and-capped first 50 sorted results
- No localization — English only, structure is l10n-ready via strings.xml
- No light theme — dark only per brand
- No iOS clipboard / haptics

## Doing tasks

When adding a feature:
1. Start with the domain layer (model + use case + tests) before touching data or UI.
2. Each layer's tests should pass before moving up.
3. Match existing patterns in the same layer rather than introducing new conventions.
4. Test the Composable end-to-end on at least Android before claiming done. iOS verification is an explicit follow-up step.

When fixing a bug:
1. Reproduce with a failing test in `commonTest` first.
2. Fix; the test goes green; merge.
3. Don't bundle unrelated cleanup into the bug fix — separate commits.

When refactoring:
1. Don't refactor working code without test coverage of the relevant logic.
2. One audit pass at the end, not iterative loops mid-build.
3. Match conventions in the surrounding code over personal preference.
