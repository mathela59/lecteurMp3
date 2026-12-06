plugins {
    id("com.android.application")
}

android {
    namespace = "spike.id3"
    compileSdk = 37

    defaultConfig {
        applicationId = "spike.id3"
        minSdk = 36
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            // On teste le build minifié : c'est lui qui casse jaudiotagger sans règles
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-jaudiotagger.pro",
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation("net.jthink:jaudiotagger:3.0.1")
}
