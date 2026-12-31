# AndroidTemplate

A plug & play, multi-module Android starter: Jetpack Compose, Hilt, Room, type-safe Navigation
(kotlinx.serialization routes), Retrofit/OkHttp, DataStore and WorkManager, with convention plugins,
architecture rules, static analysis, screenshot tests and CI already wired up. It ships with two
features: `home`, a gallery of common screen patterns, and `settings` (theme and language), which
shows the intended domain/data/ui layering.

## Contents

- [Screenshots](#screenshots)
- [Quick start](#quick-start)
- [Common commands](#common-commands)
- [Architecture](#architecture)
- [Design](#design)
- [Contributing](#contributing)
- [Module Graph](#module-graph)

## Screenshots

These are the Roborazzi reference images that CI verifies, so they always match the code.

**Screen pattern gallery** (`feature:home`): each pattern is a stateless demo you can copy into a feature.

| Gallery | Dashboard | Form | Chat (dark) |
|:---:|:---:|:---:|:---:|
| <img src="feature/home/src/test/snapshots/Gallery_Phone_en_light.png" width="180"/> | <img src="feature/home/src/test/snapshots/DashboardDemo_Phone_en_light.png" width="180"/> | <img src="feature/home/src/test/snapshots/FormDemo_Phone_en_light.png" width="180"/> | <img src="feature/home/src/test/snapshots/ChatDemo_Phone_en_dark.png" width="180"/> |

**Adaptive layouts**: the catalog grid on a tablet, and the app shell switching from a bottom bar (phone)
to a navigation rail (foldable, tablet).

<img src="feature/home/src/test/snapshots/GridDemo_Tablet_en_light.png" width="560"/>

| Phone | Foldable | Tablet |
|:---:|:---:|:---:|
| <img src="app/src/test/snapshots/MainScreen_Phone_en_light.png" width="150"/> | <img src="app/src/test/snapshots/MainScreen_Foldable_en_light.png" width="200"/> | <img src="app/src/test/snapshots/MainScreen_Tablet_en_light.png" width="340"/> |

**Shared states** (`core:ui`):

| Splash | Loading | Empty (dark) | Error |
|:---:|:---:|:---:|:---:|
| <img src="core/ui/src/test/snapshots/SplashScreen_Phone_en_light.png" width="180"/> | <img src="core/ui/src/test/snapshots/LoadingScreen_Phone_en_light.png" width="180"/> | <img src="core/ui/src/test/snapshots/EmptyScreen_Phone_en_dark.png" width="180"/> | <img src="core/ui/src/test/snapshots/ErrorScreen_Phone_en_light.png" width="180"/> |

## Quick start

Requirements: JDK 21 (Gradle provisions it for the daemon via `gradle/gradle-daemon-jvm.properties`) and the Android SDK.

<!-- template-only: init_project.sh removes this block from generated projects -->
Create a new project from the template (run from this repo; the target must be outside it):

```bash
./scripts/init_project.sh
```

It asks for the package name (your domain reversed, e.g. `com.acme.notes`), the project name (PascalCase,
e.g. `Notes`) and the target path, validates them, then copies the template and renames the
`com.aragabz.androidtemplate` package and the `AndroidTemplate` project name. To skip the questions, pass
the values: `./scripts/init_project.sh com.acme.notes Notes ~/AndroidProjects/Notes`.

The package must have at least two lowercase segments (letters, digits, `_`), none a Java/Kotlin keyword
and none under `android`, `java` or `kotlin`; a `com.example` package is allowed with a warning, since
Google Play rejects it. The project name must start with an uppercase letter and use only letters and
digits (2 to 30 characters).

<!-- /template-only -->
Add a feature (from the project root):

```bash
./scripts/create_feature.sh Tasks
```

It scaffolds `feature/tasks/{domain,data,ui}` (the domain module is pure Kotlin/JVM), registers the modules
in `settings.gradle.kts`, creates the Room `AppDatabase` in `:app` if this is the first feature with an
entity, and prints the remaining manual wiring (database entity/DAO, `:app` dependencies, navigation graph).

Debug builds answer API calls with canned data from `MockInterceptor`; pass `-PmockApi=false` to hit the
real backend. Each flavor (`dev` / `staging` / `prod`) sets its own `BASE_URL`.

## Common commands

```bash
./gradlew :app:assembleDevDebug          # :app has dev/staging/prod flavors
./gradlew assertModuleGraph ktlintCheck detekt :app:lintDevDebug
./gradlew testDebugUnitTest :app:testDevDebugUnitTest :lint:test
./gradlew :app:verifyDebugCoverage       # COVERAGE_MIN_LINE in gradle.properties
./gradlew verifyRoborazziDebug           # screenshot tests (recordRoborazziDebug to update)
./gradlew :app:assembleProdRelease       # R8; signed only when RELEASE_* properties are set
./gradlew buildHealth                    # dependency-analysis report
./gradlew createModuleGraph              # regenerates the graph below
```

`CLAUDE.md` documents the full CI sequence, the module layers and dependency rules, the database setup
and the Gradle properties (`VERSION_CODE`, `VERSION_NAME`, `COVERAGE_MIN_LINE`, `composeCompilerReports`,
release signing). `build-logic/README.md` describes the convention plugins.

## Architecture

```mermaid
graph TD
  app[":app<br/>shell, NavHost, DI wiring, AppDatabase"]
  subgraph feature[":feature:&lt;name&gt;"]
    ui["ui<br/>Screen + ViewModel + navigation"]
    data["data<br/>Room, repository impls, Hilt module"]
    domain["domain (pure Kotlin)<br/>models, repository interfaces, use cases"]
  end
  core[":core:*<br/>network, database, datastore, designsystem, ui, common, domain, ..."]
  app --> ui
  app --> data
  ui --> domain
  data --> domain
  ui --> core
  data --> core
  domain --> core
```

**Layers**

- **`core:*`**: shared infrastructure. Core never references a feature. `core:common` and `core:domain`
  are pure Kotlin/JVM (results, `AppError`, dispatchers, base use cases); Android code lives in the module
  that owns it (`core:ui`, `core:network`, ...).
- **`feature:<name>:domain`**: models, repository interfaces and optional use cases. Pure Kotlin/JVM:
  no `android.*`, `Context` or Compose.
- **`feature:<name>:data`**: Room entities, DAOs, repository implementations and the Hilt module.
- **`feature:<name>:ui`**: screens, one ViewModel/UiState/Event per screen, and a `navigation/` file with
  the feature's `@Serializable` routes and its `NavGraphBuilder` extension.
- **`:app`**: the shell (`MainScreen`), the single `NavHost` (`AppNavGraph`), flavor config and the Room
  `AppDatabase`. It is the only module that depends on features and connects them through callbacks.

**Dependency rules** (enforced by `./gradlew assertModuleGraph`): features depend only on `core:*`; inside a
feature, `ui` and `data` depend on `domain`; a feature never depends on another feature; graph height is at
most 4. Shared contracts move to `core:*`; cross-feature navigation is a callback that `:app` fills in.

**UI pattern**

- Each screen is a stateful route (`XScreen`: `hiltViewModel()`, `collectAsStateWithLifecycle`, navigation
  lambdas, never a `NavController`) and a stateless `XScreenContent(uiState, onEvent, modifier)` with a
  `@PreviewLightDark` preview.
- A ViewModel exposes one `StateFlow<UiState>`, built from repository streams with `combine`/`flatMapLatest`
  and `stateIn(viewModelScope, WhileSubscribed(5_000), initial)`.
- One-off effects (navigate away, show an error) are fields in the UI state, consumed by a `LaunchedEffect`
  in the route, never `Channel`/`SharedFlow` events.

**Navigation**: tabs (`Home`, `Settings`) are real destinations that keep their state. The shell uses
`NavigationSuiteScaffold`: a bottom bar on compact windows, a navigation rail on medium and expanded ones,
and none on full-screen destinations.

**Build logic**: all module configuration lives in convention plugins (`build-logic/convention`, ids
`androidtemplate.*`). Module build files only apply plugins, set `namespace` and declare dependencies;
versions live in `gradle/libs.versions.toml`.

## Design

The design system lives in `core:designsystem` (theme, palette, type scale) and `core:ui` (shared
components and states).

- **Monochrome**: every color role is a neutral gray except `error`; there is no dynamic color.
- **Theme tokens only**: use `MaterialTheme.colorScheme` or `LocalSemanticColors.current` inside `AppTheme`.
  Palette values live in `core/designsystem/.../theme/Color.kt`; the custom `DirectColorUsage` lint check
  blocks raw `Color(...)` and `android.graphics.Color` factories anywhere else.
- **Flat surfaces**: cards are the flat `AppCard`; buttons are `AppButton` (primary, secondary, destructive).
- **Light, dark and RTL** are screenshot-tested, as are phone, foldable and tablet sizes.

| Light theme | Dark theme |
|:---:|:---:|
| <img src="core/designsystem/src/test/snapshots/AppTheme_Phone_en_light.png" width="220"/> | <img src="core/designsystem/src/test/snapshots/AppTheme_Phone_en_dark.png" width="220"/> |

## Contributing

<!-- template-only: init_project.sh removes this block from generated projects -->
Contributions are welcome: bug fixes, new screen patterns, docs and tooling improvements.

<!-- /template-only -->

1. **Open an issue first** for anything larger than a small fix, so the approach can be agreed before you
   write code.
2. **Branch from `main`** (`fix/...`, `feat/...`, `docs/...`).
3. **Follow the architecture**: respect the module rules above, keep shared settings in the convention
   plugins, add versions to `gradle/libs.versions.toml`, and use `scripts/create_feature.sh` rather than
   creating feature modules by hand.
4. **Add tests**: unit tests for ViewModels, repositories and use cases (collect `stateIn` flows with
   Turbine); a Roborazzi screenshot test for new UI (`captureAppScreenshot`, with
   `@Config(qualifiers = TestDevices.PHONE | FOLDABLE | TABLET)`).
5. **Run the checks** before pushing; these are what CI runs:

   ```bash
   ./gradlew assertModuleGraph ktlintCheck detekt :app:lintDevDebug :lint:test
   ./gradlew testDebugUnitTest :app:testDevDebugUnitTest :app:verifyDebugCoverage
   ./gradlew verifyRoborazziDebug assembleDebug
   ```

   `./gradlew ktlintFormat` fixes most style issues. Lint has no baseline: fix new warnings, or suppress
   one with a written reason. If a UI change is intended, re-record screenshots with
   `./gradlew recordRoborazziDebug` and commit the updated images.
6. **Commit** with [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`,
   `refactor:`, `build:`, `docs:`, `test:`), one logical change per commit.
7. **Open a pull request** against `main` that describes what changed and why, links the issue, and
   includes before/after screenshots for UI changes. CI must be green before review.

If you add or remove a module, run `./gradlew createModuleGraph` to refresh the graph below.

<!-- template-only: init_project.sh removes this block from generated projects -->
## License

Licensed under the [Apache License 2.0](LICENSE).

<!-- /template-only -->
## Module Graph

```mermaid
%%{
  init: {
    'theme': 'neutral'
  }
}%%

graph LR
  subgraph :core
    :core:database["database"]
    :core:common["common"]
    :core:sync["sync"]
    :core:domain["domain"]
    :core:crash["crash"]
    :core:ui["ui"]
    :core:analytics["analytics"]
    :core:network["network"]
    :core:datastore["datastore"]
    :core:flags["flags"]
    :core:designsystem["designsystem"]
  end
  subgraph :feature
    :feature:home["home"]
  end
  subgraph :feature:settings
    :feature:settings:ui["ui"]
    :feature:settings:domain["domain"]
    :feature:settings:data["data"]
  end
  :core:database --> :core:common
  :core:sync --> :core:common
  :core:sync --> :core:domain
  :core:crash --> :core:common
  :feature:settings:ui --> :core:ui
  :feature:settings:ui --> :feature:settings:domain
  :feature:settings:ui --> :core:common
  :feature:settings:domain --> :core:common
  :feature:settings:domain --> :core:domain
  :app --> :core:common
  :app --> :core:analytics
  :app --> :core:network
  :app --> :core:datastore
  :app --> :core:sync
  :app --> :core:crash
  :app --> :core:flags
  :app --> :core:ui
  :app --> :feature:home
  :app --> :feature:settings:ui
  :app --> :feature:settings:data
  :core:network --> :core:common
  :feature:home --> :core:ui
  :core:domain --> :core:common
  :core:ui --> :core:designsystem
  :core:ui --> :core:common
  :feature:settings:data --> :feature:settings:domain
  :feature:settings:data --> :core:database
  :feature:settings:data --> :core:datastore
  :feature:settings:data --> :core:common
  :core:analytics --> :core:common
  :core:datastore --> :core:common
```