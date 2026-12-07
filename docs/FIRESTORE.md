# Cashin en Cloud Firestore

El proyecto de Firebase de la app móvil es [cashin-mobile](https://console.firebase.google.com/project/cashin-mobile/overview). La base de datos predeterminada usa la edición Standard en São Paulo. La app usa el catálogo de versiones, el módulo `app`, Koin y los repositorios existentes.

## Configurar Android

| Variante | Paquete | Archivo |
| --- | --- | --- |
| dev | `org.ucb.cashin.dev` | `app/src/dev/google-services.json` |
| prod | `org.ucb.cashin` | `app/src/prod/google-services.json` |

Descarga el archivo desde **Configuración del proyecto → General → Tus apps**. El cliente dev ya está registrado. Para activar la variante prod, registra primero su paquete y usa el JSON de esa app. Sin el JSON de su variante, el binario usa la configuración de Supabase de `local.properties`.

Correo y contraseña están habilitados. Firebase envía un enlace de recuperación por correo. Para Google, habilita el proveedor en **Authentication → Método de acceso**, añade el SHA-1 del certificado de la variante y vuelve a descargar el JSON. Este debe contener el cliente web OAuth que genera `default_web_client_id`.

## Activar la conexión

Las cuentas y los datos se crean desde cero en Firebase. Las reglas de `firestore.rules` están publicadas en `cashin-mobile`. Prueba la variante `devDebug` en Android Studio. Crea una cuenta nueva, confirma el correo, guarda un registro y vuelve a iniciar sesión para verificar que aparezca. Repite con otra cuenta para comprobar que cada una solo pueda consultar sus datos.

Los montos se conservan con precisión decimal. Las colecciones se guardan bajo `cashin/{uid}` y mantienen los nombres de las tablas de origen. Las operaciones que cambian varios documentos comparten una transacción. Las reglas aíslan las cuentas. Los cálculos de XP y rachas y las validaciones de negocio se ejecutan en el cliente Android en esta integración, por lo que las escrituras directas del titular no tienen todas las restricciones de PostgreSQL. La paridad con esas restricciones en servidor sigue pendiente antes del cambio a producción.

## Remote Config

El parámetro string `inicio_mensaje_cashi` permite cambiar el mensaje de Cashi en Inicio. Se declara con valor vacío en `app/src/main/res/xml/remote_config_defaults.xml`, para que la app utilice el saludo traducible de `strings.xml` hasta que haya un mensaje remoto.

En Firebase Console abre Remote Config dentro de `cashin-mobile`, crea el parámetro con un mensaje de prueba y publica los cambios. Al volver a Inicio, el ViewModel descarga y activa el mensaje. La celebración de nivel conserva su prioridad sobre el saludo.

En compilaciones debug se permite consultar al abrir Inicio para facilitar la demostración. En release el intervalo mínimo es una hora. Si falla la descarga, se conserva el valor previamente activado o el saludo local.

## Mostrar pruebas unitarias

Desde la raíz de `cashin-final`, Node.js 18 o superior permite ejecutar `npm test` sin instalar paquetes. El comando inicia Gradle, colorea cada resultado y devuelve un código de error si falla Gradle o alguna prueba. El resumen aprobado requiere que se haya ejecutado al menos una prueba.

También puedes ejecutar Gradle directamente:

```sh
sh gradlew :app:testDevDebugUnitTest --rerun-tasks --console=plain
```

Cada prueba aparece en la terminal con su resultado. El informe HTML se genera en `app/build/reports/tests/testDevDebugUnitTest/index.html`. Para ejecutar solamente MVI Login:

```sh
sh gradlew :app:testDevDebugUnitTest --tests "org.ucb.cashin.ui.auth.LoginReducerTest" --rerun-tasks --console=plain
```
