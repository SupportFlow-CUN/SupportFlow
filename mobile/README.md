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