# SupportFlow v2: plan, casos y resultados de pruebas (ISO/IEC/IEEE 29119)

Issue: #5 · Responsable de pruebas: Brayan David Jiménez · Fecha límite: 1 de enero de 2027

## 1. Plan de pruebas

**Objetivo.** Verificar que SupportFlow v2 cumple sus funciones de autenticación, registro, permisos, gestión y consulta de solicitudes, y registrar los defectos encontrados.

**Alcance.** Aplicación web, API REST y aplicación de escritorio.
**Fuera de alcance por ahora.** Aplicación móvil (en desarrollo) y pruebas de carga.

**Estrategia.**

| Tipo | Cómo se hace | Evidencia |
|---|---|---|
| Estática | Ruff (en el CI) y SonarQube | Reporte de hallazgos |
| Caja blanca | Pruebas unitarias e integración con pytest, cobertura mínima 80 % | Ejecución del workflow en GitHub Actions |
| Caja negra | Casos manuales de este documento | Captura por caso |

**Técnicas de diseño.** Partición de equivalencia, valores límite y transición de estados.

**Ambiente.** Windows 10 22H2 · Docker 29.10.2 · navegador: ______ (versión) · Java: ______ · commit probado: ______ (`git log -1 --oneline`).

- Web y API: `docker compose up -d --build --wait` y abrir http://localhost:3000
- Casos de API: http://localhost:3000/docs (ejecutar el login, copiar el token y pegarlo en **Authorize**)
- Escritorio (en Git Bash): `mkdir -p desktop/build && javac -encoding UTF-8 -d desktop/build desktop/src/techdesk/*.java && java -cp desktop/build techdesk.TechDeskDesktop`
- Usuarios: cuentas de demostración del README (administrador, técnico, docente).

**Criterios de entrada.** Contenedor en estado *Healthy* e inicio de sesión disponible.
**Criterios de salida.** 100 % de los casos ejecutados y todos los defectos registrados; ningún defecto crítico abierto.

**Riesgos.** Poco tiempo (se ejecutan primero los casos de prioridad alta); cambios en `develop` durante la ejecución (anotar el commit).

**Cronograma.** 29/12: diseño · 29 a 31/12: ejecución · 01/01: informe.

## 2. Casos de prueba

Estado: **Pasa**, **Falla** o **Bloqueado**. Evidencia: `evidencias/CP-XX.png`.

### Autenticación

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|
| CP-01 | Alta | Correo y contraseña válidos del administrador; Ingresar | Abre el Resumen con el nombre del usuario | | |
| CP-02 | Alta | Correo válido y contraseña errada | Mensaje "Credenciales incorrectas." y no ingresa | | |
| CP-03 | Media | Campos vacíos; Ingresar | El navegador pide completar los campos | | |
| CP-04 | Alta | Cerrar sesión y recargar la página (F5) | Permanece en el inicio de sesión | | |
| CP-05 | Alta | 5 intentos seguidos con contraseña errada | El sistema limita o bloquea nuevos intentos (ISO 27001) | | |

### Registro de solicitudes

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|
| CP-06 | Alta | Docente: Nueva solicitud con todos los campos válidos | Confirma el código TD-XXXX; estado Abierta, sin asignar | | |
| CP-07 | Alta | Asunto con solo espacios | Rechaza e indica que el título es obligatorio | | |
| CP-08 | Media | Asunto de 120 caracteres (límite) | La solicitud se registra | | |
| CP-09 | Media | API `POST /api/tickets` con título de 121 caracteres | Error 400; no se registra | | |
| CP-10 | Baja | API `POST /api/tickets` con categoría "Otra" | Error 400 con mensaje bien escrito | | |

### Permisos y seguridad

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|
| CP-11 | Alta | Crear una solicitud como administrador; entrar como docente | El docente solo ve las suyas | | |
| CP-12 | Alta | Docente intenta modificar (web y API `PATCH`) | La web no muestra el formulario; la API responde 403 | | |
| CP-13 | Alta | API `GET /api/tickets` sin token | Error 401 | | |

### Gestión de solicitudes

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|
| CP-14 | Alta | Administrador asigna un técnico a una solicitud | Se guarda y queda en el historial | | |
| CP-15 | Alta | Cambiar Abierta → En proceso → Resuelta → Cerrada | Cada cambio se guarda y aparece en el historial | | |
| CP-16 | Alta | API `PATCH` de Abierta directamente a Resuelta | Error 400; el estado no cambia | | |
| CP-17 | Media | Cambiar la prioridad y escribir solo espacios en la nota | Guarda la prioridad e ignora la nota vacía | | |
| CP-18 | Alta | API `PATCH` con `{"note": "extra"}` sobre una solicitud Cerrada | Error: una solicitud cerrada no se modifica | | |

### Consulta y sesión

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|
| CP-19 | Media | Filtrar por estado y por prioridad | Solo muestra las que cumplen ambos filtros | | |
| CP-20 | Baja | Buscar por el código mostrado, por ejemplo TD-0001 | Encuentra la solicitud | | |
| CP-21 | Media | Con la sesión abierta, `docker compose restart`; luego Actualizar | Avisa y regresa al inicio de sesión | | |

### Escritorio

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|
| CP-22 | Alta | Iniciar sesión con servidor http://127.0.0.1:3000 | Ingresa y lista las solicitudes | | |
| CP-23 | Alta | Crear una solicitud en la web y actualizar el escritorio | Aparece con los mismos datos | | |
| CP-24 | Alta | Cambiar el estado en el escritorio y actualizar la web | La web muestra el estado nuevo | | |

## 3. Defectos encontrados

Severidad: Crítica, Alta, Media o Baja.

| ID | Caso | Descripción y pasos para reproducir | Severidad | Issue | Estado |
|---|---|---|---|---|---|
| DF-01 | | | | | |

## 4. Informe de cierre

| Indicador | Valor |
|---|---|
| Casos diseñados | 24 |
| Ejecutados / Aprobados / Fallidos / Bloqueados | |
| % de aprobación (aprobados / ejecutados x 100) | |
| Defectos por severidad | |
| Cobertura del backend (GitHub Actions) | |

**Conclusión:** ______

**Uso de IA:** el plan y el diseño de los casos se elaboraron con apoyo de Claude (Anthropic); la ejecución, los resultados y las evidencias son del equipo.
