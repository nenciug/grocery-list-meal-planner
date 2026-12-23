import java.lang.reflect.Proxy as javaProxy
import java.util.Base64 as javaBase64
import java.util.Collections as javaCollections

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Semnatura DEBUG stabila, aceeasi la fiecare build CI.
// Fara ea, fiecare runner GitHub genereaza alt debug keystore, iar Android
// refuza instalarea noii versiuni peste cea veche (semnatura diferita) —
// utilizatorul ramane cu UI-ul vechi desi a descarcat APK-ul nou.
// Cheia e DOAR pentru build-uri debug de test (parola publica "android",
// ca la debug keystore-ul standard); NU e cheia de release Google Play.
val debugKeystoreFile = layout.buildDirectory.file("debug.keystore").get().asFile
run {
    val b64 = file("debug.keystore.b64").readText().replace("\\s".toRegex(), "")
    debugKeystoreFile.parentFile.mkdirs()
    // Alias, nu java.util.Base64: in Kotlin DSL extensia "java" umbreşte pachetul.
    debugKeystoreFile.writeBytes(javaBase64.getDecoder().decode(b64))
}

android {
    namespace = "com.gabriel.grocerymealplanner"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gabriel.grocerymealplanner"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "1.4"
    }

    signingConfigs {
        getByName("debug") {
            storeFile = debugKeystoreFile
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
            storeType = "PKCS12"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
    buildFeatures { compose = true }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("com.android.billingclient:billing-ktx:7.1.1")
    // ML Kit pe dispozitiv, modele incluse in APK ("bundled"): gratuit, offline,
    // fara chei API / server. Versiuni stabile verificate in documentatia ML Kit.
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    // Poza frigider: etichete + obiecte, modele incluse in APK (bundled), offline.
    implementation("com.google.mlkit:image-labeling:17.0.9")
    implementation("com.google.mlkit:object-detection:17.0.2")
    // Generare cod QR local pentru partajarea prin cod (fara server).
    implementation("com.google.zxing:core:3.5.4")
}

// Diagnostic CI: republica erorile compilatorului Kotlin ca adnotari ::error::
// vizibile public pe pagina run-ului GitHub Actions (logurile cer autentificare).
// Prin reflexie, ca scriptul sa compileze indiferent de API-ul intern Gradle.
try {
    val listenerClass = Class.forName("org.gradle.internal.logging.events.OutputEventListener")
    val seen = javaCollections.synchronizedSet(mutableSetOf<String>())
    val proxy = javaProxy.newProxyInstance(
        listenerClass.classLoader, arrayOf(listenerClass)
    ) { _, method, args ->
        if (method.name == "onOutput" && args != null && args.isNotEmpty() && args[0] != null) {
            val ev = args[0]
            val msg = try {
                ev.javaClass.getMethod("getMessage").invoke(ev)?.toString()
            } catch (e: Exception) {
                null
            }
            msg?.lines()?.forEach { raw ->
                val t = raw.trim()
                if ((t.startsWith("e: ") || t.contains(".kt:") ||
                        t.contains("Unresolved reference") || t.contains("Type mismatch") ||
                        t.contains("Redeclaration") || t.contains("error:")) &&
                    !t.contains("::error::") && seen.add(t)
                ) {
                    println("::error::" + t.replace("%", "%25").replace("\r", "%0D"))
                }
            }
        }
        null
    }
    val addMethod = logging.javaClass.methods.firstOrNull { it.name == "addOutputEventListener" }
    addMethod?.invoke(logging, proxy)
} catch (e: Exception) {
    println("::warning::Kotlin error capture setup failed: " + e.javaClass.name + " " + e.message)
}

// Daca compilarea Kotlin pica, citeste logul daemonului Gradle si republica
// liniile de eroare ca adnotari ::error:: vizibile public.
val reportKotlinErrors = tasks.register("reportKotlinErrors") {
    doLast {
        try {
            val daemonDir = File(System.getProperty("user.home"), ".gradle/daemon")
            val logs = if (daemonDir.exists()) {
                daemonDir.walkTopDown()
                    .filter { it.isFile && it.name.startsWith("daemon-") && it.extension == "log" }
                    .sortedByDescending { it.lastModified() }
                    .take(2)
                    .toList()
            } else {
                emptyList()
            }
            val seenLines = mutableSetOf<String>()
            var printed = 0
            for (f in logs) {
                for (raw in f.readLines()) {
                    val t = raw.trim()
                    if ((t.contains(".kt:") || t.contains("Unresolved reference") ||
                            t.contains("Type mismatch") || t.contains("Redeclaration")) &&
                        printed < 20 && seenLines.add(t.take(300))
                    ) {
                        println("::error::" + t.take(300).replace("%", "%25").replace("\r", "%0D"))
                        printed++
                    }
                }
            }
            if (printed == 0) {
                println("::warning::no kotlin error lines in daemon logs: " + logs.map { it.path })
            }
        } catch (e: Exception) {
            println("::warning::reportKotlinErrors failed: " + e.javaClass.name + " " + e.message)
        }
    }
}
tasks.configureEach {
    if (name == "compileDebugKotlin") {
        finalizedBy(reportKotlinErrors)
    }
}
