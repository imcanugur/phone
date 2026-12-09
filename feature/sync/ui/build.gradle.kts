plugins {
    alias(libs.plugins.phoneKmpFeature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.sync.domain)
            implementation(projects.core.model)
            implementation(projects.core.common)
            implementation(projects.core.designsystem)
            implementation(projects.core.navigation)
        }
    }
}
