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
rootProject.name = "GroceryMealPlanner"
include(":app")

// La esec de build, publica cauza ca adnotari GitHub Actions (::error::),
// vizibile public pe pagina run-ului, ca diagnosticul sa nu ceara loguri private.
gradle.buildFinished {
    failure?.let { f ->
        var e: Throwable? = f
        var depth = 0
        while (e != null && depth < 10) {
            e.message?.lines()?.filter { it.isNotBlank() }?.take(4)?.forEach { line ->
                println("::error::" + line.replace("%", "%25").replace("\r", "%0D"))
            }
            e = e.cause
            depth++
        }
    }
}
