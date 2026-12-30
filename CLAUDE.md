# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

CI (`.github/workflows/ci.yml`, JDK 21) runs these in order. Run the relevant ones before calling work done:

```bash
./gradlew assertModuleGraph      # architecture rules (see below)
./gradlew ktlintCheck            # ktlintFormat to auto-fix
./gradlew :app:lintDevDebug      # Android lint + custom checks from :lint; covers all modules (checkDependencies)
./gradlew detekt                 # config in config/detekt
./gradlew :lint:test             # unit tests for the custom lint checks
./gradlew testDebugUnitTest :app:testDevDebugUnitTest
./gradlew :app:verifyDebugCoverage
./gradlew verifyRoborazziDebug
./gradlew compileDebugAndroidTestKotlin :app:compileDevDebugAndroidTestKotlin
./gradlew assembleDebug
./gradlew :app:assembleProdRelease   # runs R8; unsigned without release secrets
./gradlew buildHealth            # dependency-analysis advice; reports only, never fails
```

- `:app` has an `environment` flavor dimension (`dev` / `staging` / `prod`), so app tasks are flavored: `:app:assembleDevDebug`, `:app:testDevDebugUnitTest`, `:app:installDevDebug`. Running an unflavored name like `testDebugUnitTest` or `lintDebug` silently skips `:app`. Library modules have no flavors (`:feature:settings:ui:testDebugUnitTest`). Pure Kotlin/JVM modules (`core:common`, `core:domain`, `feature:*:domain`) run their tests with `test`; `androidtemplate.jvm.library` also registers a `testDebugUnitTest` alias so the CI command covers them.
- Instrumented tests (device/emulator required; CI runs them in the separate `instrumented-tests` job on an API 34 emulator): `./gradlew connectedDebugAndroidTest :app:connectedDevDebugAndroidTest`.
- Lint fails the build on errors (`abortOnError = true`) and there is no baseline: fix new issues, or suppress one with a reason. Dependency-version checks (`GradleDependency`, `NewerVersionAvailable`, `AndroidGradlePluginVersion`) are disabled in `KotlinAndroid.kt`; Dependabot handles updates.
- Single test: `./gradlew :feature:settings:ui:testDebugUnitTest --tests "com.aragabz.androidtemplate.feature.settings.ui.presentation.SettingsViewModelTest"`
- Coverage: `./gradlew :app:verifyDebugCoverage` (wired into `:app:check`) checks `:app` line coverage against `COVERAGE_MIN_LINE` in `gradle.properties`. Raise it as coverage grows.
- Screenshot tests use Roborazzi via the `androidtemplate.android.screenshot.test` plugin (`recordRoborazziDebug` / `verifyRoborazziDebug`), which adds `:core:screenshottesting` to the module's tests. Write them with `captureAppScreenshot(composeTestRule, name)` and set the size with `@Config(qualifiers = TestDevices.PHONE | FOLDABLE | TABLET)`; the file name's device label is read from the rendered configuration. References are committed in each module's `src/test/snapshots` and CI verifies every module, so re-record (`recordRoborazziDebug`) when a UI change is intended.
- Releases: pushing a `v*` tag runs `.github/workflows/release.yml`, which signs the prod bundle and APK with the `RELEASE_*` secrets (keystore as `RELEASE_KEYSTORE_BASE64`), sets `versionCode` to the run number and `versionName` from the tag, and attaches them to a GitHub release. It refuses to run without the secrets.
- `./gradlew createModuleGraph` regenerates the "## Module Graph" Mermaid section of `README.md` (settings plugin `dev.iurysouza.modulegraph.settings`, configured in the root `build.gradle.kts`).
- Gradle properties: `VERSION_CODE` / `VERSION_NAME` (defaults in `gradle.properties`; release lanes pass `-PVERSION_CODE=<n>`), `-PcomposeCompilerReports=true` writes Compose compiler metrics/reports to `<module>/build/compose_compiler`.
- Release signing reads `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` from Gradle properties or environment variables. Without them release builds are produced unsigned (never debug-signed); use the `benchmark` build type for a minified, installable build.
- Debug builds answer the endpoints in `core/network/src/debug/.../DebugMockRegistry.kt` with canned data from `MockInterceptor`; pass `-PmockApi=false` to hit the real backend. Each app flavor sets its own `BASE_URL`.

## Scripts

