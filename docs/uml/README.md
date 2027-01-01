# Diagramas UML de SupportFlow v2 (issue #13)

Basados en el código de `develop` (commit `9981443`); el de componentes se actualizó con los módulos web de la #15 (commit `1b35014`). Las fuentes `.puml` permiten regenerar cada imagen con PlantUML.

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

**Actualización 31/12:** el diagrama de componentes muestra la web separada en módulos. La app móvil conserva la misma estructura: pantallas, ViewModels y ApiClient.

**Uso de IA:** diagramas elaborados con apoyo de Claude (Anthropic) a partir del código del proyecto.
