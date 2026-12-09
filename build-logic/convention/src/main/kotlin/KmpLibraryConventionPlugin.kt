import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        val compileSdkMajor = libs.findVersion("android-compileSdk").get().requiredVersion.toInt()
        val compileSdkMinor = libs.findVersion("android-compileSdkMinor").get().requiredVersion.toInt()
        val minSdkVersion = libs.findVersion("android-minSdk").get().requiredVersion.toInt()

        val derivedNamespace = "tr.canugur.phone" + path
            .replace(':', '.')
            .replace('-', '.')

        extensions.configure<KotlinMultiplatformExtension> {
            (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
                namespace = derivedNamespace
                compileSdk {
                    version = release(compileSdkMajor) {
                        minorApiLevel = compileSdkMinor
                    }
                }
                minSdk = minSdkVersion
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                    freeCompilerArgs.add("-Xexpect-actual-classes")
                }
                withHostTest {
                    isIncludeAndroidResources = false
                }
            }

            sourceSets.commonTest.dependencies {
                implementation(libs.findLibrary("kotlin-test").get())
            }
        }
    }
}
