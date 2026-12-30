plugins {
    id("androidtemplate.android.library")
    id("androidtemplate.android.hilt")
    id("androidtemplate.android.room")
}

android {
    namespace = "com.aragabz.androidtemplate.feature.settings.data"
}

dependencies {
    implementation(project(":feature:settings:domain"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:common"))

    implementation(libs.kotlinx.coroutines.android)
    // Per-app language (AppCompatDelegate.setApplicationLocales), the language setting's only store.
    implementation(libs.androidx.appcompat)
    implementation(libs.javax.inject)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.core)
}
