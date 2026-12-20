pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "RakovarCyberOS"

include(":app")
include(":core:common")
include(":core:hardware")
include(":core:security")
include(":core:database")
include(":core:ui")
include(":core:plugin-sdk")
include(":feature:dashboard")
include(":feature:wifi")
include(":feature:network")
include(":feature:traffic")
include(":feature:bluetooth")
include(":feature:nfc")
include(":feature:remote")
include(":feature:smarthome")
include(":feature:forensics")
include(":feature:sensors")
include(":feature:tools")
