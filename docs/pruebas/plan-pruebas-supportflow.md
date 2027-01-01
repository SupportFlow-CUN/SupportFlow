# SupportFlow v2: plan, casos y resultados de pruebas (ISO/IEC/IEEE 29119)

Issue: #5 · Responsable de pruebas: Brayan David Jiménez · Fecha límite: 1 de enero de 2027

## 1. Plan de pruebas

**Objetivo.** Verificar que SupportFlow v2 cumple sus funciones de autenticación, registro, permisos, gestión y consulta de solicitudes, y registrar los defectos encontrados.

**Alcance.** Aplicación web, API REST, aplicación de escritorio, aplicación móvil y base de datos.
**Fuera de alcance.** Pruebas de carga.

**Estrategia.**

| Tipo | Cómo se hace | Evidencia |
|---|---|---|
| Estática | Ruff (en el CI) y SonarQube | Reporte de hallazgos |
| Caja blanca | Pruebas unitarias e integración con pytest, cobertura mínima 80 % | Ejecución del workflow en GitHub Actions |
| Caja negra | Casos manuales de este documento | Capturas por caso en [`evidencias/`](evidencias/) |

**Técnicas de diseño.** Partición de equivalencia, valores límite y transición de estados.

**Ambiente.** Windows 10 22H2 · Docker 29.10.2 · navegador: Microsoft Edge · Java: Temurin 21.0.13.1 · DB Browser for SQLite · versión probada: `develop`, commit `39146ad`; retest del 31/12: commit `1b35014` (DF-06 en la rama `feature/41-logo-sf`).

- Web y API: `docker compose up -d --build --wait` y abrir http://localhost:3000
- Casos de API: http://localhost:3000/docs (ejecutar el login, copiar el token y pegarlo en **Authorize**)
- Escritorio (en Git Bash): `mkdir -p desktop/build && javac -encoding UTF-8 -d desktop/build desktop/src/techdesk/*.java && java -cp desktop/build techdesk.TechDeskDesktop`
- Móvil: `SupportFlow-Android.apk` del Release, instalado en un emulador; el servidor es `http://10.0.2.2:3000`.
- Base de datos: copia de `/app/data/supportflow.sqlite` del contenedor, abierta en DB Browser.
- Usuarios: cuentas de demostración del README (administrador, técnico, docente).

**Criterios de entrada.** Contenedor en estado *Healthy* e inicio de sesión disponible.
**Criterios de salida.** 100 % de los casos ejecutados y todos los defectos registrados; ningún defecto crítico abierto.

**Riesgos.** Poco tiempo (se ejecutan primero los casos de prioridad alta); cambios en `develop` durante la ejecución (anotar el commit).

**Cronograma.** 29/12: diseño · 29 y 30/12: ejecución e informe · 30 y 31/12: retest de defectos · 31/12: casos de la aplicación móvil.

## 2. Casos de prueba

Ejecución: 29 y 30 de diciembre de 2026; retest de defectos: 30 y 31 de diciembre. Los números de la columna Evidencia abren cada captura; los tokens de sesión se ocultaron.

### Autenticación

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-01 | Alta | Correo y contraseña válidos del administrador; Ingresar | Abre el Resumen con el nombre del usuario | Ingresó y mostró "Hola, Administración TI." | ✅ Pasa | [1](evidencias/CP-01-1.png) · [2](evidencias/CP-01-2.png) |
| CP-02 | Alta | Correo válido y contraseña errada | Mensaje "Credenciales incorrectas." y no ingresa | Mostró "Credenciales incorrectas." y no ingresó | ✅ Pasa | [1](evidencias/CP-02-1.png) |
| CP-03 | Media | Campos vacíos; Ingresar | El navegador pide completar los campos | El navegador mostró "Rellena este campo" | ✅ Pasa | [1](evidencias/CP-03-1.png) |
| CP-04 | Alta | Cerrar sesión y recargar la página (F5) | Permanece en el inicio de sesión | Tras cerrar sesión y recargar, permaneció en el inicio de sesión | ✅ Pasa | [1](evidencias/CP-04-1.png) · [2](evidencias/CP-04-2.png) |
| CP-05 | Alta | 5 intentos seguidos con contraseña errada | El sistema limita o bloquea nuevos intentos (ISO 27001) | Inicial (29/12): 7 intentos sin bloqueo (DF-01). Reprueba (30/12): 5 respuestas 401 y la sexta 429, "Demasiados intentos fallidos. Intenta de nuevo en 15 minutos." | ✅ Pasa | [1](evidencias/CP-05-1.png) · [2](evidencias/CP-05-2.png) · [3](evidencias/CP-05-3.png) |

