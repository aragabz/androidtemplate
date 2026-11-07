# AndroidTemplate

A plug & play, multi-module Android starter: Jetpack Compose, Hilt, Room, type-safe Navigation
(kotlinx.serialization routes), Retrofit/OkHttp, DataStore and WorkManager, with convention plugins,
architecture rules, static analysis, screenshot tests and CI already wired up. It ships with two
features: `home`, a gallery of common screen patterns, and `settings` (theme and language), which
shows the intended domain/data/ui layering.

## Quick start

Requirements: JDK 21 (Gradle provisions it for the daemon via `gradle/gradle-daemon-jvm.properties`) and the Android SDK.

<!-- template-only: init_project.sh removes this block from generated projects -->
Create a new project from the template (run from this repo; the target must be outside it):

```bash
./scripts/init_project.sh com.example.myapp MyApp ~/AndroidProjects/MyApp
```

This copies the template and renames the `com.aragabz.androidtemplate` package and the `AndroidTemplate`
project name.

<!-- /template-only -->
Add a feature (from the project root):

```bash
./scripts/create_feature.sh Tasks
```

It scaffolds `feature/tasks/{domain,data,ui}` (the domain module is pure Kotlin/JVM), registers the modules
in `settings.gradle.kts`, creates the Room `AppDatabase` in `:app` if this is the first feature with an
entity, and prints the remaining manual wiring (database entity/DAO, `:app` dependencies, navigation graph).

## Common commands

```bash
./gradlew :app:assembleDevDebug          # :app has dev/staging/prod flavors
./gradlew assertModuleGraph ktlintCheck detekt :app:lintDevDebug
./gradlew testDebugUnitTest :app:testDevDebugUnitTest :lint:test
./gradlew :app:verifyDebugCoverage       # COVERAGE_MIN_LINE in gradle.properties
./gradlew :core:ui:verifyRoborazziDebug  # screenshot tests (recordRoborazziDebug to update)
./gradlew :app:assembleProdRelease       # R8; signed only when RELEASE_* properties are set
./gradlew buildHealth                    # dependency-analysis report
./gradlew createModuleGraph              # regenerates the graph below
```

`CLAUDE.md` documents the full CI sequence, the module layers and dependency rules, the database setup
and the Gradle properties (`VERSION_CODE`, `VERSION_NAME`, `COVERAGE_MIN_LINE`, `composeCompilerReports`,
release signing). `build-logic/README.md` describes the convention plugins.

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
    :core:datastore["datastore"]
    :core:crash["crash"]
    :core:ui["ui"]
    :core:analytics["analytics"]
    :core:network["network"]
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
  :core:sync --> :core:datastore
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