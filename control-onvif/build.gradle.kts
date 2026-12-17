plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(project(":control"))

            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.auth)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        jvmMain.dependencies {
            implementation(libs.ktor.client.cio)
        }
    }
}
