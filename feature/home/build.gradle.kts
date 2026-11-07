plugins {
    id("androidtemplate.android.feature")
    id("androidtemplate.android.screenshot.test")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.aragabz.androidtemplate.feature.home"
}

dependencies {
    implementation(libs.androidx.navigation.compose)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
