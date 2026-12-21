plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}
android {
    namespace = "com.carlyonapps.lendrecord.data"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    api(project(":domain"))
    implementation(project(":core:database"))
    // Part 19.6: BackupRepositoryImpl uses BackupCrypto for the encrypted backup/restore feature.
    implementation(project(":core:security"))
    // Part 20.4: BillingRepositoryImpl wraps LendRecordBillingClient. core:billing
    // exposes the Play Billing Library's own types as `api`, so they're visible
    // here too (ProductDetails/Purchase appear in BillingRepositoryImpl's code).
    implementation(project(":core:billing"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.datastore.preferences)

    // Part 25: unit tests. Everything tested here (CsvFieldEscaper, the
    // Mappers.kt status-computation logic) is pure Kotlin/JDK with no
    // Android-framework calls, so these run as plain local-JVM tests —
    // no Robolectric needed for this first round.
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
