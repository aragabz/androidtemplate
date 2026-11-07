plugins {
    id("androidtemplate.android.library.compose")
}

android {
    namespace = "com.aragabz.androidtemplate.core.screenshottesting"
}

// Roborazzi helpers. The androidtemplate.android.screenshot.test plugin adds this module to the
// testImplementation of every module that applies it, so screenshot tests need no extra setup.
dependencies {
    implementation(project(":core:designsystem"))

    api(libs.roborazzi)
    api(libs.roborazzi.compose)
    api(libs.robolectric)
    api(libs.androidx.compose.ui.test.junit4)
}
