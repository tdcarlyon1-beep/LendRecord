plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}
android {
    namespace = "com.carlyonapps.lendrecord.core.billing"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(libs.androidx.core.ktx)
    // api, not implementation: LendRecordBillingClient's public functions
    // return ProductDetails/Purchase and take an Activity, so consumers
    // (data/repository/BillingRepositoryImpl) need the Billing Library's own
    // types on their compile classpath too — same reasoning as core/security
    // exposing androidx-biometric as `api`.
    api(libs.billing.ktx)
    implementation(libs.kotlinx.coroutines.android)
}
