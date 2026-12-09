plugins {
    alias(libs.plugins.phoneKmpLibrary)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            implementation(projects.core.common)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
