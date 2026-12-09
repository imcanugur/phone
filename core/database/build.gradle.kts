plugins {
    alias(libs.plugins.phoneKmpLibrary)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidxRoom3)
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.model)
            implementation(projects.core.common)
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite.bundled)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
}
