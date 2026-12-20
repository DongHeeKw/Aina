plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "dev.aina.data"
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
    implementation(libs.room)
    implementation(libs.coroutines)
    ksp(libs.room.compiler)
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }
