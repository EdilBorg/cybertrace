pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.namespace == "com.github.johnrengelman") {
                useVersion("8.1.1")
            }
            if (requested.id.namespace == "org.flywaydb") {
                useVersion("10.15.0")
            }
        }
    }
}

rootProject.name = "cybertrace"
include(
    "cybertrace-core",
    "cybertrace-application",
    "cybertrace-integration",
    "cybertrace-persistence",
    "cybertrace-reporting",
    "cybertrace-security",
    "cybertrace-ui",
    "cybertrace-app"
)