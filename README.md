# Cashin

## Android Dev

- **Perfil → Tipo de cambio** consulta USD/BOB con Ktor. Presenta la fecha publicada por el proveedor y muestra un aviso al recurrir a la última tasa guardada en Room.
- **Perfil → Recordatorio diario** guarda los ajustes en Room y programa el aviso con WorkManager. Al abrir la versión nueva se importan los ajustes locales anteriores si existen.
- Para ejecutar las pruebas en Windows, usa `gradlew.bat :app:testDevDebugUnitTest`. Con un dispositivo conectado, usa `gradlew.bat :app:connectedDevDebugAndroidTest`.

### Traducciones

El idioma base está en `androidApp/src/main/res/values/strings.xml`. El recurso `values-en/strings.xml` incluye traducciones iniciales para el tipo de cambio, recordatorio, navegación y pantallas principales.

Para sincronizar Loco, importa el XML base al proyecto del equipo y configura una clave de exportación en `~/.gradle/gradle.properties` como `LOCO_API_KEY`. Ejecuta `gradlew.bat :app:downloadLocaliseTranslations`. La tarea comprueba que el ZIP tenga español e inglés antes de escribir los archivos.

Libreta digital de finanzas personales para Android. Puedes anotar gastos, ingresos, pagos esperados, metas de ahorro y deudas, y participar en desafíos semanales y mensuales. Cashi celebra tus rachas y logros.

> **Cashin no maneja dinero.** Solo guarda anotaciones: no hay saldos, cuentas ni transferencias.

Proyecto final de Programación Móvil.

## Diseño

Prototipo de las pantallas en Figma: [Cashin · Mockups](https://www.figma.com/proto/syDZtlctR6ON4SeF4QlCeR/html.to.design-%E2%80%94-by-%E2%80%B9div%E2%80%BARIOTS-%E2%80%94-Import-websites-to-Figma-designs--web-html-css---Comunidad-?node-id=0-1&t=EPwqtVIyU9rB0hPA-1)

---
## Stack

| Capa | Tecnología |
|---|---|
| App | Kotlin · Jetpack Compose (Material 3) · ViewModel + StateFlow · Navigation Compose |
| Datos | Firebase: Authentication (correo y contraseña), Cloud Firestore y Remote Config |
| Dependencias | Koin |
| Recordatorio | Notificación local diaria |

## Requisitos

- **Android Studio** reciente (con soporte para AGP 9.1) y **JDK 17 o 21** (el que trae Android Studio sirve).
- Un emulador o celular con **Android 8.0 (API 26)** o superior.
- El archivo `google-services.json` del proyecto Firebase `cashin-mobile` (pídelo al equipo; no se sube a Git).

## Primeros pasos

1. Clona el repositorio y ábrelo en Android Studio.
2. Copia `google-services.json` en `androidApp/src/dev/` (y en `androidApp/src/prod/` si vas a usar esa variante).
3. Espera el **Gradle Sync**.
4. En **Build Variants**, selecciona `devDebug` y ejecuta el módulo **app**.

| Variante | ID de aplicación | Archivo de Firebase |
|---|---|---|
| `dev` | `org.ucb.cashin.dev` | `androidApp/src/dev/google-services.json` |
| `prod` | `org.ucb.cashin` | `androidApp/src/prod/google-services.json` |

La configuración de Firestore y Remote Config está en [`docs/FIRESTORE.md`](docs/FIRESTORE.md).

### Comandos útiles

```bash
./gradlew :app:assembleDevDebug
./gradlew :app:testDevDebugUnitTest
```

## Arquitectura por funcionalidad

Ver [CLEAN_ARCHITECTURE.md](docs/CLEAN_ARCHITECTURE.md) para las capas, contratos, casos de uso y comprobaciones de dependencias.
