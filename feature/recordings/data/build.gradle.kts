plugins {
    alias(libs.plugins.phoneKmpLibrary)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.recordings.domain)
            implementation(projects.core.model)
            implementation(projects.core.common)
            implementation(projects.core.database)
            implementation(projects.core.recorderEngine)
            implementation(libs.kotlinx.coroutines.core)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
    }
}
