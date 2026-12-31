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

## Gestión de solicitudes (Issue #12)

- Cambio de estado desde el detalle de la solicitud.
- Registro de notas de seguimiento.
- Gestión disponible para técnicos autorizados y administradores.
- Consulta de solo lectura para solicitantes.
- Solicitudes cerradas de solo lectura para todos los roles: no permiten cambios de estado ni nuevas notas (ajuste a la regla de la API del PR #43).
- Validación de transiciones de estado.
- Actualización del historial con responsable y fecha.
- Manejo de errores y prevención de envíos simultáneos.

### Endpoint utilizado

- PATCH /api/tickets/{id}

### Resultados de validación

Fecha: 30 de diciembre de 2026.

| Tipo de prueba | Ejecutadas | Fallos | Éxito |
|---|---:|---:|---:|
| Unitarias | 19 | 0 | 100% |
| Instrumentadas | 27 | 0 | 100% |
| Total | 46 | 0 | 100% |

Se verificaron funcionalmente los permisos del solicitante,
técnico y administrador, los cambios de estado y el registro
de notas en el historial mediante el emulador Android.

### Mejora adicional: manejo de sesión vencida (HTTP 401)

- Redirección automática al inicio de sesión.
- Mensaje informativo de sesión vencida.
- Limpieza de datos de la sesión anterior.
- Diferenciación entre errores 401, 403 y de conexión.
- Validación mediante reinicio del backend y emulador Android.
- Incorporación de 3 pruebas unitarias y 6 instrumentadas.

Resultados de validación después de incorporar la mejora:

| Tipo de prueba | Aprobadas | Fallos | Éxito |
|---|---:|---:|---:|
| Unitarias | 22 | 0 | 100% |
| Instrumentadas | 33 | 0 | 100% |
| Total | 55 | 0 | 100% |

### Ajuste de revisión del PR #45

Fecha: 31 de diciembre de 2026.

- Bloqueo de edición y registro de notas en solicitudes cerradas.
- Consulta de solo lectura para todos los roles.
- Actualización de las pruebas unitarias e instrumentadas.
- Compatibilidad con la nueva regla de la API del PR #43.

| Tipo de prueba | Aprobadas | Fallos |
|---|---:|---:|
| Unitarias | 29 | 0 |
| Instrumentadas | 33 | 0 |
| Total | 62 | 0 |

Resultado: 100% de pruebas aprobadas.
