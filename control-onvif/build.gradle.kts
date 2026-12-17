plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(project(":control"))
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