### Registro de solicitudes

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-06 | Alta | Docente: Nueva solicitud con todos los campos válidos | Confirma el código TD-XXXX; estado Abierta, sin asignar | Se registró TD-0001: Abierta, sin asignar | ✅ Pasa | [1](evidencias/CP-06-1.png) · [2](evidencias/CP-06-2.png) · [3](evidencias/CP-06-3.png) |
| CP-07 | Alta | Asunto con solo espacios | Rechaza e indica que el título es obligatorio | No la registró; mostró "Título es obligatorio (máximo 120 caracteres)." | ✅ Pasa | [1](evidencias/CP-07-1.png) · [2](evidencias/CP-07-2.png) |
| CP-08 | Media | Asunto de 120 caracteres (límite) | La solicitud se registra | Se registró TD-0002 con el asunto completo | ✅ Pasa | [1](evidencias/CP-08-1.png) · [2](evidencias/CP-08-2.png) |
| CP-09 | Media | API `POST /api/tickets` con título de 121 caracteres | Error 400; no se registra | Respondió error 400 y no se registró | ✅ Pasa | [1](evidencias/CP-09-1.png) · [2](evidencias/CP-09-2.png) · [3](evidencias/CP-09-3.png) |
| CP-10 | Baja | API `POST /api/tickets` con categoría "Otra" | Error 400 con mensaje bien escrito | Inicial: 400 con "Categoría no válido." (DF-05). Retest (31/12): 400 con "Categoría no válida." | ✅ Pasa | [1](evidencias/CP-10-1.png) · [2](evidencias/CP-10-2.png) · [3](evidencias/CP-10-3.png) |

### Permisos y seguridad

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-11 | Alta | Crear una solicitud como administrador; entrar como docente | El docente solo ve las suyas | TD-0003, creada por el administrador, no aparece para el docente | ✅ Pasa | [1](evidencias/CP-11-1.png) · [2](evidencias/CP-11-2.png) · [3](evidencias/CP-11-3.png) · [4](evidencias/CP-11-4.png) |
| CP-12 | Alta | Docente intenta modificar (web y API `PATCH`) | La web no muestra el formulario; la API responde 403 | La web no mostró el formulario; la API respondió 403 | ✅ Pasa | [1](evidencias/CP-12-1.png) · [2](evidencias/CP-12-2.png) · [3](evidencias/CP-12-3.png) · [4](evidencias/CP-12-4.png) |
| CP-13 | Alta | API `GET /api/tickets` sin token | Error 401 | Respondió 401: "Inicia sesión para continuar." | ✅ Pasa | [1](evidencias/CP-13-1.png) · [2](evidencias/CP-13-2.png) |

