plugins {
    alias(libs.plugins.phoneKmpFeature)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "tr.canugur.phone.core.designsystem.resources"
    generateResClass = always
}
