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

// Captureaza erorile compilatorului Kotlin (linii "e: ...") din output-ul
// Gradle si le republica drept adnotari ::error:: vizibile public.
gradle.beforeProject {
    logging.addStandardOutputListener { text ->
        text.toString().lines().forEach { line ->
            val t = line.trim()
            if ((t.startsWith("e: ") || t.startsWith("w: ")) && !t.contains("::error::")) {
                println("::error::" + t.replace("%", "%25").replace("\r", "%0D"))
            }
        }
    }
}
