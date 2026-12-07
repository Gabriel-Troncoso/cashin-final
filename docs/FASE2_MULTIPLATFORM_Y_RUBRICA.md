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
| `:app:testDevDebugUnitTest` | 175 pruebas, 0 fallos |
| `:app:assembleDevDebug` | Compila |
| `scripts/verificar_arquitectura.py` | 0 infracciones de dependencias |
| `:app:connectedDevDebugAndroidTest` (Pixel_6, Android API 37) | 7 de 7 aprobadas: Room 2 y pantallas 5 |
| App en emulador | Arranca con sesión, muestra Inicio en inglés y el mensaje de Remote Config. Con el perfil en $us, los montos se muestran convertidos; al guardar Bs en "Editar perfil" vuelven a Bs sin reiniciar |
| Loco | Español (Bolivia) e inglés (USA) con 609 de 609 textos. La exportación es idéntica a los `strings.xml` del proyecto |

Nota: Compose trae `espresso-core` 3.5.0, que en Android reciente falla con `NoSuchMethodException: InputManager.getInstance`. Por eso `androidApp/build.gradle.kts` fija `espresso-core` 3.7.0 para las pruebas instrumentadas.

## Cambios de esta revisión

- Se quitaron los desafíos: pantalla, ViewModel, casos de uso, repositorio, reglas, pruebas y la opción en Perfil. La pestaña Metas solo muestra metas.
- Se quitó la importancia de las categorías (servía para los desafíos). El reporte divide el gasto del mes solo en fijos y variables.
- Moneda: los datos se siguen guardando en bolivianos. Si el perfil está en dólares, `Formato` muestra los montos en $us con el tipo de cambio del día (Ktor, o el último guardado en Room) y convierte a bolivianos lo que se escribe en los campos de monto. Sin tipo de cambio, todo se muestra en Bs.
- En Firestore quedan la colección `desafio` y el campo `importancia` de datos anteriores; la app los ignora.
- Los textos que ya no se usan siguen en `strings.xml` (no dan error).

## Rúbrica de 100 puntos

| Criterio | Peso | Estado |
|---|---:|---|
| Design System | 5 | Tema y componentes propios en `designsystem/`. |
| Mockups Figma | 2 | Pendiente: agregar el link al README. |
| Clean Architecture | 20 | Capas data/domain/presentation en todas las funcionalidades y 0 infracciones. Detalle en [CLEAN_ARCHITECTURE.md](CLEAN_ARCHITECTURE.md). Detalles menores: 3 ViewModels usan utilidades de `designsystem`. |
| MVVM / MVI | 20 | Todas las pantallas usan `UiState` + `Event` + `Effect` en `state/`, `emitEvent` en el ViewModel y efectos de un solo uso con `SharedFlow`. Excepciones: `SesionViewModel` (solo observa la sesión) y los ViewModels de recordatorio y tipo de cambio. |
| Koin | 5 | Módulos `DataModule`, `DomainModule` y `PresentationModule`. La app arranca en el emulador. |
| Unidad e integración | 18 | 175 pruebas unitarias: casos de uso, reglas, conversión de moneda y 64 de ViewModels con fakes. Integración Ktor con OkHttp sin red (`TipoCambioKtorTest`, 5 pruebas). En emulador: Room 2 de 2 y pantallas Compose 5 de 5. |
| Firebase Remote Config | 5 | Parámetro `inicio_mensaje_cashi` publicado. Se comprobó en el emulador que el globo de Cashi en Inicio muestra el valor publicado. Si el valor está vacío, se usa el saludo de `strings.xml`. |
| Ktor REST / Room | 5 | Tipo de cambio con Ktor y caché en Room. Si el perfil está en dólares, todos los montos se muestran en $us con esa tasa. Pendiente mostrar en la demo la lectura sin conexión. |
| Notificaciones | 5 | Recordatorio diario con WorkManager. Pendiente mostrar la notificación en la demo. |
| Recursos con Localize | 5 | Español e inglés completos en Loco y en `values/` y `values-en/`. La tarea `downloadLocaliseTranslations` espera la carpeta `values-en`, pero Loco exporta `values-en-rUS`. |
| Demo de la app | 10 | Pendiente. |

## Comandos

```powershell
.\gradlew.bat :app:testDevDebugUnitTest :app:assembleDevDebug
.\gradlew.bat :app:connectedDevDebugAndroidTest
python scripts/verificar_arquitectura.py
```
