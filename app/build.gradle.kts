plugins {
    alias(libs.plugins.lecteur.android.application)
    alias(libs.plugins.lecteur.android.compose)
    alias(libs.plugins.lecteur.android.hilt)
}

android {
    namespace = "fr.lecteurmp3"

    defaultConfig {
        applicationId = "fr.lecteurmp3"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:data"))
    implementation(project(":core:player"))
    implementation(project(":core:ui"))
    implementation(project(":feature:library"))
    implementation(project(":feature:audiobooks"))
    implementation(project(":feature:player"))
    implementation(project(":feature:playlists"))
    implementation(project(":feature:search"))
    implementation(project(":feature:settings"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
}
