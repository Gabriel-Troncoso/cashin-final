import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI
import java.net.HttpURLConnection
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

// AGP 9 trae Kotlin integrado: no hace falta el plugin org.jetbrains.kotlin.android.
plugins {
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
    alias(libs.plugins.googleServices)
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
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
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        manifestPlaceholders["appLabel"] = "@string/app_name"
    }

    flavorDimensions += "entorno"
    productFlavors {
        create("dev") {
            dimension = "entorno"
            applicationIdSuffix = ".dev"
            manifestPlaceholders["appLabel"] = "Cashin Dev"
        }
        create("prod") {
            dimension = "entorno"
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

room3 {
    schemaDirectory("$projectDir/schemas")
}

val locoApiKey = providers.gradleProperty("LOCO_API_KEY")
tasks.register("downloadLocaliseTranslations") {
    group = "localization"
    description = "Descarga desde Loco los recursos Android en español e inglés"
    notCompatibleWithConfigurationCache("Descarga y actualización manual de recursos")
    doLast {
        val clave = locoApiKey.orNull?.takeIf { it.isNotBlank() }
            ?: throw GradleException("Configura LOCO_API_KEY en ~/.gradle/gradle.properties.")
        val conexion = URI("https://localise.biz/api/export/archive/xml.zip?format=android").toURL()
            .openConnection() as HttpURLConnection
        conexion.setRequestProperty("Authorization", "Bearer $clave")
        conexion.connectTimeout = 15_000
        conexion.readTimeout = 30_000
        // Loco exporta el inglés de USA como values-en-rUS; en la app va en values-en.
        val destinos = mapOf("values-es" to "values", "values-en" to "values-en", "values-en-rUS" to "values-en")
        val descargas = mutableMapOf<String, ByteArray>()
        try {
            check(conexion.responseCode == 200) { "Loco devolvió HTTP ${conexion.responseCode}." }
            ZipInputStream(conexion.inputStream).use { zip ->
                generateSequence { zip.nextEntry }.forEach { entrada ->
                    val ruta = entrada.name.split('/')
                    val idioma = ruta.dropLast(1).lastOrNull()
                    val destino = destinos[idioma] ?: if (idioma == "values") "values" else null
                    if (!entrada.isDirectory && ruta.last() == "strings.xml" && destino != null) {
                        check(destino !in descargas) { "El archivo de Loco repite $destino." }
                        val datos = zip.readNBytes(2_000_001)
                        check(datos.size <= 2_000_000) { "El archivo de Loco supera el tamaño esperado." }
                        descargas[destino] = datos
                    }
                }
            }
        } finally {
            conexion.disconnect()
        }
        check(descargas.keys.containsAll(destinos.values)) { "Loco debe exportar español e inglés." }
        val parser = DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }.newDocumentBuilder()
        fun claves(datos: ByteArray): Set<String> {
            val xml = parser.parse(datos.inputStream()).documentElement
            check(xml.tagName == "resources") { "Loco devolvió un XML que no es de recursos Android." }
            return (0 until xml.childNodes.length).mapNotNull { i ->
                xml.childNodes.item(i).attributes?.getNamedItem("name")?.nodeValue
            }.toSet()
        }
        val base = claves(file("src/main/res/values/strings.xml").readBytes())
        check(claves(descargas.getValue("values")).containsAll(base)) {
            "La exportación en español está incompleta. Importa primero los recursos actuales en Loco."
        }
        check(claves(descargas.getValue("values-en")).isNotEmpty()) { "La exportación en inglés está vacía." }
        descargas.forEach { (carpeta, datos) ->
            val destino = file("src/main/res/$carpeta/strings.xml")
            destino.parentFile.mkdirs()
            destino.writeBytes(datos)
        }
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.room3.runtime)
    implementation(libs.sqlite.bundled)
    ksp(libs.room3.compiler)
    implementation(libs.ktor.core)
    implementation(libs.ktor.okhttp)
    implementation(libs.ktor.content.negotiation)
    implementation(libs.ktor.json)
    testImplementation(libs.coroutines.test)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit)
    androidTestImplementation(libs.androidx.test.junit)
    // Compose trae Espresso 3.5.0, que falla en el emulador con Android API 37.
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    debugImplementation(libs.compose.ui.test.manifest)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.config)
    implementation(libs.coroutines.play.services)
    implementation(libs.koin.androidx.compose)
    implementation(libs.androidx.work.runtime.ktx)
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
