import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.int(alias: String): Int = findVersion(alias).get().requiredVersion.toInt()

internal fun VersionCatalog.lib(alias: String) = findLibrary(alias).get()

/** Réglages communs à l'application et aux bibliothèques : SDK, Java/Kotlin 21. */
internal fun Project.configureAndroidCommon() {
    val compileSdk = libs.int("compileSdk")
    val compileSdkMinor = libs.int("compileSdkMinor")
    val minSdk = libs.int("minSdk")
    extensions.findByType(ApplicationExtension::class.java)?.apply {
        this.compileSdk = compileSdk
        this.compileSdkMinor = compileSdkMinor
        defaultConfig.minSdk = minSdk
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }
    }
    extensions.findByType(LibraryExtension::class.java)?.apply {
        this.compileSdk = compileSdk
        this.compileSdkMinor = compileSdkMinor
        defaultConfig.minSdk = minSdk
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }
    }
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_21)
    }
}