### Gestión de solicitudes

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-14 | Alta | Administrador asigna un técnico a una solicitud | Se guarda y queda en el historial | Se guardó la asignación de TD-0001 y quedó en el historial ([ver](evidencias/CP-15-2.png)) | ✅ Pasa | [1](evidencias/CP-14-1.png) · [2](evidencias/CP-14-2.png) · [3](evidencias/CP-14-3.png) |
| CP-15 | Alta | Cambiar Abierta → En proceso → Resuelta → Cerrada | Cada cambio se guarda y aparece en el historial | Los tres cambios se guardaron y aparecen en el historial | ✅ Pasa | [1](evidencias/CP-15-1.png) · [2](evidencias/CP-15-2.png) · [3](evidencias/CP-15-3.png) · [4](evidencias/CP-15-4.png) · [5](evidencias/CP-15-5.png) · [6](evidencias/CP-15-6.png) · [7](evidencias/CP-15-7.png) |
| CP-16 | Alta | API `PATCH` de Abierta directamente a Resuelta | Error 400; el estado no cambia | Respondió 400: "No se permite ese cambio de estado."; TD-0005 siguió Abierta | ✅ Pasa | [1](evidencias/CP-16-1.png) · [2](evidencias/CP-16-2.png) · [3](evidencias/CP-16-3.png) |
| CP-17 | Media | Cambiar la prioridad y escribir solo espacios en la nota | Guarda la prioridad e ignora la nota vacía | Inicial: rechazó el cambio por nota obligatoria (DF-03). Retest (31/12): guardó la prioridad (Media → Alta) y no creó ninguna nota vacía. | ✅ Pasa | [1](evidencias/CP-17-1.png) · [2](evidencias/CP-17-2.png) · [3](evidencias/CP-17-3.png) · [4](evidencias/CP-17-4.png) · [5](evidencias/CP-17-5.png) |
| CP-18 | Alta | API `PATCH` con `{"note": "extra"}` sobre una solicitud Cerrada | Error: una solicitud cerrada no se modifica | Inicial: 200 y aceptó la nota (DF-02). Retest (31/12): 400, "Una solicitud cerrada no se modifica." | ✅ Pasa | [1](evidencias/CP-18-1.png) · [2](evidencias/CP-18-2.png) · [3](evidencias/CP-18-3.png) |

### Consulta y sesión

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-19 | Media | Filtrar por estado y por prioridad | Solo muestra las que cumplen ambos filtros | Resuelta + Crítica: solo TD-0003. Resuelta + Alta: sin resultados | ✅ Pasa | [1](evidencias/CP-19-1.png) · [2](evidencias/CP-19-2.png) · [3](evidencias/CP-19-3.png) |
| CP-20 | Baja | Buscar por asunto ("Prueba CP-16") y por ubicación ("Sala de sistemas 3") | Muestra las solicitudes que coinciden con el texto | Ambas búsquedas mostraron solo TD-0005 | ✅ Pasa | [1](evidencias/CP-20-1.png) · [2](evidencias/CP-20-2.png) |
| CP-21 | Media | Con la sesión abierta, `docker compose restart`; luego Actualizar | Avisa y regresa al inicio de sesión | Inicial: avisó pero siguió en la tabla (DF-04). Retest (30/12): regresó al inicio de sesión con "Tu sesión terminó. Inicia sesión de nuevo." | ✅ Pasa | [1](evidencias/CP-21-1.png) · [2](evidencias/CP-21-2.png) · [3](evidencias/CP-21-3.png) · [4](evidencias/CP-21-4.png) · [5](evidencias/CP-21-5.png) |

### Escritorio

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-22 | Alta | Iniciar sesión con servidor http://localhost:3000 | Ingresa y lista las solicitudes | Ingresó y listó las 5 solicitudes, igual que la web. Se observó DF-06. Retest (31/12): el encabezado muestra "SF SupportFlow" | ✅ Pasa | [1](evidencias/CP-22-1.png) · [2](evidencias/CP-22-2.png) · [3](evidencias/CP-22-3.png) |
| CP-23 | Alta | Crear una solicitud en la web y actualizar el escritorio | Aparece con los mismos datos | Al actualizar, apareció TD-0006 con los mismos datos | ✅ Pasa | [1](evidencias/CP-23-1.png) · [2](evidencias/CP-23-2.png) · [3](evidencias/CP-23-3.png) |
| CP-24 | Alta | Cambiar el estado en el escritorio y actualizar la web | La web muestra el estado nuevo | TD-0006 pasó a En proceso y la web lo mostró al actualizar | ✅ Pasa | [1](evidencias/CP-24-1.png) · [2](evidencias/CP-24-2.png) · [3](evidencias/CP-24-3.png) · [4](evidencias/CP-24-4.png) |

