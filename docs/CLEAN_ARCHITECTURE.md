# Separación por funcionalidad

La referencia es la estructura del proyecto hermano CashIn. La aplicación financiera Android se organiza en `androidApp/src/main/java/org/ucb/cashin/<funcionalidad>/`.

| Carpeta | Responsabilidad |
|---|---|
| `data/datasource` | Firebase, Firestore, Remote Config, Room o Ktor. Conserva las transacciones existentes. |
| `data/repository` | Implementaciones de los contratos del dominio. Delega la persistencia en las fuentes de datos. |
| `domain/repository` | Interfaces que necesita la aplicación, sin dependencias de Firebase, Android, Ktor, Room o Koin. |
| `domain/usecase` | Operaciones de la aplicación. Las clases `*UseCases` reúnen las operaciones que se inyectan juntas; cada operación tiene su clase invocable. |
| `presentation/screen` | Composables y callbacks de pantalla. |
| `presentation/viewmodel` | Estado observable y coordinación de las acciones de pantalla. |
| `presentation/state` | Estados/eventos extraídos; algunos estados pequeños siguen junto a su ViewModel. |

Bloques separados: Auth, Categorías, Registros (Anotar e Historial), Metas (lista, formulario y detalle), Perfil, Deudas, Desafíos, Planificados, Inicio, Reportes, Configuración, Recordatorio y Tipo de cambio. Racha consume los casos de uso de Perfil. El tema y componentes comunes permanecen en Design System; navegación y DI son puntos de composición.

Los modelos y reglas compartidos entre funcionalidades permanecen en `model/` y `reglas/`. Los modelos serializables siguen compartiendo su representación de persistencia; una futura evolución puede separar DTO y entidades cuando cambie el esquema. La migración de estas funcionalidades a commonMain e iOS es un trabajo distinto y aún pendiente.

## Flujo de una edición de meta

NuevaMetaScreen → NuevaMetaViewModel → operación actualizar de MetaUseCases → MetaRepository (contrato) → MetaRepositoryImpl → MetaFirestoreDataSource → infraestructura Firestore.

El ViewModel no instancia Firebase ni conoce la implementación. En las pruebas, MetaRepository se reemplaza por un repositorio falso. El mismo formulario mantiene los datos introducidos si falla el guardado.

## Inyección

- DataModule registra fuentes e implementaciones contra los contratos.
- DomainModule registra los casos de uso y agrupaciones.
- PresentationModule crea los ViewModels.
- El recordatorio nativo y la renovación de desafíos están detrás de puertos del dominio; los ViewModels no reciben servicios de infraestructura.

## Comprobaciones

`python3 scripts/verificar_arquitectura.py` comprueba que el dominio no importe infraestructura ni presentación, y que los ViewModels no importen fuentes de datos o servicios Android de persistencia/notificación. Es una comprobación de imports, no una demostración exhaustiva de Clean Architecture.

La compilación oficial continúa siendo `:app:testDevDebugUnitTest` y `:app:assembleDevDebug`. La verificación Kotlin/JUnit aislada usa R generado y compilador 2.4.10 disponible localmente; no prueba los plugins Gradle, el APK, las variantes, Room generado ni Kotlin/Native.

## Resultado de esta revisión

- Compilación Kotlin aislada de todas las fuentes main Android y test: sin errores, con advertencias. Incluye los módulos DI, fuentes Firestore y pantallas Compose. Usa dependencias locales, R/BuildConfig generados y Kotlin 2.4.10.
- JUnit 4.13.2: **133 pruebas unitarias aprobadas**, incluidas las nuevas pruebas de creación/edición de Metas y edición/eliminación de Registros.
- Comprobación de imports: **0 infracciones**; diff sin errores de espacios.
- Pendiente: compilación oficial Gradle/APK, pruebas instrumentadas y demo en dispositivo. No se afirma que estas 133 pruebas hayan corrido mediante Gradle ni sobre iOS.

La separación por capas de los bloques Android listados ya está aplicada. Para la rúbrica hay evidencia de contratos, implementaciones, fuentes y casos de uso con pruebas falsas; la calificación final de Clean Architecture debe considerar también que los modelos serializables siguen compartidos y que falta verificar el nuevo APK.
