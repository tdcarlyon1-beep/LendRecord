plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}
android {
    namespace = "com.carlyonapps.lendrecord.core.security"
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
    // api, not implementation: BiometricAuthenticator's public function
    // signatures take a FragmentActivity, so consumers (the app module) need
    // androidx.fragment.app.FragmentActivity on their own compile classpath
    // too, which only an `api` dependency here exposes transitively.
    api(libs.androidx.biometric)
    implementation(libs.kotlinx.coroutines.android)
}
