plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "com.carlyonapps.lendrecord.feature.records"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":domain"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.zxing.core)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Part 25: unit tests for DateField's UTC/local-midnight conversion
    // helpers (the BST timezone bug fix) — pure java.util.Calendar/TimeZone
    // logic, no Compose/Android framework calls, so a plain local-JVM test.
    // Also covers AddRecordViewModel with hand-written fakes (no Room) —
    // kotlinx-coroutines-test supplies Dispatchers.setMain, which
    // viewModelScope needs even on a plain local-JVM test.
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
