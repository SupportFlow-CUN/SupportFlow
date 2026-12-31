# Diagramas UML de SupportFlow v2 (issue #13)

Basados en el código de `develop` (commit `9981443`). Las fuentes `.puml` permiten regenerar cada imagen con PlantUML.

## Casos de uso
Qué puede hacer cada rol.

![Casos de uso](01-casos-de-uso.png)

## Clases
Clases de servicios y repositorios del backend y las tablas que manejan.

![Clases](02-clases.png)

## Componentes
Partes del sistema: los tres clientes usan la misma API y la misma base de datos.

![Componentes](03-componentes.png)

## Secuencia
Registro de una solicitud desde la web.

![Secuencia](04-secuencia.png)

## Despliegue
Ejecución local con Docker. En el emulador Android, `10.0.2.2` apunta al computador.

![Despliegue](05-despliegue.png)

**Pendiente:** revisar los diagramas cuando se integren los cambios móviles (#10 y #12).

**Uso de IA:** diagramas elaborados con apoyo de Claude (Anthropic) a partir del código del proyecto.