- `scripts/create_feature.sh <PascalName>`: run from the repo root. Scaffolds `feature/<name>/{domain,data,ui}`: model, repository, Room entity/DAO, a `stateIn` ViewModel, a route + stateless Content screen with a preview, navigation, en/es strings, and unit tests (mapping, ViewModel). Use it instead of creating feature modules by hand. It registers the modules in `settings.gradle.kts` itself. The template has no database, so the first run also creates `AppDatabase`, `DatabaseMigrations` (version 1) and `DatabaseModule` in `app/.../database/` and adds the Room plugin and `:core:database` to `:app`; later runs print the entity, DAO and migration steps instead. It then prints the remaining wiring: the `:app` dependencies and the graph call in `AppNavGraph`.
<!-- template-only: init_project.sh removes this block from generated projects -->
- `scripts/init_project.sh <package> <ProjectName> <target_path>`: copies the template to a new location outside this repo (never modifies the template) and renames the `com.aragabz.androidtemplate` package (dotted and path forms, incl. baseline profiles), the `AndroidTemplate` project name and the `androidtemplate` plugin-id prefix, in file contents and paths. The copy keeps `scripts/create_feature.sh`, rewritten for the new package.
<!-- /template-only -->

## Architecture

Multi-module Compose + Hilt + Room app with type-safe Navigation (kotlinx.serialization routes).

**Build logic.** All module configuration lives in convention plugins in `build-logic/convention` (ids `androidtemplate.*`, registered in `build-logic/convention/build.gradle.kts`; `androidtemplate.jvm.library` covers pure Kotlin/JVM modules, `androidtemplate.android.test` covers `com.android.test` modules like `:baselineprofile`). SDK levels and the Java/JVM target are defined once in `build-logic/.../AndroidSdk.kt`. ktlint reads its rules from the root `.editorconfig` only. See `build-logic/README.md`. Module build files should only apply plugins, set `namespace`, and declare dependencies. Shared SDK, Kotlin or Compose settings go in the convention plugins, never in individual modules. Versions live in `gradle/libs.versions.toml`.

**Module layers.**
- `core:*`: shared infrastructure (network, database, datastore, sync, analytics, crash, flags, designsystem, ui, common, domain, testing, screenshottesting). Core never references a feature: no feature routes, tables, cache keys or flags live there. `core:common` and `core:domain` are pure Kotlin/JVM: results, `AppError` and `toAppError`/`withErrorHandling`, the dispatcher and `@ApplicationScope` qualifiers with their Hilt modules (via `hilt-core`), the `NetworkMonitor` contract, base use cases. Android code lives in the module that owns it: `UiText`, the error-to-`UiText` mapping (`toUiText`, `AppResult.errorUiText`) and its strings in `core:ui` (`core.ui.text`); `ConnectivityManagerNetworkMonitor` in `core:network`.
- `feature:<name>:{domain,data,ui}`:
  - `domain` holds models, repository interfaces and use cases. It is a pure Kotlin/JVM module (`androidtemplate.jvm.library`): no `android.*`, `R`, `Context` or Compose; use cases get `@Inject` from `javax.inject`. It `api`-exposes `core:common` and `core:domain`. Use cases are optional: add one when it holds logic (combining repositories, validation, rules); otherwise a ViewModel may call the repository directly. Feature flags are declared by the feature, as an enum implementing `core:flags`' `Feature`.
  - `data` holds Room entities, DAOs, repository impls and the Hilt module.
  - `ui` holds screens, plus one ViewModel, UiState and Event per screen, and a `navigation/` file that declares the feature's own `@Serializable` routes and exposes a `NavGraphBuilder` extension. A feature navigates only to its own routes; anything that leaves the feature (e.g. opening another feature's screen) is a callback parameter the app fills in.
  - Each screen is a stateful route (`XScreen`: gets the ViewModel via `hiltViewModel()`, collects with `collectAsStateWithLifecycle`, runs effects, takes navigation lambdas, never a `NavController`) and a stateless `XScreenContent(uiState, onEvent, …, modifier)` with a `@PreviewLightDark` preview built from a static UiState.
  - ViewModels expose one `StateFlow<UiState>`. State derived from repository streams is built with `combine`/`flatMapLatest` + `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`; a refresh bumps a trigger flow (`flatMapLatest` replaces the subscription), and writes never re-collect, since the stream emits the change. A form with no outside source may hold a `MutableStateFlow`.
  - One-off effects (navigate away, show an error) are UI state, never `Channel`/`SharedFlow` events: the ViewModel sets a field (`isSaved`, `error`), the route reacts in a `LaunchedEffect` and reports consumption with an event or call (`OnDismissError`, `onSignInShown()`) when the screen stays.
