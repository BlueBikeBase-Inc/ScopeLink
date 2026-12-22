plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvm()

    sourceSets {
        commonMain.dependencies {
            api("org.b3.foundation:core:0.1.0-SNAPSHOT")

            api(project(":control:core"))
            implementation(project(":control:onvif"))

            api(libs.ktor.client.core)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
