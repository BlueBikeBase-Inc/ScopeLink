plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.jetbrains.compose)
}

dependencies {
    implementation(project(":adaptors:foundation"))

    implementation("org.b3.foundation:ui:0.1.0-SNAPSHOT")

    implementation(libs.ktor.client.cio)

    implementation(compose.material3)
    implementation(compose.desktop.currentOs)
}

compose.desktop {
    application {
        mainClass = "org.b3.scopelink.examples.desktop.MainKt"
    }
}
