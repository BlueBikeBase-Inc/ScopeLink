plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvm()

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        jvmMain.dependencies {
            implementation(libs.tomlj)
        }

        jvmMain {
            resources.srcDir(
                rootProject.file("resources")
            )
        }
    }
}
