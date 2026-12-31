# Reporte de métricas: v1 y v2

Corte: 31 de diciembre de 2026, `develop` después del PR #48. La v1 es el tag `v1.0.0`.

Las mediciones de código incluyen el PR #46, que cambia una línea y está en revisión.

## 1. Métricas de proyecto

| Indicador | Resultado |
|---|---|
| Issues terminados | 18 de 24 (75 %) |
| Issues terminados dentro de su fecha límite | 12 de 13 (92 %); el #6 se cerró un día después |
| Tiempo desde la creación hasta el cierre de un issue | Mediana de 72 horas |
| Pull Requests integrados | 23 de 25 |
| Tiempo desde la apertura hasta la integración de un Pull Request | Mediana de 1 hora |

Siguen abiertos los issues #5, #8, #16, #18, #19 y #41. Los defectos y el issue #25 no tienen fecha límite. Los tiempos incluyen la espera, no solo el trabajo efectivo.

## 2. Métricas de proceso

### Hallazgos por fase

| Fase | Hallazgos | Corregidos | Detalle |
|---|---|---|---|
| Integración continua | 1 | 1 | Configuración vacía del CI |
| Revisión de código | 6 | 6 | Cuatro del PR #24, uno del PR #27 y uno del PR #45 |
| Pruebas de sistema | 6 | 6 | DF-01 a DF-06; el DF-06 se corrigió y verificó en la rama del PR #46, pendiente de integrar al corte |
| **Total** | **13** | **13** | |

El 54 % de los hallazgos se detectó antes de las pruebas de sistema.

### Pruebas y cobertura

| Indicador | v1 | v2 |
|---|---|---|
| Pruebas automatizadas del backend | 1 | 35 |
| Pruebas automatizadas del móvil | No existía | 62: 29 unitarias y 33 instrumentadas |
| Cobertura de líneas o sentencias del backend | 96,95 % | 98,7 % |
| Ramas cubiertas por completo | 75,65 % | 90 % |
| Casos manuales aprobados en la primera ejecución | Sin registro | 21 de 26 (81 %) |
| Casos manuales aprobados después del retest (PR #48) | Sin registro | 26 de 26 (100 %) |

Las coberturas orientan la comparación, pero no son equivalentes: usan lenguajes y herramientas distintos. La cobertura móvil no se midió. El CI ejecuta las pruebas unitarias del móvil; las instrumentadas se ejecutan en un emulador.

### Control del proceso

| Indicador | Resultado |
|---|---|
| Ejecuciones exitosas del CI | 52 de 53 (98 %) |
| Pull Requests integrados con aprobación de otro integrante | 21 de 23 (91 %) |

## 3. Métricas de producto

### Complejidad ciclomática

Promedio por función, con el máximo entre paréntesis. Se recomienda no pasar de 15.

| Componente | v1 | v2 |
|---|---|---|
| Backend | 4,3 (28) | 1,9 (8) |
| Web | 2,1 (11) | 1,8 (9) |
| Escritorio | 3,2 (24) | 2,7 (24) |
| Móvil | No existía | 3,0 (12) |
| **Funciones con más de 15** | **5** | **3** |

Las tres funciones restantes están en el escritorio: `TicketDetailDialog.show` (24), `Json.value` (16) y `Json.stringify` (16).

### Mantenibilidad y duplicidad

| Indicador | v1 | v2 |
|---|---|---|
| Índice de mantenibilidad del backend | No medido: la herramienta solo analiza Python | 69,3 de 100 en promedio, sin contar los `__init__.py` vacíos; mínimo 44,0 en `ticket_service.py` |
| Líneas duplicadas | 0 % | 1,2 % |

Radon clasifica todos los archivos del backend en el nivel A, el más alto (más de 19). Los cuatro fragmentos duplicados son listas de importaciones, tres en el móvil y uno en el escritorio.

### Densidad de fallos

| Versión probada | Defectos | Líneas de código | Densidad |
|---|---|---|---|
| Commit `39146ad`: backend, web y escritorio | 6 encontrados | 794 | 7,6 por cada 1.000 líneas |
| Versión actual con el PR #46: mismos componentes | 0 conocidos sin corregir | 1.277 | 0 |

Las líneas excluyen comentarios, espacios en blanco, HTML y CSS. La v1 no tiene densidad porque no se le aplicó el mismo plan de pruebas. El móvil no se incluye porque no forma parte de los casos manuales.

## 4. Conclusión

La v2 reduce la complejidad promedio en los tres componentes que ya existían, amplía las pruebas y corrige los defectos encontrados. Las prioridades son dividir `TicketDetailDialog.show` y ejecutar casos manuales en la aplicación móvil.

## 5. Cómo repetir la medición

Herramientas: Lizard 1.26.3 (complejidad y líneas), Radon 6.0.1 (mantenibilidad), jscpd 4 (duplicidad) y pytest-cov (cobertura).

```bash
uvx lizard backend/app web desktop/src mobile/app/src/main
uvx radon mi -s backend/app
npx jscpd@4 --min-tokens 50 --min-lines 3 --mode mild backend/app web desktop/src mobile/app/src/main/java
uv run --directory backend pytest --cov=app --cov-branch
```

Los datos de issues, Pull Requests y CI se consultaron en GitHub. Los defectos provienen de [`plan-pruebas-supportflow.md`](../pruebas/plan-pruebas-supportflow.md). La medición de la v1 está en [`v1-pruebas.txt`](v1-pruebas.txt).
