# SupportFlow móvil

Aplicación Android en Kotlin y Jetpack Compose. Requiere Android 8.0 (API 26) o superior.

## Ejecutar

1. Desde la raíz del repositorio, inicia el backend: `docker compose up -d --build --wait`.
2. Abre la carpeta `mobile` en Android Studio y espera la sincronización de Gradle.
3. Elige un dispositivo y pulsa **Run**.

## Dirección del servidor

Se cambia en **Configurar servidor**, en la pantalla de inicio de sesión.

| Dispositivo | Dirección |
|---|---|
| Emulador | `http://10.0.2.2:3000` (predeterminada) |
| Celular por USB | `http://localhost:3000`, después de ejecutar `adb reverse tcp:3000 tcp:3000` |

HTTP solo se permite en la versión debug. La versión release exige HTTPS.

## Pruebas y APK

Desde `mobile`, en Git Bash:

```bash
./gradlew testDebugUnitTest assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Listado y detalle de solicitudes (Issue #10)

- Consulta de solicitudes reales mediante la API REST.
- Listado de solicitudes en HomeScreen.kt.
- Actualización manual del listado.
- Estados de carga, error y lista vacía.
- Consulta del detalle y del historial de actividad.
- Manejo de errores de conexión y opción de reintentar.
- Sincronización de datos entre la aplicación móvil y web.

### Endpoints utilizados

- GET /api/tickets
- GET /api/tickets/{id}

### Validación automatizada

Desde la carpeta mobile:

```bash
./gradlew testDebugUnitTest assembleDebug
./gradlew connectedDebugAndroidTest
```

Resultados obtenidos el 30 de diciembre de 2026:

| Tipo de prueba | Ejecutadas | Aprobadas | Fallos |
|---|---:|---:|---:|
| Unitarias | 10 | 10 | 0 |
| Instrumentadas | 15 | 15 | 0 |
| Total | 25 | 25 | 0 |

Las pruebas instrumentadas se ejecutaron en el emulador SupportFlow-Test con Android 15.

### Validación funcional

- Inicio de sesión y consulta de lista vacía.
- Creación y visualización de solicitudes.
- Consulta del detalle e historial.
- Sincronización entre web y móvil.
- Simulación de interrupción del servidor y recuperación del servicio sin pérdida de solicitudes.

La modificación del estado y el registro de notas desde la aplicación móvil corresponden al Issue #12.
