plugins {
    alias(libs.plugins.application)
    alias(libs.plugins.compose)
    alias(libs.plugins.android)
}

android {
    namespace = "dev.aina.app"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
        applicationId = "dev.aina.app"
        targetSdk = 35
        versionCode = 7
        versionName = "1.6-local"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    sourceSets["main"].assets.srcDir(rootProject.file("../../contracts/fixtures"))
    sourceSets["main"].assets.srcDir(rootProject.file("../../assets/studio"))
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":engine:rendering"))
    implementation(libs.activity)
    implementation(libs.lifecycle)
    implementation(libs.viewmodel)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material)
    androidTestImplementation(libs.android.junit)
    androidTestImplementation(libs.room)
    androidTestImplementation(libs.runner)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.test)
}
