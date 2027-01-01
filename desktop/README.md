# SupportFlow – Cliente de escritorio

Aplicación de escritorio desarrollada en Java 21 y Swing para la gestión de solicitudes de soporte técnico. Consume la misma API REST desarrollada con FastAPI de la aplicación web y utiliza una base de datos centralizada a través del servidor.

SupportFlow parte del código base de TechDesk, adaptado para el proyecto ACA de Calidad de Software.

## Requisitos

- Java 21 o superior.
- Python 3.12 o superior.
- Gestor de dependencias uv.
- Servidor FastAPI activo.
- Dirección del servidor local: `http://127.0.0.1:3000`.

## Ejecución

Desde la carpeta principal del proyecto, inicia el servidor:

```bash
cd backend
uv sync --locked
uv run uvicorn app.main:app --host 127.0.0.1 --port 3000
```

Abre una segunda terminal desde la carpeta principal del proyecto, sin detener el servidor, y ejecuta:

```bash
mkdir -p desktop/build
javac -encoding UTF-8 -d desktop/build desktop/src/techdesk/*.java
java -cp desktop/build techdesk.TechDeskDesktop
```

Configura la dirección del servidor en la pantalla de inicio de sesión:

http://127.0.0.1:3000

Inicia sesión con cualquiera de las cuentas de demostración definidas en el README principal.

## Funcionalidades

- Inicio de sesión mediante la API REST.
- Consulta y filtrado de solicitudes.
- Registro, asignación y cambio de estado según el rol.
- Notas e historial de seguimiento.
- Actualización de información desde el servidor central.
- Sincronización de solicitudes con la aplicación web.

Las cuentas son ficticias y el sistema está destinado a fines académicos y de demostración local. No exponer el servidor a Internet sin implementar las medidas de seguridad correspondientes.

## Estructura

- `src/techdesk/TechDeskDesktop.java`: coordinación de la aplicación, sesión y operaciones con la API.
- `src/techdesk/LoginPanel.java`: interfaz de inicio de sesión.
- `src/techdesk/TicketListPanel.java`: listado, búsqueda, filtros y selección de solicitudes.
- `src/techdesk/TicketDetailDialog.java`: detalle, edición, notas e historial.
- `src/techdesk/TicketCreateDialog.java`: formulario de creación de solicitudes.
- `src/techdesk/UiStyles.java`: estilos y componentes visuales compartidos.
- `src/techdesk/TicketData.java`: constantes y utilidades compartidas para las solicitudes.
- `src/techdesk/ApiClient.java`: comunicación HTTP con la API REST.
- `src/techdesk/Json.java`: codificación y lectura de JSON.
- `dist/SupportFlowDesktop.jar`: ejecutable compilado.
- `tests/techdesk/SmokeTest.java`: prueba automatizada del cliente HTTP.

Se conservan los nombres internos de los paquetes y las clases Java del código base para mantener la compatibilidad.

## Compilación con JDK 21

Ejecutar desde la carpeta principal del proyecto:

```bash
mkdir -p desktop/build desktop/dist
javac -encoding UTF-8 -d desktop/build desktop/src/techdesk/*.java
jar --create --file desktop/dist/SupportFlowDesktop.jar --main-class techdesk.TechDeskDesktop -C desktop/build .
```

Para ejecutar el archivo JAR generado:

```bash
java -jar desktop/dist/SupportFlowDesktop.jar
```

## Pruebas

La aplicación de escritorio se ha verificado localmente con los roles solicitante, administrador y técnico, mediante el inicio de sesión, registro, consulta, asignación y resolución de solicitudes sincronizadas con la aplicación web.

El proyecto incluye una prueba automatizada del cliente HTTP para verificar funcionalidades como autenticación, registro, asignación, resolución e historial de solicitudes.

### Preparar el servidor de pruebas

En macOS o Linux, desde la carpeta principal del proyecto:

```bash
cd backend
SMOKE_DIR=$(mktemp -d)
DB_PATH="$SMOKE_DIR/smoke.sqlite" uv run uvicorn app.main:app --host 127.0.0.1 --port 39121
```

La prueba requiere una base de datos nueva y vacía. Se debe generar un nuevo directorio temporal e iniciar nuevamente el servidor de pruebas para cada ejecución.

### Ejecutar la prueba automatizada

En otra terminal, desde la carpeta principal del proyecto:

```bash
mkdir -p desktop/build desktop/test-build
javac -encoding UTF-8 -d desktop/build desktop/src/techdesk/*.java
javac -encoding UTF-8 -cp desktop/build -d desktop/test-build desktop/tests/techdesk/SmokeTest.java
java -ea -cp "desktop/build:desktop/test-build" techdesk.SmokeTest http://127.0.0.1:39121
```

En Windows, adapta los comandos al intérprete utilizado y usa punto y coma como separador del classpath de Java.

Detén el servidor de prueba con Ctrl+C al finalizar.

Los resultados de las pruebas automatizadas se documentarán durante la evaluación de calidad del proyecto.