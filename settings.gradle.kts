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

rootProject.name = "LendRecord"

include(":app")
include(":core:designsystem")
include(":core:database")
include(":core:security")
include(":core:billing")
include(":domain")
include(":data")
include(":feature:home")
include(":feature:lent")
include(":feature:borrowed")
include(":feature:people")
include(":feature:records")
include(":feature:settings")
include(":feature:stats")
