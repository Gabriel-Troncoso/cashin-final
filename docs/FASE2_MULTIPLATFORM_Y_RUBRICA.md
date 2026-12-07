# Cashin — estructura y estado de la rúbrica

Última revisión: 7 de diciembre de 2026, rama `Fix/Arquitectura`.

## Estructura

- `androidApp/`: la app Android (módulo Gradle `:app`). Cada funcionalidad tiene `data/`, `domain/` y `presentation/` (`screen/`, `viewmodel/`, `state/`).
- `shared/`: módulo Kotlin Multiplatform. Por ahora solo comparte `ValidacionCategoria`.
- `iosApp/`: host SwiftUI. No se compiló en esta revisión.
- Firebase usa `androidApp/src/dev/google-services.json`, que está ignorado por Git. La clave de Loco va en `~/.gradle/gradle.properties`, fuera del repositorio.

## Verificación ejecutada

| Qué | Resultado |
|---|---|
| `:app:testDevDebugUnitTest` | 199 pruebas, 0 fallos |
| `:app:assembleDevDebug` | Compila |
| `scripts/verificar_arquitectura.py` | 0 infracciones de dependencias |
| `:app:connectedDevDebugAndroidTest` (Pixel_6, Android API 37) | 7 de 7 aprobadas: Room 2 y pantallas 5 |
| App en emulador | Arranca con sesión, muestra Inicio en inglés y el mensaje de Remote Config |
| Loco | Español (Bolivia) e inglés (USA) con 609 de 609 textos. La exportación es idéntica a los `strings.xml` del proyecto |

Nota: Compose trae `espresso-core` 3.5.0, que en Android reciente falla con `NoSuchMethodException: InputManager.getInstance`. Por eso `androidApp/build.gradle.kts` fija `espresso-core` 3.7.0 para las pruebas instrumentadas.

## Rúbrica de 100 puntos

| Criterio | Peso | Estado |
|---|---:|---|
| Design System | 5 | Tema y componentes propios en `designsystem/`. |
| Mockups Figma | 2 | Pendiente: agregar el link al README. |
| Clean Architecture | 20 | Capas data/domain/presentation en todas las funcionalidades y 0 infracciones. Detalle en [CLEAN_ARCHITECTURE.md](CLEAN_ARCHITECTURE.md). Detalles menores: 3 ViewModels usan utilidades de `designsystem`. |
| MVVM / MVI | 20 | Todas las pantallas usan `UiState` + `Event` + `Effect` en `state/`, `emitEvent` en el ViewModel y efectos de un solo uso con `SharedFlow`. Excepciones: `SesionViewModel` (solo observa la sesión) y los ViewModels de recordatorio y tipo de cambio. |
| Koin | 5 | Módulos `DataModule`, `DomainModule` y `PresentationModule`. La app arranca en el emulador. |
| Unidad e integración | 18 | 199 pruebas unitarias: casos de uso, reglas y 66 de ViewModels con fakes. Integración Ktor con OkHttp sin red (`TipoCambioKtorTest`, 5 pruebas). En emulador: Room 2 de 2 y pantallas Compose 5 de 5. |
| Firebase Remote Config | 5 | Parámetro `inicio_mensaje_cashi` publicado. Se comprobó en el emulador que el globo de Cashi en Inicio muestra el valor publicado. Si el valor está vacío, se usa el saludo de `strings.xml`. |
| Ktor REST / Room | 5 | Tipo de cambio con Ktor y caché en Room. Pendiente mostrar en la demo la lectura sin conexión. |
| Notificaciones | 5 | Recordatorio diario con WorkManager. Pendiente mostrar la notificación en la demo. |
| Recursos con Localize | 5 | Español e inglés completos en Loco y en `values/` y `values-en/`. La tarea `downloadLocaliseTranslations` espera la carpeta `values-en`, pero Loco exporta `values-en-rUS`. |
| Demo de la app | 10 | Pendiente. |

## Comandos

```powershell
.\gradlew.bat :app:testDevDebugUnitTest :app:assembleDevDebug
.\gradlew.bat :app:connectedDevDebugAndroidTest
python scripts/verificar_arquitectura.py
```
