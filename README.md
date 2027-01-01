# SupportFlow – Sistema de Gestión de Soporte Técnico

**Versión 2.0.0 – Proyecto ACA de Calidad de Software**

## Descripción

SupportFlow es un sistema multiplataforma diseñado para registrar, gestionar y realizar seguimiento de las solicitudes de soporte tecnológico dentro de una institución educativa.

El proyecto parte del código base de TechDesk y se adapta para la evaluación y aplicación de buenas prácticas de calidad de software, seguridad, pruebas y trabajo colaborativo.

La versión 2 incorpora un backend desarrollado en Python con FastAPI, una aplicación web, una aplicación de escritorio, una aplicación móvil para Android y una base de datos SQLite.

La versión anterior, desarrollada con Node.js, se conserva en el tag `v1.0.0`.

## Tecnologías utilizadas

| Componente | Tecnología |
| --- | --- |
| Frontend | HTML5, CSS3 y JavaScript |
| Backend | Python 3.12 y FastAPI |
| Servidor | Uvicorn |
| Base de datos | SQLite |
| Comunicación | API REST y JSON |
| Aplicación de escritorio | Java 21 y Swing |
| Aplicación móvil | Kotlin y Jetpack Compose (Android 8.0 o superior) |
| Gestión de dependencias | uv |
| Pruebas automatizadas | Pytest y pytest-cov |
| Análisis de código | Ruff |
| Control de versiones | Git |
| Repositorio | GitHub |
| Contenedores | Docker |
| Integración continua | GitHub Actions |
| Entorno de desarrollo | Visual Studio Code y Android Studio |
| Arquitectura | Cliente-servidor de tres capas |

## Requisitos

- Python 3.12 o superior.
- Gestor de dependencias uv.
- Java 21 o superior.
- Git.
- Visual Studio Code o un editor de código.
- Un navegador web actualizado.
- Docker Desktop (para la ejecución mediante contenedores).
- Android Studio (solo para compilar la aplicación móvil).

SQLite no requiere configurar un servidor de base de datos externo.

## Clonar el repositorio

Los integrantes autorizados deben ejecutar:

```bash
git clone https://github.com/SupportFlow-CUN/SupportFlow.git
cd SupportFlow
git switch develop
```

## Descargar los ejecutables

