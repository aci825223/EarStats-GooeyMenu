plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.earstats.gooey"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api("androidx.compose.ui:ui:1.13.0")
    api("androidx.compose.material3:material3:1.4.0")
    api("androidx.compose.material:material-icons-core:1.7.8")
    api("io.github.kyant0:backdrop:2.0.2")
    implementation("androidx.compose.foundation:foundation:1.13.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    testImplementation("junit:junit:4.13.2")
}
