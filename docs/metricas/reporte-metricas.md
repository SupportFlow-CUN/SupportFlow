# Reporte de métricas: v1 y v2

Corte: 30 de diciembre de 2026, `develop` después del PR #31. La v1 es el tag `v1.0.0`.

El corte es parcial: los issues #10, #12, #13, #15 y #16 siguen abiertos.

## 1. Métricas de proyecto

| Indicador | Resultado |
|---|---|
| Issues terminados | 8 de 19 (42 %) |
| Issues terminados dentro de su fecha límite | 7 de 8 (88 %); el #6 se cerró un día después |
| Issues que vencían hasta el 30 de diciembre | 5 de 6 terminados (83 %); falta el #10 |
| Tiempo desde la creación hasta el cierre de un issue | Mediana de 72 horas |
| Pull Requests integrados | 11 de 12 |
| Tiempo desde la apertura hasta la integración de un Pull Request | Mediana de 3,4 horas |

Los tiempos incluyen la espera, no solo el trabajo efectivo. Todos los issues iniciales se crearon el mismo día.

## 2. Métricas de proceso

### Hallazgos por fase

| Fase | Hallazgos | Corregidos | Detalle |
|---|---|---|---|
| Integración continua | 1 | 1 | Configuración vacía del CI |
| Revisión de código | 5 | 4 | Cuatro del PR #24 y uno del PR #27; queda el issue #25 |
| Pruebas de sistema | 6 | 1 | DF-01 a DF-06; el PR #27 corrigió el DF-01 |
| **Total** | **12** | **6** | |

La mitad de los hallazgos se detectó antes de las pruebas de sistema.

### Pruebas y cobertura

| Indicador | v1 (Node.js) | v2 (FastAPI) |
|---|---|---|
| Pruebas automatizadas del backend | 1 | 34 |
| Cobertura de líneas o sentencias | 96,95 % | 98,7 % |
| Ramas cubiertas por completo | 75,65 % | 90 % |
| Casos manuales ejecutados | Sin registro | 26, con 21 aprobados (81 %) |

Las coberturas orientan la comparación, pero no son equivalentes: usan lenguajes y herramientas distintos. La aplicación móvil tiene además pruebas unitarias propias, sin cobertura medida.

### Control del proceso

| Indicador | Resultado |
|---|---|
| Ejecuciones exitosas del CI | 27 de 28 (96 %) |
| Pull Requests integrados con aprobación de otro integrante | 9 de 11 (82 %) |

## 3. Métricas de producto

### Complejidad ciclomática

Promedio por función, con el máximo entre paréntesis. Se recomienda no pasar de 15.

| Componente | v1 | v2 |
|---|---|---|
| Backend | 4,3 (28) | 1,9 (8) |
| Web | 2,1 (11) | 2,1 (11) |
| Escritorio | 3,2 (24) | 2,7 (24) |
| Móvil | No existía | 2,8 (9) |
| **Funciones con más de 15** | **5** | **3** |

Las tres funciones restantes están en el escritorio: `TicketDetailDialog.show` (24), `Json.value` (16) y `Json.stringify` (16).

### Mantenibilidad y duplicidad

| Indicador | v1 | v2 |
|---|---|---|
| Índice de mantenibilidad del backend | No medido: la herramienta solo analiza Python | 69,3 de 100 en promedio; mínimo 44,0 en `ticket_service.py` |
| Líneas duplicadas | 0 % | 0,4 % |

Radon clasifica todos los archivos del backend en el nivel A, el más alto (más de 19).

### Densidad de fallos

| Versión probada | Defectos | Líneas de código | Densidad |
|---|---|---|---|
| Commit `39146ad`: backend, web y escritorio | 6 | 794 | 7,6 por cada 1.000 líneas |
| Después del PR #27: mismos componentes | 5 abiertos | 974 | 5,1 por cada 1.000 líneas |

No hay defectos críticos abiertos. La v1 no tiene densidad porque no se le aplicó el mismo plan de pruebas. Parte de la reducción se debe a que hay más líneas de código, no solo a la corrección. Las líneas excluyen comentarios, espacios en blanco, HTML y CSS.

## 4. Conclusión

La v2 reduce la complejidad del backend y amplía sus pruebas. La web conserva los valores de la v1 porque su reorganización corresponde al issue #15. Las prioridades son corregir los cinco defectos abiertos y dividir `TicketDetailDialog.show`.

## 5. Cómo repetir la medición

Herramientas: Lizard 1.26.3 (complejidad y líneas), Radon 6.0.1 (mantenibilidad), jscpd 4 (duplicidad) y pytest-cov (cobertura).

```bash
uvx lizard backend/app web desktop/src mobile/app/src/main
uvx radon mi -s backend/app
npx jscpd@4 --min-tokens 50 --min-lines 3 --mode mild backend/app web desktop/src mobile/app/src/main/java
uv run --directory backend pytest --cov=app --cov-branch
```

Los datos de issues, Pull Requests y CI se consultaron en GitHub. Los defectos provienen de `docs/pruebas/plan-pruebas-supportflow.md`. La medición de la v1 está en `docs/metricas/v1-pruebas.txt`.
