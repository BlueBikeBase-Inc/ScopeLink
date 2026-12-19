pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "ScopeLink"

include(
    ":profile",
    ":device",

    ":control",
    ":control-onvif",

    ":media",
    ":media-mediamtx",
    ":media-rtsp",

    ":core",
    ":api",
    ":sdk",

    ":adaptors:foundation",
    ":adaptors:web",
)

includeBuild("../foundation") {
    dependencySubstitution {
        substitute(module("org.b3.foundation:core"))
            .using(project(":core"))
    }
}
