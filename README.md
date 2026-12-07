# Cashin

Libreta digital de finanzas personales para Android. Puedes anotar gastos, ingresos, pagos esperados, metas de ahorro y deudas, y participar en desafíos semanales y mensuales. Cashi celebra tus rachas y logros.

> **Cashin no maneja dinero.** Solo guarda anotaciones: no hay saldos, cuentas ni transferencias.

Proyecto del Taller de Sistemas de Información · Equipo: Dabner · Andy · Carlos.

 **Antes de programar, lee [`docs/CASHIN_MAESTRO.md`](docs/CASHIN_MAESTRO.md)** (stack, arquitectura, reglas y base de datos).

---
## Stack

| Capa | Tecnología |
|---|---|
| App | Kotlin · Jetpack Compose (Material 3) · MVVM con ViewModel + StateFlow · Navigation Compose |
| Backend | Supabase: PostgreSQL + RLS, Auth y funciones SQL (no hay servidor propio) |
| Cliente | supabase-kt (auth, postgrest, functions) + Ktor OkHttp · kotlinx.serialization |
| Desafíos | Reglas en Kotlin, con límites de gasto basados en promedios del historial |

## Requisitos

- **Android Studio** reciente (con soporte para AGP 9.1) y **JDK 17 o 21** (el que trae Android Studio sirve).
- Un emulador o celular con **Android 8.0 (API 26)** o superior.
- Las claves de Supabase (te las pasa Andy).

## Primeros pasos

```bash
git clone https://github.com/Andres004/Taller-Cashin.git
cd Taller-Cashin
cp local.properties.example local.properties   # en Windows: copy local.properties.example local.properties
```

1. Abre `local.properties` y configura las claves de la variante que vas a usar.
2. Abre la carpeta en Android Studio → espera el **Gradle Sync**.
3. En **Build Variants**, selecciona `prodDebug` o `devDebug` y ejecuta el módulo **app**.

| Variante | ID de aplicación | Propiedades locales |
|---|---|---|
| `prod` | `org.ucb.cashin` | `SUPABASE_URL`, `SUPABASE_KEY`, `GOOGLE_WEB_CLIENT_ID` |
| `dev` | `org.ucb.cashin.dev` | `DEV_SUPABASE_URL`, `DEV_SUPABASE_KEY`, `DEV_GOOGLE_WEB_CLIENT_ID` |

`dev` usa sus propias propiedades para evitar acceder por defecto al backend de producción. El ingreso con Google requiere registrar el ID de aplicación y la firma de la variante que se instalará.

Si falta `local.properties`, la app abre igual y muestra en pantalla qué configurar.

> Supabase ya está configurado; la guía de referencia es [`docs/SUPABASE.md`](docs/SUPABASE.md).

La variante con Firebase y el procedimiento de importación se documentan en [`docs/FIRESTORE.md`](docs/FIRESTORE.md).
>
> Tablero del equipo: [Trello](https://trello.com/b/8wOuJi2k/cashin-taller-de-sistemas-de-informaci%C3%B3n) · Guía del sprint actual: [`docs/sprints/`](docs/sprints/).

### Comandos útiles

```bash
./gradlew :app:assembleDevDebug :app:assembleProdDebug
./gradlew :app:testProdDebugUnitTest
```

## Estructura

```
app/src/main/java/org/ucb/cashin/
├── CashinApp.kt · MainActivity.kt
├── di/            Koin registra AppContainer y LoginViewModel. Otras pantallas usan fabricaDe { }
├── navigation/    Rutas, CashinRaiz (sesión → login o app), AuthNavHost, PrincipalNavHost (barra inferior)
├── model/         Una data class por tabla y vista de la BD + enums + ErrorApp
├── data/          Repositorios (uno por módulo). Todos usan llamada { } → Result<T>
├── ui/
│   ├── theme/       Colores, tipografía (Poppins), formas y espacios
│   ├── components/  Botones, campos, tarjetas, avatar, estados, selector de categoría...
│   ├── auth/        Login con MVI (intenciones, reductor, estado), crear cuenta y recuperar contraseña
│   ├── inicio/      Splash e Inicio (bienvenida por ahora)
│   ├── registros/   Anotar e Historial (marcadores → Sprint 2)
│   ├── metas/ · perfil/ · categorias/ · planificados/ · desafios/ · deudas/
└── util/          Formato (Bs, fechas en hora de Bolivia), Validaciones, serializadores
supabase/
├── migrations/    001_esquema.sql · 002_rls.sql  (fuente de verdad de la BD)
├── tests/         Pruebas de RLS para PostgreSQL local
└── seed/          demo_historial.sql (datos de demostración)
docs/              CASHIN_MAESTRO.md · SUPABASE.md
```

## Qué incluye la base (Sprint 1)

- ✅ Proyecto Android limpio (sin KMP ni iOS), dependencias y claves por `local.properties`.
- ✅ Base de datos completa con RLS, validaciones, XP y racha automáticos, vistas de totales (probada).
- ✅ Crear cuenta, iniciar sesión, recuperar contraseña con código y cerrar sesión.
- ✅ Tema de Cashin, componentes reutilizables, avatar en 4 poses y barra inferior con 5 pestañas.
- ✅ Modelos de todas las tablas, formato de montos `Bs 1.250,50` y manejo de errores en español.
- ⏳ Ingreso con Google → Sprint 3 (HU-02). El botón ya está en el login.

## Cómo trabajamos

1. Toma una tarjeta de Trello y muévela a **En curso**.
2. Crea tu rama desde `main`: `feature/HU-06-anotar-gasto`.
3. Commits en español: `feat(registros): formulario de gasto rápido`.
4. Abre un **pull request** (la plantilla trae el checklist) y pide revisión. Nadie sube directo a `main`.

Detalle completo en el Maestro §10.
