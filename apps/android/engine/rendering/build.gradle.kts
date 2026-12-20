plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
}

android {
    namespace = "dev.aina.rendering"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.filament)
    implementation(libs.gltfio)
    implementation(libs.viewer)
    implementation(libs.coroutines)
    testImplementation(libs.junit)
}
