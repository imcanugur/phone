plugins {
    alias(libs.plugins.phoneKmpLibrary)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
