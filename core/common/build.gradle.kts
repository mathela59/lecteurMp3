plugins {
    alias(libs.plugins.lecteur.android.library)
    alias(libs.plugins.lecteur.android.hilt)
}

android {
    namespace = "fr.lecteurmp3.core.common"
}

dependencies {
    // Exposé : les modules qui injectent un dispatcher manipulent CoroutineDispatcher / CoroutineScope.
    api(libs.kotlinx.coroutines.android)
}
