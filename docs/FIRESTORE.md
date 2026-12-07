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
