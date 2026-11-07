pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    // Settings plugin (version catalogs aren't available here): every project contributes its dependencies,
    // so `./gradlew createModuleGraph` can write the "## Module Graph" section of README.md.
    id("dev.iurysouza.modulegraph.settings") version "0.15.0"
}
/* plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
} */
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AndroidTemplate"
include(":app")
include(":core:common")
include(":core:analytics")
include(":core:domain")
include(":core:sync")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:ui")
include(":core:designsystem")
include(":lint")
include(":core:crash")
include(":core:flags")
include(":core:testing")
include(":core:screenshottesting")
include(":feature:home")
include(":feature:settings:domain")
include(":feature:settings:data")
include(":feature:settings:ui")
include(":baselineprofile")