### Base de datos

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-25 | Alta | Revisar la tabla `users` en DB Browser | Las contraseñas están como hash, no en texto plano | Las tres contraseñas están guardadas como hash | ✅ Pasa | [1](evidencias/CP-25-1.png) |
| CP-26 | Alta | Reiniciar el contenedor y revisar la tabla `tickets` | Los datos se conservan y coinciden con la web | Se conservaron las 6 solicitudes, con los mismos datos que en la web | ✅ Pasa | [1](evidencias/CP-26-1.png) · [2](evidencias/CP-26-2.png) · [3](evidencias/CP-26-3.png) · [4](evidencias/CP-26-4.png) |

### Aplicación móvil

Ejecución: 31 de diciembre de 2026, emulador Pixel 9 con Android 17 (API 37) y el APK de la versión `v2.0.0-rc.2`. La aplicación no permite asignar técnico ni cambiar la prioridad; en CP-32, la asignación previa se hizo desde la web.

| ID | Prio. | Entrada y pasos | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|
| CP-27 | Alta | Iniciar sesión como técnico | Ingresa y lista las solicitudes | Mostró "Hola, Técnico de soporte" y la solicitud TD-0001 | ✅ Pasa | [1](evidencias/CP-27-1.png) |
| CP-28 | Alta | Correo del técnico y contraseña errada | Muestra un error y no ingresa | Mostró "Credenciales incorrectas." y permaneció en el inicio de sesión | ✅ Pasa | [1](evidencias/CP-28-1.png) |
| CP-29 | Alta | Docente: registrar una solicitud con todos los campos válidos y abrir la web | Confirma el registro y aparece en la web | Confirmó la solicitud 2; la web mostró TD-0002, Abierta y sin asignar | ✅ Pasa | [1](evidencias/CP-29-1.png) · [2](evidencias/CP-29-2.png) |
| CP-30 | Alta | Docente: registrar una solicitud con el título vacío | Muestra el error y no la registra | Mostró "Título obligatorio (máximo 120 caracteres)." y no envió la solicitud | ✅ Pasa | [1](evidencias/CP-30-1.png) |
| CP-31 | Alta | Docente: abrir el detalle de TD-0002 | Muestra los datos y el historial, sin opciones de gestión | Mostró el historial y "Consulta de solo lectura." | ✅ Pasa | [1](evidencias/CP-31-1.png) · [2](evidencias/CP-31-2.png) |
| CP-32 | Alta | Técnico: pasar TD-0002 a En proceso y agregar una nota; abrir el detalle en la web | Se guardan y se ven en la web | El estado y la nota se guardaron en dos pasos y aparecieron en el historial de la web | ✅ Pasa | [1](evidencias/CP-32-1.png) · [2](evidencias/CP-32-2.png) · [3](evidencias/CP-32-3.png) |
| CP-33 | Alta | Administrador: pasar TD-0002 a Resuelta y luego a Cerrada | Queda de solo lectura | Quedó Cerrada, con "Consulta de solo lectura." y sin opciones de gestión | ✅ Pasa | [1](evidencias/CP-33-1.png) |
| CP-34 | Media | Con la sesión abierta, `docker compose restart`; luego Actualizar | Avisa y regresa al inicio de sesión | Regresó al inicio con "Tu sesión ha vencido. Inicia sesión nuevamente." | ✅ Pasa | [1](evidencias/CP-34-1.png) |

## 3. Defectos encontrados

