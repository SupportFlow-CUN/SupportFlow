# SupportFlow – Cliente de escritorio

Aplicación de escritorio desarrollada en Java 21 y Swing para la gestión de solicitudes de soporte técnico. Consume la misma API REST de la aplicación web y utiliza una base de datos centralizada a través del servidor.

SupportFlow parte del código base de TechDesk, adaptado para el proyecto ACA de Calidad de Software.

## Requisitos

- Java 21 o superior.
- Servidor SupportFlow iniciado desde la carpeta principal del proyecto.
- Dirección del servidor local: `http://localhost:3000`.

## Ejecución

Desde la carpeta principal del proyecto, inicia el servidor:

```bash
npm start
```

Abre una segunda terminal, sin detener el servidor, y ejecuta:

```bash
java -jar desktop/dist/SupportFlowDesktop.jar
```

Inicia sesión con cualquiera de las cuentas de demostración definidas en el README principal.

## Funcionalidades

- Inicio de sesión mediante la API REST.
- Consulta y filtrado de solicitudes.
- Registro, asignación y cambio de estado según el rol.
- Notas e historial de seguimiento.
- Actualización de información desde el servidor central.

Las cuentas son ficticias y el sistema está destinado a fines académicos y de demostración local. No exponer el servidor a Internet sin implementar las medidas de seguridad correspondientes.

## Estructura

- `src/techdesk/TechDeskDesktop.java`: interfaz gráfica y coordinación de acciones.
- `src/techdesk/ApiClient.java`: comunicación HTTP con la API REST.
- `src/techdesk/Json.java`: codificación y lectura de JSON.
- `dist/SupportFlowDesktop.jar`: ejecutable compilado.
- `tests/techdesk/SmokeTest.java`: prueba automatizada del cliente HTTP.

Se conservan los nombres internos de los paquetes y las clases Java del código base para mantener la compatibilidad.

## Compilación con JDK 21

Ejecutar desde la carpeta principal del proyecto:

```bash
mkdir -p desktop/build
javac -encoding UTF-8 -d desktop/build desktop/src/techdesk/*.java
jar --create --file desktop/dist/SupportFlowDesktop.jar --main-class techdesk.TechDeskDesktop -C desktop/build .
```

## Pruebas

La aplicación de escritorio se ha verificado localmente mediante el inicio de sesión y la consulta de solicitudes sincronizadas con el servidor.

El proyecto incluye una prueba automatizada del cliente HTTP para verificar funcionalidades como autenticación, registro, asignación, resolución e historial de solicitudes.

Para ejecutar la prueba en macOS o Linux, inicia una instancia independiente del servidor:

```bash
PORT=39121 DB_PATH=:memory: npm start
```

En otra terminal, ejecuta:

```bash
mkdir -p desktop/test-build
javac -encoding UTF-8 -cp desktop/dist/SupportFlowDesktop.jar -d desktop/test-build desktop/tests/techdesk/SmokeTest.java
java -ea -cp "desktop/dist/SupportFlowDesktop.jar:desktop/test-build" techdesk.SmokeTest http://localhost:39121
```

En Windows, adapta los comandos al intérprete utilizado y usa punto y coma como separador del classpath de Java.

Detén el servidor de prueba con Ctrl+C al finalizar.

Los resultados de las pruebas automatizadas se documentarán durante la evaluación de calidad del proyecto.