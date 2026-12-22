pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "ScopeLink"

include(
    ":profile",
    ":device",

    ":control:core",
    ":control:onvif",

    ":media:core",
    ":media:mediamtx",
    ":media:rtsp",

    ":core",
    ":api",
    ":sdk",

    ":adaptors:foundation",
    ":adaptors:web",

    ":examples:desktop",
)

includeBuild("../foundation") {
    dependencySubstitution {
        substitute(module("org.b3.foundation:core"))
            .using(project(":core"))

        substitute(module("org.b3.foundation:ui"))
            .using(project(":ui"))
    }
}
