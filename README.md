# SupportFlow – Sistema de Gestión de Soporte Técnico

**Versión 0.1.0 – Proyecto ACA de Calidad de Software**

## Descripción

SupportFlow es un sistema multiplataforma diseñado para registrar, gestionar y realizar seguimiento de las solicitudes de soporte tecnológico dentro de una institución educativa.

El proyecto parte del código base de TechDesk y se adapta para la evaluación y aplicación de buenas prácticas de calidad de software, seguridad, pruebas y trabajo colaborativo.

Actualmente cuenta con una aplicación web funcional, una aplicación de escritorio, una API REST y una base de datos SQLite. La aplicación móvil se encuentra pendiente de desarrollo.

## Tecnologías utilizadas

| Componente | Tecnología |
| --- | --- |
| Frontend | HTML5, CSS3 y JavaScript |
| Backend | Node.js |
| Base de datos | SQLite |
| Comunicación | API REST y JSON |
| Aplicación de escritorio | Java 21 y Swing |
| Aplicación móvil | Android (pendiente) |
| Control de versiones | Git |
| Repositorio | GitHub |
| Entorno de desarrollo | Visual Studio Code |
| Arquitectura | Cliente-servidor de tres capas |

## Requisitos

- Node.js 22.13 o posterior (se recomienda Node.js 24).
- Java 21 o superior.
- Git.
- Visual Studio Code o un editor de código.
- Un navegador web actualizado.

La versión actual no requiere instalar dependencias adicionales de npm ni configurar un servidor de base de datos externo.

## Clonar el repositorio

Los integrantes autorizados deben ejecutar:

```bash
git clone https://github.com/SupportFlow-CUN/SupportFlow.git
cd SupportFlow
```

## Ejecutar la aplicación web

Desde la carpeta principal del proyecto:

```bash
npm start
```

Abrir en el navegador:

http://localhost:3000

Mantener la terminal abierta mientras se utiliza el sistema. Para detener el servidor, presionar Ctrl+C.

## Ejecutar la aplicación de escritorio

Con el servidor Node.js activo, abrir una segunda terminal y ejecutar:

```bash
java -jar desktop/dist/SupportFlowDesktop.jar
```

La aplicación se conecta al servidor mediante la dirección:

http://localhost:3000

Las instrucciones adicionales de compilación se encuentran en [desktop/README.md](desktop/README.md).

## Usuarios de demostración

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | admin@techdesk.test | DemoAdmin123 |
| Técnico | tecnico@techdesk.test | DemoTec123 |
| Solicitante | docente@techdesk.test | DemoDoc123 |

Estas cuentas son ficticias y se conservan del código base para realizar pruebas académicas.

La base de datos se genera automáticamente en `data/techdesk.sqlite` al iniciar el servidor por primera vez.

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
- Integración entre la aplicación web y de escritorio.

## Arquitectura del sistema

El sistema utiliza una arquitectura cliente-servidor de tres capas:

- Presentación: aplicación web, aplicación de escritorio y futura aplicación móvil.
- Lógica de negocio: servidor Node.js y API REST.
- Persistencia: base de datos SQLite.

Los clientes se comunican con la API REST para consultar y gestionar la información almacenada en el servidor.

## Estructura del proyecto

- `web/`: código fuente de la aplicación web.
- `src/server.js`: servidor HTTP y rutas de la API REST.
- `src/service.js`: lógica de negocio y autorización.
- `src/db.js`: acceso y gestión de la base de datos.
- `database/schema.sql`: estructura de tablas y relaciones.
- `desktop/`: código fuente y ejecutable Java.
- `tests/`: pruebas automatizadas de la API.
- `data/`: almacenamiento local de la base de datos.
- `.gitignore`: exclusión de archivos locales y temporales.
- `package.json`: configuración del proyecto.

## API principal

| Método | Ruta | Funcionalidad |
| --- | --- | --- |
| POST | /api/login | Autenticación |
| POST | /api/logout | Cierre de sesión |
| GET | /api/me | Perfil autenticado |
| GET | /api/tickets | Consultar solicitudes |
| POST | /api/tickets | Registrar solicitud |
| GET | /api/tickets/:id | Consultar detalle e historial |
| PATCH | /api/tickets/:id | Actualizar solicitud |
| GET | /api/technicians | Consultar técnicos |
| GET | /api/health | Verificar estado del servidor |

Las rutas protegidas requieren el encabezado `Authorization: Bearer <token>`. Las solicitudes y respuestas utilizan formato JSON.

## Pruebas de software

Para ejecutar las pruebas automatizadas de la API:

```bash
npm test
```

Las pruebas utilizan una base de datos independiente en memoria.

Los resultados, hallazgos e indicadores serán documentados durante las actividades de evaluación de calidad.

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
uv run --directory backend pytest --cov=app
```


## Seguridad

El sistema se encuentra en una etapa de desarrollo académico. No se deben utilizar datos personales ni credenciales reales.

No publicar el servidor directamente en Internet sin implementar HTTPS, protección contra intentos repetidos de acceso, gestión segura de contraseñas y controles adicionales.

## Estado del proyecto

- [x] Backend y API REST.
- [x] Base de datos SQLite.
- [x] Aplicación web.
- [x] Aplicación de escritorio.
- [x] Control de versiones Git.
- [x] Repositorio GitHub.
- [ ] Aplicación móvil.
- [ ] Evaluación de código limpio.
- [ ] Evaluación de normas ISO.
- [ ] Ejecución y documentación de pruebas.
- [ ] Reporte de métricas.
- [ ] Diagramas UML.
- [ ] Informe final y video de sustentación.

## Repositorio

https://github.com/SupportFlow-CUN/SupportFlow

Proyecto académico – Ingeniería de Sistemas – CUN.