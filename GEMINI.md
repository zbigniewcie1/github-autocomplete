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

- **Clean architecture** — strict `domain` / `data` / `network` / `ui` packages. Domain has zero framework deps; data depends on domain; UI depends on domain.
- **MVI** — `SearchState` (immutable data class with computed properties), `SearchIntent` (sealed user actions), `SearchEffect` (sealed one-shot side effects). ViewModel exposes `StateFlow<State>` + `Flow<Effect>` (Channel-backed).
- **Repository pattern** — `GitHubSearchRepository` interface in domain, Ktor-backed impl in data. Networking uses Ktor's pure-Kotlin `CIO` engine — no `expect/actual` engine factory.
- **Compose Navigation 2.8+** — type-safe `@Serializable` routes.
- **Koin DI** — `appModule` aggregates `dataModule` + `domainModule` + `uiModule`. Initialized once per platform: `Application.onCreate()` on Android, `iOSApp.init()` on iOS.

## Project structure

```
composeApp/src/
├── commonMain/kotlin/com/zbigniewcieslinski/githubautocomplete/
│   ├── App.kt KoinInitializer.kt
│   ├── di/AppModule.kt
│   ├── domain/
│   │   ├── model/{SearchResult, SearchError, UserDetails, RepositoryDetails}.kt
│   │   ├── repository/GitHubSearchRepository.kt
│   │   ├── useCase/{SearchGitHubUseCase, GetUserDetailsUseCase, GetRepositoryDetailsUseCase}.kt
│   │   └── di/DomainModule.kt
│   ├── data/
│   │   ├── model/dto/{User,Repository,...}Dto.kt
│   │   ├── model/mapper/{User,Repository,...}Mapper.kt
│   │   ├── repository/GitHubSearchRepositoryImpl.kt
│   │   └── di/DataModule.kt
│   ├── network/
│   │   └── GitHubApiClient.kt                (Ktor + CIO, no expect/actual)
│   ├── designSystem/
│   │   ├── theme/{Color,Theme,Type}.kt
│   │   ├── component/{ErrorState,LoadingState}.kt
│   │   ├── component/detail/{MetaRow,ProfileScaffold,StatTile,TopicChip}.kt
│   │   └── util/Formatters.kt
│   ├── navigation/{Routes,AppNavHost}.kt
│   └── ui/
│       ├── di/UiModule.kt
│       └── screens/
│           ├── search/
│           │   ├── {SearchScreen,SearchPanel,SearchState,SearchIntent,SearchEffect,SearchViewModel}.kt
│           │   ├── {ActiveSearchTopBar,EmptyState,InitialState}.kt
│           │   └── components/{SearchIntro,SearchBarPlaceholder,SearchResultList}.kt
│           ├── userDetail/{UserDetailScreen,UserDetailState,UserDetailViewModel}.kt
│           └── repositoryDetail/{RepositoryDetailScreen,RepositoryDetailState,RepositoryDetailViewModel}.kt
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
- **State pattern** — `data class State` with computed `get()` properties for UI-derived flags (e.g. `shouldShowTypingHint`, `shouldShowResults`). No sealed `UiState<T>` here — single immutable state with fields.
- **Effects** — `Channel<Effect>(BUFFERED)` exposed via `receiveAsFlow()` for one-shot UI events. Collected in Composables via `repeatOnLifecycle(STARTED)` (lifecycle-aware) inline — no helper extracted unless reused.
- **Repository result type** — `Result<List<X>>` with `SearchError : Throwable()` sealed class as the failure payload. The `kotlin.Result` type works because errors extend `Throwable`.
- **Naming**:
  - `*UseCase` suffix for `domain/useCase/{feature}/` action classes
  - `*Repository` interface in domain, `*RepositoryImpl` in data
  - `*ViewModel`, `*State`, `*Intent`, `*Effect` for MVI elements (co-located per feature under `ui/screens/<feature>/`)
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
