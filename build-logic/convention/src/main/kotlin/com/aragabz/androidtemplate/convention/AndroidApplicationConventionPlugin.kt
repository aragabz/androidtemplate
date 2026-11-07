package com.aragabz.androidtemplate.convention

import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("androidtemplate.android.lint")
                apply("androidtemplate.detekt")
                apply("androidtemplate.ktlint")
                apply("com.autonomousapps.dependency-analysis")
            }

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                defaultConfig.targetSdk = AndroidSdk.TARGET
                testOptions.animationsDisabled = true
            }
            extensions.configure<ApplicationAndroidComponentsExtension> {
                // Additional configuration can go here
            }
            // Robolectric loads classes through its own class loader; without this JaCoCo
            // drops them, so Compose UI tests would add no line coverage.
            // AGP applies the jacoco plugin for unitTestCoverage; configure after it adds its extension.
            pluginManager.withPlugin("jacoco") {
                tasks.withType<Test>().configureEach {
                    extensions.configure<JacocoTaskExtension> {
                        isIncludeNoLocationClasses = true
                        excludes = listOf("jdk.internal.*")
                    }
                }
            }
        }
    }
}