- `feature:home` is a single ui-only module: the Home tab is a gallery of screen patterns (`presentation/demos/`: onboarding, dashboard, search list, grid, detail, tabs, chat, form, dialogs and sheets, components, and the shared states). Each demo is stateless over static `SampleData.kt`, reached through one route `ScreenDemoRoute(demo: ScreenDemo)`; the enum is `@Keep` because R8 would otherwise rename a navigation argument. Copy a demo into a feature and move its state into a ViewModel.
- `:app` owns the shell and top-level routing (`app/.../navigation/`): `AppNavGraph.kt` declares `MainRoute` (the start destination) and calls each feature's graph extension; `MainScreen.kt` is the bottom-nav shell that hosts the features' tab screens (a `when` over `MainTab`: Home, Settings). `MainViewModel` exposes `MainUiState` (Loading / Ready with the theme); the native splash stays up while Loading. There is no sign-in: add an auth feature as its own module and let `:app` route to it.

**Dependency rules** (enforced by `moduleGraphAssert` in the root `build.gradle.kts`): features depend only on `core:*`, and within a feature `ui`/`data` → `domain`. Only `:app` depends on features; a feature never depends on another feature. `maxHeight = 4`. Don't add exceptions: move shared contracts to `core:*` or let `:app` connect features through callbacks.

**Database.** The template ships without a database; `create_feature.sh` creates the single Room `AppDatabase` in `:app` (`app/.../database/`, so features don't depend on each other) for the first feature. Each further entity/DAO must be added to its `@Database` list by hand, along with a `DatabaseMigrations.CURRENT_VERSION` bump (the `@Database` version reads it) and a migration. Migrations live next to it in `app/.../database/DatabaseMigrations.kt`; add each new one to `ALL` (the app registers all of them). `core:database` only holds the generic `BaseDao`. Only debug builds fall back to destructive migration. Schemas are exported to `app/schemas`; once there is a migration, add a `MigrationTestHelper` test for it (`room-testing` is in the version catalog).

**App wiring.** `:app` supplies what core modules can't know: the flavor's `@BaseUrl` (`app/.../di/NetworkConfigModule.kt`). There is no auth layer: requests carry no token and a 401 is an ordinary `AppError.HttpError`; add an OkHttp interceptor in `core:network` when a backend needs one. Debug builds enable StrictMode (log-only) in `MainApplication` and LeakCanary (`debugImplementation`). Auto Backup keeps `user_preferences` (and any database) but excludes `cache_policy_store` and `feature_flags` (`app/src/main/res/xml/data_extraction_rules.xml` and `backup_rules.xml`; keep them in sync with DataStore names). `MainApplication` plants `CrashReportingTree` in release, forwarding warnings and errors to `CrashReporter`; swap `TimberCrashReporter` for a real backend there. The language is not stored in DataStore: the per-app locale is its only source of truth. `feature:settings:data`'s `AppCompatLocaleStore` applies it with `AppCompatDelegate.setApplicationLocales` and re-reads it on configuration changes, so a change made in the system settings shows up too. The locale list is generated from translated resources. Release builds bind `DefaultFeatureFlagManager` (flags are their defaults); only debug builds honor stored overrides (`core/flags/src/{debug,release}`). Background sync is not scheduled until `SyncWorker` has work: then call `Sync.initialize` from `MainApplication`.

**Testing.** Unit tests live in each module's `src/test`. The Android convention (`configureKotlinAndroid`) adds `testImplementation(project(":core:testing"))` to every module, which brings JUnit, coroutines-test and Turbine, so build files don't declare them. `core:testing` is an Android library, so JVM modules get JUnit, coroutines-test and Turbine directly from `androidtemplate.jvm.library`. `core:testing` holds `MainDispatcherRule` (pass its `dispatcher` to use cases under test), `FakeUserPreferencesRepository` and `awaitItemMatching` for `combine`d state; feature-specific fakes stay in the feature's tests. Test `stateIn` ViewModels by collecting `uiState` with Turbine (`test { }`), since `WhileSubscribed` doesn't run without a subscriber. Compose `*Content` tests use Robolectric (the screenshot-test plugin brings it).

**Custom lint** (`:lint`): `DirectColorUsageDetector` blocks raw Compose `Color(...)` constructors and `android.graphics.Color` factories (`parseColor`, `rgb`, `argb`) outside files named `Color.kt`; it does not catch constants such as `Color.Red`. Use `MaterialTheme.colorScheme` or `LocalSemanticColors.current` inside `AppTheme`; palette values live in `core/designsystem/.../theme/Color.kt`. The design is monochrome: every role is a neutral gray except `error`, there is no dynamic color, cards are the flat `AppCard`, and `AppThemeScreenshotTest` records the palette and type scale. `ViewModelConventionDetector` requires the `ViewModel` suffix on named `ViewModel` subclasses (anonymous objects are skipped). Their tests live in `lint/src/test` (`./gradlew :lint:test`).

## Conventions (from `.github/copilot-instructions.md`)

Keep responses lean: when changing a file, show only the changed block, summarize changes in 1–2 sentences, and skip boilerplate explanations.