La página de [Releases](https://github.com/SupportFlow-CUN/SupportFlow/releases) contiene los tres archivos:

| Archivo | Uso |
| --- | --- |
| `SupportFlow-Windows.zip` | Descomprimir y abrir `SupportFlow.exe`. Incluye Java |
| `SupportFlowDesktop.jar` | `java -jar SupportFlowDesktop.jar`. Requiere Java 21 |
| `SupportFlow-Android.apk` | Instalar en un emulador o celular con Android 8.0 o superior |

Las aplicaciones de escritorio y móvil necesitan el servidor activo.

## Ejecutar el servidor y la aplicación web

La forma más sencilla es con Docker Desktop, desde la carpeta principal del proyecto:

```bash
docker compose up -d --build --wait
```

Abrir http://localhost:3000. Para detenerla, ejecutar `docker compose down`, que conserva los datos.

### Sin Docker

Desde la carpeta principal del proyecto:

```bash
cd backend
uv sync --locked
uv run uvicorn app.main:app --host 127.0.0.1 --port 3000
```

Abrir en el navegador:

http://127.0.0.1:3000

Mantener la terminal abierta mientras se utiliza el sistema. Para detener el servidor, presionar Ctrl+C.

## Ejecutar la aplicación de escritorio

Con el servidor FastAPI activo, abrir una segunda terminal desde la carpeta principal del proyecto y ejecutar:

```bash
mkdir -p desktop/build
javac -encoding UTF-8 -d desktop/build desktop/src/techdesk/*.java
java -cp desktop/build techdesk.TechDeskDesktop
```

En la pantalla de inicio de sesión, configurar la dirección del servidor:

http://127.0.0.1:3000

Las instrucciones adicionales de compilación se encuentran en [desktop/README.md](desktop/README.md).

## Ejecutar la aplicación móvil

Con el servidor activo, abrir la carpeta `mobile` en Android Studio y pulsar **Run**, o instalar el APK.

| Dispositivo | Dirección del servidor |
| --- | --- |
| Emulador | `http://10.0.2.2:3000` (predeterminada) |
| Celular por USB | `http://localhost:3000`, después de ejecutar `adb reverse tcp:3000 tcp:3000` |

Las instrucciones adicionales se encuentran en [mobile/README.md](mobile/README.md).

## Usuarios de demostración

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | admin@techdesk.test | DemoAdmin123 |
| Técnico | tecnico@techdesk.test | DemoTec123 |
| Solicitante | docente@techdesk.test | DemoDoc123 |

Estas cuentas son ficticias y se conservan del código base para realizar pruebas académicas.

La base de datos se genera automáticamente en `data/supportflow.sqlite` al iniciar el servidor por primera vez con la configuración predeterminada.

Cada integrante tendrá su propia base de datos local de demostración. El archivo de datos no se comparte mediante GitHub.

## Funcionalidades

- Autenticación y acceso según el rol del usuario.
- Registro de solicitudes de soporte técnico.
- Clasificación por categoría, ubicación y prioridad.
- Consulta y filtrado de solicitudes.
- Asignación de solicitudes a técnicos.
- Gestión de estados.
- Registro de notas e historial de seguimiento.
- Indicadores de solicitudes.
- Bloqueo temporal después de cinco intentos fallidos de inicio de sesión.
- Integración entre las aplicaciones web, de escritorio y móvil.

## Arquitectura del sistema

El sistema utiliza una arquitectura cliente-servidor de tres capas:

- Presentación: aplicación web, aplicación de escritorio y aplicación móvil.
- Lógica de negocio: backend Python con FastAPI y API REST.
- Persistencia: base de datos SQLite.

Los clientes se comunican con la API REST para consultar y gestionar la información almacenada en el servidor.

## Estructura del proyecto

- `web/`: código fuente de la aplicación web.
- `backend/app/main.py`: punto de entrada de FastAPI.
- `backend/app/routers/`: rutas de la API REST.
- `backend/app/services/`: lógica de negocio.
- `backend/app/repositories/`: acceso a los datos.
- `backend/app/schemas/`: esquemas y validación de datos.
- `backend/app/core/`: configuración, seguridad y base de datos.
- `backend/tests/`: pruebas automatizadas del backend.
- `backend/pyproject.toml`: configuración y dependencias del backend.
- `backend/uv.lock`: archivo de bloqueo de dependencias.
- `database/schema.sql`: estructura de tablas y relaciones.
- `desktop/`: código fuente y cliente Java.
- `mobile/`: código fuente y pruebas de la aplicación Android.
- `docs/`: diagramas UML, informes ISO, pruebas y métricas.
- `data/`: almacenamiento local de la base de datos.
- `.github/`: integración continua y publicación de los ejecutables.
- `.gitignore`: exclusión de archivos locales y temporales.

## API principal

| Método | Ruta | Funcionalidad |
| --- | --- | --- |
| POST | /api/login | Autenticación |
| POST | /api/logout | Cierre de sesión |
| GET | /api/me | Perfil autenticado |
| GET | /api/tickets | Consultar solicitudes |
| POST | /api/tickets | Registrar solicitud |
| GET | /api/tickets/{id} | Consultar detalle e historial |
| PATCH | /api/tickets/{id} | Actualizar solicitud |
| GET | /api/technicians | Consultar técnicos |
| GET | /api/health | Verificar estado del servidor |

Las rutas protegidas requieren el encabezado `Authorization: Bearer <token>`. Las solicitudes y respuestas utilizan formato JSON.

## Pruebas de software

Desde la carpeta principal del proyecto:

```bash
cd backend
uv sync --locked
uv run ruff check .
uv run pytest --cov=app --cov-fail-under=80
```

Las pruebas utilizan bases de datos SQLite temporales e independientes para evitar afectar la información local.

La cobertura mínima requerida para el backend es del 80 %.

Las pruebas de la aplicación móvil se ejecutan desde `mobile`; las instrumentadas requieren un emulador abierto:

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

La validación funcional contempla los tres roles de usuario en las aplicaciones web y de escritorio, así como la sincronización de solicitudes mediante FastAPI.

Las instrucciones de la prueba automatizada del cliente Java se encuentran en [desktop/README.md](desktop/README.md).

## Documentación de calidad

| Documento | Contenido |
| --- | --- |
| [Diagramas UML](docs/uml/README.md) | Casos de uso, clases, componentes, secuencia y despliegue |
| [Código limpio e ISO 25010](docs/iso/informe-codigo-limpio-iso25010.md) | Evaluación de los cuatro componentes |
| [ISO 9001](docs/iso/iso-9001.md) | Gestión de la calidad en el proceso |
| [ISO 27001](docs/iso/iso-27001.md) | Riesgos y controles de seguridad |
| [ISO 29119](docs/pruebas/plan-pruebas-supportflow.md) | Plan, casos, defectos y resultados de pruebas |
| [Métricas](docs/metricas/reporte-metricas.md) | Proyecto, proceso y producto, con la comparación entre v1 y v2 |
| [Métricas de la v1](docs/metricas/v1-pruebas.txt) | Pruebas y cobertura del caso base |

## Trabajo colaborativo

- `main`: versión estable. Conserva la v1 hasta terminar la v2.
- `develop`: integra el trabajo de la v2.
- `feature/NUMERO-descripcion`: una rama por cada issue.

Las tareas se gestionan en el [tablero Kanban](https://github.com/orgs/SupportFlow-CUN/projects/1).

### Preparar el entorno

Requiere Git y Docker Desktop.

```bash
git clone https://github.com/SupportFlow-CUN/SupportFlow.git
cd SupportFlow
git switch develop
docker compose up -d --build --wait
```

La aplicación web queda disponible en http://localhost:3000. Para detenerla, ejecutar `docker compose down`.

### Trabajar en un issue

1. Mover la tarjeta a **In progress** y crear la rama:

```bash
git switch develop
git pull --ff-only
git switch -c feature/NUMERO-descripcion
```

2. Subir los cambios y abrir un Pull Request hacia `develop`:

```bash
git add .
git commit -m "Descripcion del cambio"
git push -u origin HEAD
gh pr create --base develop --title "Titulo del cambio" --body "Relacionado con #NUMERO"
```

3. Mover la tarjeta a **In review** y solicitar la revisión de otro integrante.
4. Hacer el merge con el CI en verde y la aprobación.
5. Cerrar el issue y verificar que la tarjeta esté en **Done**.

### Verificar el backend

Requiere [uv](https://docs.astral.sh/uv/).

```bash
uv run --directory backend ruff check .
uv run --directory backend pytest --cov=app --cov-fail-under=80
```

## Seguridad

El sistema tiene fines académicos. No se deben utilizar datos personales ni credenciales reales.

No publicar el servidor directamente en Internet sin implementar HTTPS, retirar las cuentas de demostración y resolver los pendientes descritos en el [informe ISO 27001](docs/iso/iso-27001.md).

## Estado del proyecto

- [x] Backend y API REST.
- [x] Base de datos SQLite.
- [x] Aplicación web.
- [x] Aplicación de escritorio.
- [x] Control de versiones Git.
- [x] Repositorio GitHub.
- [x] Aplicación móvil.
- [x] Evaluación de código limpio.
- [x] Evaluación de normas ISO.
- [x] Ejecución y documentación de pruebas.
- [x] Reporte de métricas.
- [x] Diagramas UML.
- [ ] Informe final y video de sustentación.

## Repositorio

https://github.com/SupportFlow-CUN/SupportFlow

Proyecto académico – Ingeniería de Sistemas – CUN.