plugins {
    kotlin("jvm") version "2.4.21"
    application
}

repositories { mavenCentral() }

dependencies {
    implementation("net.jthink:jaudiotagger:3.0.1")
    implementation("com.mpatric:mp3agic:0.9.1")
}

kotlin { jvmToolchain(21) }

application {
    mainClass.set("spike.MainKt")
    // Trace des classes chargées : on vérifie qu'aucune classe AWT/ImageIO (absentes d'Android) n'est utilisée
    applicationDefaultJvmArgs = listOf("-Xlog:class+load=info:file=build/classload.log")
}

// Copie les jars de dépendances pour l'analyse R8 / jdeps
tasks.register<Copy>("copyLibs") {
    from(configurations.runtimeClasspath)
    into(layout.buildDirectory.dir("libs-deps"))
}
