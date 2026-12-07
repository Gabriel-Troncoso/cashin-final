# Cashin — estructura Multiplatform y revisión de rúbrica

## Alcance y estructura

Partida `85ae0fa`, Categorías `bd9466f`. Referencia local revisada: proyecto hermano `CashIn`, con `shared`, `androidApp` e `iosApp`. El documento CONTEXTO_Cashin_Fase2_Arquitectura.md y los PDF de la materia no estaban disponibles en la copia inspeccionada.

- `androidApp/`: aplicación financiera Android existente. Su ruta Gradle sigue siendo `:app`, mediante projectDir en settings.gradle.kts.
- `shared/`: módulo Kotlin Multiplatform con Android, iosArm64 e iosSimulatorArm64; produce el framework estático Shared.
- `shared/src/commonMain/`: reglas de nombres de Categorías usadas por Android.
- `shared/src/androidMain/` e `iosMain/`: implementaciones de identificación de plataforma. Carpetas data/domain/presentation preparadas para migraciones posteriores.
- `commonTest`, `androidHostTest`, `androidDeviceTest` e `iosTest`: ubicaciones de pruebas por plataforma.
- `iosApp/`: host SwiftUI y proyecto Xcode basados en el anterior, identificador org.ucb.cashin.dev, sin equipo de firma configurado. La pantalla inicial informa que la migración está en curso.

La configuración Gradle de los destinos nuevos aún no se pudo verificar. La app financiera completa sigue implementada en Android; sus pantallas Compose Android, Firebase Android, Room y WorkManager no se trasladaron a commonMain. Los directorios preparados no equivalen a funciones migradas. No se copiaron los módulos de películas, criptomonedas o protobuf del ejemplo, porque no son funcionalidades de esta app.

Firebase Android se configura ahora en `androidApp/src/dev/google-services.json`, ignorado por Git. La clave Loco también debe permanecer fuera de Git.

## Verificación ejecutada

Compilación Kotlin JVM aislada del dominio, estado, eventos y ViewModel de Categorías con las clases reales del tema Android y modelos compilados. Ejecución JUnit 4.13.2: **8 pruebas aprobadas** (6 de Categorías y 2 de commonTest). Se usó el compilador disponible 2.4.10 y un R generado para esta verificación; no sustituye la compilación oficial Gradle 2.4.20, la resolución de variantes ni Kotlin/Native.

- Categorías: carga y orden, pestañas, duplicados, creación, archivado/restauración, importancia, errores y sesión ausente.
- commonTest: comparación de nombres con espacios/mayúsculas y límite de longitud. Se ejecutaron sobre JVM, no en iOS.
- `git diff --check`: sin errores.
- Gradle solicitado: testDevDebugUnitTest, shared:allTests, assembleDevDebug y connectedDevDebugAndroidTest. Bloqueado por permisos de archivo del wrapper y, usando un directorio temporal, por SocketException Operation not permitted al iniciar el daemon. No se ejecutó esa suite ni se generó un nuevo APK.
- La ejecución con permisos ampliados fue rechazada automáticamente por la política del entorno.
- No se revalidan aquí las 124 pruebas ni las 7 instrumentadas que se informaron del commit anterior. Las 130 anotaciones Test actuales en Android son un conteo de código, no un resultado de ejecución.
- `xcodebuild -list` terminó con error 74: Xcode 15.4 no admite el formato 77 del proyecto de referencia. El host requiere una versión compatible de Xcode (16 o posterior); iOS y simulador pendientes de compilación y ejecución.

## Rúbrica de 100 puntos

El mensaje del docente sustituye las pruebas UI por unidad e integración, y permite demostrar base de datos si no se usa REST. Hay Ktor además de Firestore. Esta tabla evalúa evidencia; la nota numérica corresponde al docente.

| Criterio | Peso | Estado y evidencia pendiente |
|---|---:|---|
| Design System | 5 | Tema y componentes compartidos en Android. Falta revisión visual en dispositivo; aún no compartidos con iOS. |
| Mockups Figma | 2 | Fuera del alcance acordado; no verificado. |
| Clean Architecture | 20 | Separación Android ampliada a todas las funcionalidades financieras: fuentes, implementaciones, contratos y casos de uso; ViewModels sin infraestructura. 0 infracciones de imports. Ver CLEAN_ARCHITECTURE.md. Pendientes APK y posible separación futura de DTO/entidades. |
| MVVM / MVI | 20 | ViewModels y estado observable presentes. Login con reductor; Categorías con eventos y estado. Falta evidencia de ejecución completa actual. |
| Koin | 5 | Módulos data/domain/presentation y registro de Categorías presentes. Falta confirmar arranque de la app tras los cambios de Gradle. |
| Unidad e integración | 18 | Revisión posterior de Clean Architecture: 133 pruebas unitarias aprobadas con compilación Kotlin/JUnit aislada. Falta suite oficial Gradle y ejecución instrumentada de Room en dispositivo. |
| Firebase Remote Config | 5 | Implementado con valores locales y caché. Falta demostrar un parámetro publicado que cambie la app. |
| Ktor REST / Room | 5 | Integrados tipo de cambio, caché y ajustes de recordatorio. Falta demostrar lectura online y lectura sin conexión en la app actual. |
| Notificaciones | 5 | Recordatorio interno y WorkManager integrados en Android. Falta observar entrega y permisos en dispositivo. iOS pendiente. |
| Recursos con Localize | 5 | Recursos y tarea de exportación de Loco presentes. Falta clave, sincronización y traducción completa. |
| Demo de la app | 10 | Pendiente nuevo APK y demostración en dispositivo tras esta migración. |

## Comandos de cierre desde la raíz

Windows:

```powershell
.\gradlew.bat :app:testDevDebugUnitTest :app:assembleDevDebug
.\gradlew.bat :app:connectedDevDebugAndroidTest
.\gradlew.bat :shared:allTests
```

macOS:

```sh
sh gradlew :app:testDevDebugUnitTest :app:assembleDevDebug
sh gradlew :app:connectedDevDebugAndroidTest
sh gradlew :shared:iosSimulatorArm64Test
```

Antes de continuar Registros: validar configuración KMP y APK Android, ejecutar las pruebas instrumentadas y abrir iosApp en una versión compatible de Xcode. Después migrar Anotar, Historial y formularios/detalle de Metas, un bloque por vez.

Actualización posterior: Registros, formularios/detalle de Metas y demás funcionalidades Android se separaron por capas. La evidencia y límites actuales están en [CLEAN_ARCHITECTURE.md](CLEAN_ARCHITECTURE.md).
