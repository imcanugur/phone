plugins {
    `kotlin-dsl`
}

group = "tr.canugur.phone.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.composeCompiler.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "tr.canugur.phone.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("kmpFeature") {
            id = "tr.canugur.phone.kmp.feature"
            implementationClass = "KmpFeatureConventionPlugin"
        }
    }
}
