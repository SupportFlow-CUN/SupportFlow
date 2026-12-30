# SupportFlow v2 — Informe de código limpio e ISO/IEC 25010

- **Proyecto:** SupportFlow — Sistema multiplataforma de gestión de solicitudes de soporte técnico
- **Asignatura:** Calidad de Software
- **Institución:** Corporación Unificada Nacional de Educación Superior (CUN)
- **Responsable:** Laura Cifuentes Preciado
- **Issue:** [#17 — Informe: código limpio e ISO 25010](https://github.com/SupportFlow-CUN/SupportFlow/issues/17)
- **Fecha de evaluación:** 30 de diciembre de 2026
- **Rama de documentación:** `feature/17-informe-codigo-limpio`

## 1. Introducción

SupportFlow permite registrar, consultar y gestionar solicitudes de soporte técnico desde diferentes plataformas, utilizando una API REST y una base de datos SQLite compartidas. Durante la evolución del proyecto se han realizado cambios orientados a organizar el código, separar responsabilidades y conservar las funcionalidades existentes.

Este informe evalúa los componentes backend, web, escritorio y móvil desde los principios de código limpio y el modelo de calidad del producto de ISO/IEC 25010:2023. Se identifican fortalezas, oportunidades de mejora y evidencias obtenidas mediante la revisión del código fuente, el historial de Git y las pruebas realizadas por el equipo. El análisis tiene fines académicos y no constituye una certificación ni una declaración de cumplimiento integral de la norma.

## 2. Alcance y metodología

### 2.1. Versiones analizadas

| Referencia | Commit | Alcance |
|---|---|---|
| Versión original (`main`) | `fd0adbba4472acd95877de47d75c1f9ff3622491` | Backend Node.js, web y escritorio iniciales. |
| Base integrada de v2 (`develop`) | `59d4892c1f681b546b8a4880813310a132f5ec9e` | FastAPI, web, escritorio original y base móvil con creación de solicitudes. |
| Base móvil anterior al Issue #11 | `ecf1af5` | Inicio de sesión y pantalla principal provisional. |
| Implementación del Issue #11 | `b405fba` | Formulario móvil de creación, validaciones y pruebas; integrado mediante [PR #26](https://github.com/SupportFlow-CUN/SupportFlow/pull/26). |
| Refactorización del Issue #14 | `2287760` | Separación de vistas de escritorio; [PR #29](https://github.com/SupportFlow-CUN/SupportFlow/pull/29), pendiente de integración al momento de la consulta. |

La evaluación es una fotografía del repositorio en la fecha indicada. En particular, el PR #27 sobre el límite de intentos de acceso y el PR #29 de escritorio no forman parte del commit base integrado evaluado. La refactorización de escritorio se presenta como una implementación validada en su rama de trabajo. La modularización web ([Issue #15](https://github.com/SupportFlow-CUN/SupportFlow/issues/15)) y las funciones móviles de listado, detalle y actualización ([Issues #10](https://github.com/SupportFlow-CUN/SupportFlow/issues/10) y [#12](https://github.com/SupportFlow-CUN/SupportFlow/issues/12)) no se consideran terminadas en esta base.

### 2.2. Criterios de revisión

| Criterio de código limpio | Aspecto observado |
|---|---|
| Legibilidad | Organización, indentación y facilidad de comprensión de instrucciones. |
| Nombres | Identificadores que expresan la responsabilidad de clases, funciones y variables. |
| Modularidad | Separación de responsabilidades, cohesión y facilidad de modificación. |
| Manejo de errores | Validación de entradas, tratamiento de excepciones y mensajes al usuario. |
| Duplicidad | Reutilización de funciones, componentes y constantes; aplicación del principio DRY. |

Se realizó una inspección cualitativa de los archivos, se compararon fragmentos de código reales de las versiones identificadas y se revisaron los resultados de compilación y pruebas. Las sugerencias que aún no han sido implementadas se identifican explícitamente como propuestas. No se calculó un porcentaje de duplicidad ni de cumplimiento de ISO/IEC 25010.

## 3. Evaluación de código limpio por componente

### 3.1. Backend

**Tecnología:** Python, FastAPI y SQLite. Las responsabilidades se distribuyen en `routers/`, `services/`, `repositories/`, `schemas/` y `core/`.

| Criterio | Hallazgo |
|---|---|
| Legibilidad | La versión original concentraba varias instrucciones en una sola línea. FastAPI permite separar endpoints y usar anotaciones de tipos. |
| Nombres | Se utilizan identificadores como `TicketService`, `ticket_id` y `list_technicians` en lugar de abreviaturas presentes en el código Node.js, como `svc`, `p` y `m`. |
| Modularidad | El router recibe la solicitud, el servicio contiene las reglas de negocio y el repositorio gestiona las consultas y transacciones. |
| Manejo de errores | `core/errors.py` centraliza las respuestas JSON con `AppError` y manejadores de excepciones. Los repositorios utilizan transacciones para conservar la consistencia de la información. |
| Duplicidad | `TICKET_SELECT` reutiliza la consulta base de solicitudes y las funciones `_text` y `_choice` concentran validaciones. Aún se repiten algunos límites de longitud entre los modelos y las validaciones del servicio. |

#### Comparación antes y después

**Antes — `src/server.js` (v1, `fd0adbb`, línea 27):**

```javascript
if(m==='GET'&&p==='/api/tickets')return json(200,svc.list(user));
```

**Después — `backend/app/routers/tickets.py` (v2, `59d4892`, líneas 62–64):**

```python
@router.get("")
def list_tickets(user: CurrentUser, service: TicketServiceDep) -> list[TicketResponse]:
    return service.list_tickets(user)
```

La ruta queda declarada de manera explícita y delega su lógica en un servicio. Se facilita la localización de responsabilidades sin modificar el propósito del endpoint. Las operaciones de autenticación, creación, consulta, listado, actualización e historial cuentan con pruebas automatizadas.

**Oportunidades de mejora:** revisar la repetición de restricciones de longitud sin alterar los mensajes ni la compatibilidad de la API; mejorar el registro diagnóstico de excepciones inesperadas sin exponer información sensible; evaluar persistencia y escalabilidad de las sesiones, que se mantienen en memoria.

### 3.2. Aplicación web

**Tecnología:** HTML, CSS y JavaScript. Los archivos `web/index.html`, `web/style.css` y `web/app.js` son idénticos entre las dos versiones base comparadas. La salida de `git diff --stat origin/main HEAD -- web/` fue vacía en la revisión local.

| Criterio | Hallazgo |
|---|---|
| Legibilidad | Varias instrucciones y estructuras HTML y CSS están escritas en líneas extensas, dificultando la inspección y modificación. |
| Nombres | Conviven nombres claros como `refresh`, `openTicket` y `newTicket` con abreviaturas como `t`, `u` y `e`. |
| Modularidad | El archivo `app.js` reúne autenticación, navegación, renderización, filtros, creación y actualización de solicitudes. |
| Manejo de errores | La función `api` centraliza las peticiones HTTP y convierte respuestas no satisfactorias en excepciones. Las operaciones de la interfaz incluyen bloques `try/catch` y mensajes de error. |
| Duplicidad | Las funciones `element` y `badge` reutilizan la creación de elementos visuales. Se repite el formato del código de la solicitud en el listado, la confirmación de creación y el detalle. |

#### Ejemplo de mejora propuesta (no implementada en la versión evaluada)

**Código actual — `web/app.js` (líneas 32, 40 y 47, expresión repetida):**

```javascript
'TD-'+String(t.id).padStart(4,'0')
```

**Propuesta:**

```javascript
function formatTicketCode(id) {
    return 'TD-' + String(id).padStart(4, '0');
}
```

La función permitiría reutilizar el formato del identificador y reducir la posibilidad de inconsistencias. También se propone separar las responsabilidades de autenticación, acceso a la API, gestión de solicitudes y manipulación de la interfaz. Estas mejoras corresponden al alcance del Issue #15 y no se atribuyen a cambios ya integrados.

**Evidencia:** `node --check web/app.js` finalizó sin errores de sintaxis; se dispone de evidencias manuales de funcionamiento y sincronización con el cliente de escritorio. La comprobación de sintaxis no sustituye pruebas funcionales automatizadas específicas del navegador.

### 3.3. Aplicación de escritorio

**Tecnología:** Java 21 y Swing. El Issue #14 separó la construcción de las vistas y las utilidades compartidas de la clase principal.

| Criterio | Hallazgo |
|---|---|
| Legibilidad | La clase principal tiene menos responsabilidades y el código está distribuido en archivos de propósito específico. Persisten algunas instrucciones extensas. |
| Nombres | Clases descriptivas como `LoginPanel`, `TicketListPanel` y `TicketDetailDialog`. Se recomienda sustituir abreviaturas locales que dificultan la lectura. |
| Modularidad | `TechDeskDesktop` coordina la sesión, la navegación y las acciones con la API. Las vistas y utilidades se delegan a seis clases independientes. |
| Manejo de errores | Se conserva el tratamiento de fallos de las peticiones y el uso de `SwingWorker` para las operaciones con el servidor. |
| Duplicidad | `UiStyles` concentra estilos y componentes visuales; `TicketData` reúne constantes y conversiones reutilizables. |

#### Comparación antes y después

**Antes — `desktop/src/techdesk/TechDeskDesktop.java` (fragmento de las vistas originales):**

```java
root.add(loginPage(),"login");root.add(mainPage(),"main");
```

**Después — mismo archivo, commit `2287760` (fragmento refactorizado):**

```java
root.add(loginPanel,"login");root.add(listPanel,"main");
```

| Clase extraída | Responsabilidad |
|---|---|
| `LoginPanel.java` | Interfaz de inicio de sesión. |
| `TicketListPanel.java` | Listado, búsqueda, filtrado y selección. |
| `TicketDetailDialog.java` | Detalle, edición, notas e historial. |
| `TicketCreateDialog.java` | Formulario de creación de solicitudes. |
| `UiStyles.java` | Estilos y utilidades visuales compartidas. |
| `TicketData.java` | Constantes y utilidades de los datos. |

El cambio aplica el principio de responsabilidad única (SRP). La interacción con la API continúa en la clase coordinadora y en `ApiClient`, mientras que los paneles y diálogos se ocupan de su presentación y captura de datos.

**Métricas del commit `2287760`:**

| Indicador | Antes | Después |
|---|---:|---:|
| Líneas físicas de `TechDeskDesktop.java` | 125 | 81 |
| Clases nuevas extraídas | 0 | 6 |

Se retiraron 44 líneas netas de la clase principal, equivalentes a una reducción del 35,2 % respecto de su tamaño inicial. El PR modificó 9 archivos, con 265 inserciones y 87 eliminaciones de líneas según Git, además de actualizar el JAR. La reducción del 35,2 % mide únicamente la clase coordinadora; no representa una reducción del tamaño total ni una medición directa de complejidad.

**Evidencias:** compilación con Java 21; ejecución exitosa de `SmokeTest` contra una base de datos aislada; validaciones manuales de técnico, solicitante y administrador; registro de solicitudes, asignación, notas, cambio de estado, historial y sincronización con la web; ejecución del JAR actualizado y cuatro comprobaciones de CI aprobadas en el PR #29, según los resultados registrados. El solicitante pudo consultar su propia solicitud sin controles de edición en el diálogo.

**Oportunidades de mejora:** aplicar un formato homogéneo a las clases Java, revisar importaciones innecesarias y ampliar las pruebas automatizadas sobre las vistas y sus eventos. La refactorización estaba pendiente de integración en `develop` durante la evaluación.

### 3.4. Aplicación móvil

**Tecnología:** Kotlin, Jetpack Compose y Android. El Issue #11 incorporó la creación de solicitudes sobre la base móvil del Issue #6. Los archivos se encuentran en `mobile/app/src/main/java/co/supportflow/mobile/`.

| Criterio | Hallazgo |
|---|---|
| Legibilidad | Código Kotlin indentado, con funciones y parámetros distribuidos en bloques comprensibles. |
| Nombres | Se emplean nombres como `createTicket`, `validationErrors`, `isSubmitting` y `createdId`. |
| Modularidad | `TicketFormScreen` representa la pantalla; `TicketFormViewModel` administra su estado y envío; `TicketDraft` modela y valida los datos; `ApiClient` realiza la comunicación con la API. |
| Manejo de errores | `ApiException` proporciona mensajes al usuario; las corrutinas gestionan las operaciones de red y `finally` restablece el estado de envío. |
| Duplicidad | `TicketTextField` y `TicketChoiceField` son componentes reutilizables. Las opciones se concentran en `TicketDraft.CATEGORIES` y `TicketDraft.PRIORITIES`. Los límites de longitud aún se declaran tanto en el formulario como en el modelo. |

#### Comparación antes y después

**Antes — firma de `ui/HomeScreen.kt`, commit `ecf1af5`:**

```kotlin
fun HomeScreen(user: User, onLogout: () -> Unit, modifier: Modifier = Modifier) {
```

**Después — firma del mismo componente, integrada mediante PR #26:**

```kotlin
fun HomeScreen(
    user: User,
    onLogout: () -> Unit,
    onCreateTicket: () -> Unit,
    modifier: Modifier = Modifier,
) {
```

La nueva acción permite abrir el formulario sin incorporar sus reglas de validación ni la comunicación HTTP en la pantalla principal. El cambio constituye una ampliación funcional con separación de responsabilidades, no una refactorización equivalente de una función de creación anterior.

En `data/TicketDraft.kt` se agregó una validación reutilizable. Por ejemplo:

```kotlin
if (draft.title.isBlank() || draft.title.length > 120) {
    put("title", "Título obligatorio (máximo 120 caracteres).")
}
```

Esta regla se puede utilizar desde el ViewModel y desde el cliente de la API sin duplicar el algoritmo de validación. El servidor conserva su propia validación de las entradas.

**Evidencias:** dos pruebas unitarias de `ServerUrlTest` y ocho de `TicketDraftTest` (diez casos en el código). En la validación del Issue #11 se registraron las pruebas unitarias exitosas y una prueba manual de registro con sincronización web. En la revisión del Issue #17, el comando `./gradlew testDebugUnitTest assembleDebug` retornó `BUILD SUCCESSFUL in 8s` (17 tareas ejecutadas y 26 recuperadas de caché, 43 tareas en total). La captura de esta segunda ejecución no detalla los conteos individuales de pruebas y no se confunde con una medición de cobertura móvil.

**Oportunidades de mejora:** centralizar límites de longitud dentro del cliente sin eliminar la validación independiente del servidor; incorporar pruebas del ViewModel, respuestas HTTP y fallos de red; completar el listado, el detalle y la actualización móvil.

## 4. Evidencias de verificación

| Componente | Verificación | Resultado observado | Alcance y limitaciones |
|---|---|---|---|
| Backend | `uv run --locked ruff check .` | All checks passed! | Reglas configuradas de análisis estático; no mide toda la calidad del código. |
| Backend | `uv run --locked pytest --cov=app --cov-fail-under=80` | 27 aprobadas, 0 fallidas, 1 advertencia, 3,60 s. Cobertura: 98,80 %. | 415 sentencias evaluadas, 5 no cubiertas. Se supera el umbral de CI de 80 % en 18,80 puntos porcentuales. |
| Web | `node --check web/app.js` | Sin errores de sintaxis. | No es una prueba funcional o de seguridad del navegador. |
| Escritorio (PR #29) | Compilación y `SmokeTest` | Ejecución exitosa; flujo integrado con la API. | El SmokeTest prueba el cliente y la API, no automatiza la interacción gráfica. Se complementó con pruebas manuales. |
| Escritorio (PR #29) | Pruebas manuales y JAR | Funcionamiento registrado con roles y solicitudes de prueba. | Evidencia de una rama pendiente de integración en el momento del análisis. |
| Móvil | `./gradlew testDebugUnitTest assembleDebug` | BUILD SUCCESSFUL (8 s). | 10 casos unitarios identificados; no se midió cobertura. El comando no ejecuta pruebas instrumentadas en un dispositivo. |
| CI | `backend`, `docker`, `desktop` y `mobile` | Cuatro comprobaciones aprobadas en los PR #26 y #29 según capturas registradas. | Las cuatro tareas tienen distintos alcances. La tarea de escritorio comprueba la compilación, no la interfaz gráfica completa. |

La advertencia de backend corresponde a una obsolescencia de dependencia en el cliente de pruebas de Starlette. La compilación móvil notificó que una biblioteca nativa se empaquetó sin eliminar símbolos de depuración; no bloqueó la generación del APK. Se recomienda revisar ambas advertencias con el equipo en futuras actualizaciones controladas.

Como antecedente, `docs/metricas/v1-pruebas.txt` registra un flujo integrado aprobado y una cobertura de líneas de 96,95 % en Node.js. No se interpreta la diferencia frente al 98,80 % actual como una mejora porcentual directamente comparable: se trata de lenguajes, herramientas y conjuntos de pruebas diferentes.

## 5. Evaluación según ISO/IEC 25010:2023

La segunda edición de ISO/IEC 25010, publicada en noviembre de 2023, establece nueve características para evaluar la calidad del producto [1]. Los criterios de código limpio se relacionan especialmente con la mantenibilidad: modularidad, reutilización, capacidad de análisis, modificación y pruebas [2]. Se consideran también aspectos de las demás características para reconocer el alcance y las limitaciones de la evaluación.

**Escala cualitativa adoptada para este trabajo (no impuesta por la norma):**

- **F:** favorable, existe evidencia positiva en el alcance revisado; no indica cumplimiento completo.
- **P:** parcial, existen avances y aspectos o validaciones pendientes.
- **NE:** no evaluado, la evidencia disponible no permite emitir una valoración.

### 5.1. Matriz de calidad

| Característica | Backend | Web | Escritorio | Móvil | Justificación y aspectos pendientes |
|---|:---:|:---:|:---:|:---:|---|
| Adecuación funcional | F | F | F | P | Los flujos de solicitudes están comprobados en los componentes existentes. En móvil se verificó creación, pero en la base aún faltan las funciones de #10 y #12. |
| Eficiencia del desempeño | NE | NE | NE | NE | No se realizaron pruebas de carga, latencia, capacidad ni consumo de recursos. El tiempo de compilación y de pruebas no mide el desempeño del producto en uso. |
| Compatibilidad | F | F | F | F | Los clientes intercambian información con la misma API. Las pruebas de sincronización constituyen evidencia de interoperabilidad en el entorno evaluado; no cubren todos los entornos. |
| Capacidad de interacción | NE | P | P | P | Se observaron formularios, mensajes, filtros y navegación en las interfaces. Faltan pruebas formales de interacción, inclusión y accesibilidad. La interacción directa del backend no fue objeto de esta evaluación. |
| Fiabilidad | P | P | P | P | Existen mecanismos de validación y manejo de errores; en backend se verificaron transacciones y reversión ante ciertos fallos. Faltan medidas de disponibilidad, recuperación y comportamiento ante interrupciones prolongadas. |
| Seguridad de la información (*Security*) | P | P | P | P | La API utiliza autenticación, contraseñas derivadas con scrypt y permisos por rol. Los clientes consumen el servicio autenticado. Se requieren verificaciones adicionales sobre transporte, sesiones y resistencia a intentos de acceso. |
| Mantenibilidad | F | P | P | F | Backend y móvil separan responsabilidades y cuentan con pruebas. Web concentra la lógica y el cambio modular de escritorio está validado en su rama, pero no integrado. Persisten oportunidades de mejora en los cuatro componentes. |
| Flexibilidad | P | P | P | P | Se dispone de servidor y clientes multiplataforma y de configuración Docker. Falta verificar instalaciones, adaptación y escalabilidad en otros entornos. |
| Seguridad operacional (*Safety*) | NE | NE | NE | NE | No se ha realizado un análisis específico de riesgos de daño a personas, bienes o entorno. No equivale a seguridad de la información. |

### 5.2. Relación del código limpio con la mantenibilidad

| Propiedad de mantenibilidad | Evidencia de SupportFlow |
|---|---|
| Modularidad | Separación del backend en capas; modelo, ViewModel y pantalla en móvil; extracción de vistas de escritorio en #14. |
| Reutilización | Funciones de validación, consulta SQL compartida, componentes Compose, utilidades de Java y helpers de JavaScript. |
| Capacidad de análisis | Nombres descriptivos y archivos por responsabilidad que permiten localizar la lógica y sus errores. |
| Capacidad de modificación | Cambios localizados por módulos y ramas de trabajo, con pruebas previas a la integración. El Issue #14 es un ejemplo de reorganización sin pérdida de las funcionalidades probadas. |
| Capacidad de prueba | Suite automatizada de backend, pruebas del modelo móvil y SmokeTest de escritorio. Se recomienda ampliar pruebas de interfaz y cliente. |

Las valoraciones son cualitativas y están acotadas a las versiones, escenarios y evidencias descritos. No se asigna una nota global, no se certifica el producto y no se confunde el porcentaje de cobertura con el grado de cumplimiento de la norma.

## 6. Plan de mejora

| Prioridad propuesta | Acción | Componente / seguimiento |
|---|---|---|
| Alta | Confirmar la integración del refactor de escritorio después de la revisión y conservar las pruebas de regresión. | Escritorio — #14 / PR #29. |
| Alta | Completar el flujo móvil de listado, detalle, cambio de estado y notas. | Móvil — #10 y #12. |
| Alta | Revisar los controles de seguridad y el transporte seguro en despliegues no demostrativos; evaluar la persistencia de sesiones. | Backend y clientes — seguimiento de #7 / PR #27 y revisión del equipo. |
| Media | Separar las responsabilidades de `app.js` y reutilizar funciones de formato. | Web — #15. |
| Media | Centralizar límites de entrada dentro de cada componente, mejorar nombres y formato del código, conservando el contrato de la API. | Backend, escritorio y móvil. |
| Media | Incorporar pruebas de ViewModel, fallos HTTP, vistas de escritorio y navegador. | Móvil, escritorio y web. |
| Media | Definir escenarios medibles de desempeño, recuperación y accesibilidad. | Equipo de calidad, los cuatro componentes. |

Las prioridades son recomendaciones surgidas de la revisión, no asignaciones nuevas del tablero ni compromisos de certificación.

## 7. Conclusiones

La revisión permitió identificar que SupportFlow ha mejorado su organización a partir de la migración del backend a FastAPI y la incorporación de componentes móviles independientes. La separación entre la interfaz, las reglas de negocio y el acceso a datos favorece la comprensión y la modificación del código. La refactorización del escritorio aporta evidencia adicional de responsabilidad única y reutilización, aunque estaba pendiente de integración al cierre del análisis.

Los resultados de pruebas y compilación respaldan los flujos evaluados. Se destaca la cobertura del 98,80 % en backend y el funcionamiento del cliente de escritorio con diferentes roles, así como la compilación del móvil y la validación de sus campos. Estos resultados no eliminan la necesidad de realizar pruebas específicas de seguridad, desempeño, accesibilidad y recuperación.

La evaluación también permitió reconocer los puntos que requieren mayor atención: modularizar el componente web, completar los casos de uso del móvil, reducir abreviaturas y restricciones repetidas, y ampliar la automatización de pruebas. Se recomienda conservar las evidencias de cada cambio y continuar el proceso de revisión mediante issues, pull requests y CI antes de integrar las mejoras.

## 8. Referencias y trazabilidad

1. International Organization for Standardization & International Electrotechnical Commission. (2023). *ISO/IEC 25010:2023 — Systems and software engineering — Systems and software Quality Requirements and Evaluation (SQuaRE) — Product quality model* (2.ª ed.). [Ficha oficial de la norma](https://www.iso.org/standard/25010).
2. Sonar. (s. f.). *ISO/IEC 25010 explained: 9 software quality characteristics that matter*. [Artículo técnico](https://www.sonarsource.com/resources/library/iso-iec-25010-explained/).
3. SupportFlow-CUN. (2026). [Repositorio SupportFlow](https://github.com/SupportFlow-CUN/SupportFlow), ramas y commits identificados en la sección 2.1.
4. SupportFlow-CUN. (2026). [PR #21 — Migrar creación, listado y consulta de solicitudes](https://github.com/SupportFlow-CUN/SupportFlow/pull/21), [PR #22 — Actualización de solicitudes](https://github.com/SupportFlow-CUN/SupportFlow/pull/22) y [PR #23 — Validación de API](https://github.com/SupportFlow-CUN/SupportFlow/pull/23).
5. SupportFlow-CUN. (2026). [PR #26 — Creación de solicitudes desde Android](https://github.com/SupportFlow-CUN/SupportFlow/pull/26) y [PR #29 — Separación de login, listado y detalle de escritorio](https://github.com/SupportFlow-CUN/SupportFlow/pull/29).
6. SupportFlow-CUN. (2026). Archivos de evidencia del repositorio: `.github/workflows/ci.yml`, `docs/metricas/v1-pruebas.txt`, `backend/tests/`, `desktop/tests/techdesk/SmokeTest.java` y `mobile/app/src/test/`. Resultados y capturas de las ejecuciones locales de Laura Cifuentes Preciado del 30 de diciembre de 2026, resumidos en la sección 4.