Severidad: Crítica, Alta, Media o Baja.

| ID | Caso | Descripción y pasos para reproducir | Severidad | Issue | Estado |
|---|---|---|---|---|---|
| DF-01 | CP-05 | El inicio de sesión no limita los intentos fallidos. Ingresar varias veces seguidas con una contraseña errada: siempre responde 401 y permite seguir intentando. | Alta | #7 | Cerrado: corregido en el PR #27 y verificado con CP-05 el 30/12 |
| DF-02 | CP-18 | La API permite agregar notas a una solicitud Cerrada, aunque la web oculta el formulario. Enviar `PATCH /api/tickets/{id}` con `{"note": "extra"}`: responde 200. | Media | #37 | Cerrado: corregido en el PR #43 y verificado con CP-18 el 31/12 |
| DF-03 | CP-17 | Una nota con solo espacios bloquea todo el cambio e indica que es obligatoria, aunque sin nota sí se guarda. Cambiar la prioridad, escribir espacios en la nota y guardar. | Media | #38 | Cerrado: corregido en el PR #43 y verificado con CP-17 el 31/12 |
| DF-04 | CP-21 | Al perderse la sesión, la web avisa pero no regresa al inicio de sesión y sigue mostrando los datos anteriores. Reiniciar el servidor con la sesión abierta y pulsar Actualizar. | Media | #39 | Cerrado: corregido en el PR #44 y verificado con CP-21 el 30/12 |
| DF-05 | CP-10 | Error de concordancia: el mensaje dice "Categoría no válido". Enviar una categoría inexistente por la API. | Baja | #40 | Cerrado: corregido en el PR #43 y verificado con CP-10 el 31/12 |
| DF-06 | CP-22 | El encabezado del escritorio muestra el logo "TD" (nombre anterior) en vez de "SF". Iniciar sesión en la aplicación de escritorio. | Baja | #41 | Cerrado: corregido en el PR #46 y verificado con CP-22 el 31/12 |

**Observaciones y mejoras (no se cuentan como defectos)**

- El campo se llama "Asunto", pero el mensaje de error habla de "Título" (CP-07).
- Permitir buscar por el código visible, por ejemplo TD-0001 (CP-20).
- Las contraseñas de las cuentas de demostración están escritas en `web/app.js`; deben retirarse antes de un uso real.

## 4. Informe de cierre

| Indicador | Valor |
|---|---|
| Casos diseñados | 34 |
| Ejecutados / Aprobados / Fallidos / Bloqueados | 34 / 34 / 0 / 0 |
| % de aprobación (aprobados / ejecutados x 100) | 100 % (ejecución inicial: 29 de 34, 85,3 %) |
| Defectos por severidad | Crítica 0 · Alta 1 · Media 3 · Baja 2 (total 6: 6 corregidos y verificados) |
| Pruebas automatizadas del backend (pytest, antes de las correcciones del PR #43) | 34 de 34 aprobadas |
| Cobertura del backend (pytest-cov, misma medición) | 99 % (mínimo exigido: 80 %) |

**Conclusión.** Se ejecutó el 100 % de los casos y no quedan defectos críticos abiertos, por lo que se cumplen los criterios de salida. Las funciones principales, los permisos por rol, la sincronización entre web y escritorio y la persistencia de los datos funcionan según lo esperado. Los seis defectos se corrigieron y se verificaron con un nuevo ciclo de pruebas, con lo que los 26 casos iniciales quedaron aprobados. Los ocho casos de la aplicación móvil se aprobaron en la primera ejecución, sin defectos nuevos.

**Uso de IA.** Claude (Anthropic) apoyó el diseño de los casos, la revisión previa de la API, la medición de cobertura y la redacción de este informe. La ejecución manual y las capturas de CP-01 a CP-26 son de Brayan David Jiménez; las de CP-27 a CP-34, de Carlos Julio García Orjuela.
