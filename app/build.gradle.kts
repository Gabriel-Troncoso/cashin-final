import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// AGP 9 trae Kotlin integrado: no hace falta el plugin org.jetbrains.kotlin.android.
plugins {
    alias(libs.plugins.googleServices)
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Claves locales (NO se suben a GitHub). Ver README → "Configurar local.properties".
val localProps = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
fun propLocal(nombre: String): String = localProps.getProperty(nombre, "").trim()

fun literalConfig(valor: String): String =
    "\"" + valor.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

// Cada variante activa Firebase solo con su propio archivo. Sin él conserva Supabase.
fun usaFirebase(entorno: String) = file("src/$entorno/google-services.json").isFile

tasks.matching { it.name.startsWith("process") && it.name.endsWith("GoogleServices") }.configureEach {
    enabled = usaFirebase(if (name.startsWith("processDev")) "dev" else "prod")
}

android {
    namespace = "org.ucb.cashin"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "org.ucb.cashin"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"

        manifestPlaceholders["appLabel"] = "@string/app_name"
    }

    flavorDimensions += "entorno"
    productFlavors {
        create("dev") {
            buildConfigField("boolean", "USA_FIREBASE", usaFirebase("dev").toString())
            dimension = "entorno"
            applicationIdSuffix = ".dev"
            manifestPlaceholders["appLabel"] = "Cashin Dev"
            for (campo in listOf("SUPABASE_URL", "SUPABASE_KEY", "GOOGLE_WEB_CLIENT_ID")) {
                buildConfigField("String", campo, literalConfig(propLocal("DEV_$campo")))
            }
        }
        create("prod") {
            buildConfigField("boolean", "USA_FIREBASE", usaFirebase("prod").toString())
            dimension = "entorno"
            for (campo in listOf("SUPABASE_URL", "SUPABASE_KEY", "GOOGLE_WEB_CLIENT_ID")) {
                buildConfigField("String", campo, literalConfig(propLocal(campo)))
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.config)
    implementation(libs.coroutines.play.services)
    implementation(libs.credentials)
    implementation(libs.credentials.google)
    implementation(libs.googleid)
    implementation(libs.koin.androidx.compose)
    // AndroidX + Compose
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    debugImplementation(libs.compose.ui.tooling)

    // Supabase (Auth, base de datos y funciones) + motor HTTP
    implementation(platform(libs.supabase.bom))
    implementation(libs.supabase.auth)
    implementation(libs.supabase.postgrest)
    implementation(libs.supabase.functions)
    implementation(libs.supabase.compose.auth) // HU-02: ingresar con Google
    implementation(libs.ktor.client.okhttp)
    implementation(libs.kotlinx.serialization.json)

    // Pruebas
    testImplementation(libs.junit)
}

// Muestra cada prueba en la terminal para la demostración.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
