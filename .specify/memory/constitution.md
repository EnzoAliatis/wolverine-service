<!--
Sync Impact Report
==================
Versión: N/A (plantilla sin completar) → 1.0.0
Tipo de cambio: MAJOR (ratificación inicial de la constitution)

Principios definidos:
  1. Arquitectura Limpia (Clean Architecture) [NUEVO]
  2. Pruebas Basadas en Comportamiento (BDD) [NUEVO]
  3. Buenas Prácticas de Programación (SOLID, YAGNI, DRY) [NUEVO]
  4. API First con Contrato OpenAPI [NUEVO]
  5. Cobertura de Pruebas y Calidad (JaCoCo) [NUEVO]

Secciones añadidas:
  - Estándares Técnicos y Herramientas
  - Flujo de Trabajo y Puertas de Calidad
  - Governance

Secciones eliminadas: ninguna

Plantillas revisadas:
  - .specify/templates/plan-template.md ✅ (Constitution Check se deriva dinámicamente de este archivo, sin cambios estructurales requeridos)
  - .specify/templates/spec-template.md ✅ (sin referencias a principios que requieran actualización)
  - .specify/templates/tasks-template.md ✅ (categorías de tareas ya contemplan tests contract/integration/unit; compatible con BDD y cobertura)
  - .specify/templates/checklist-template.md ⚠ pendiente de revisión manual (no contiene referencias directas a principios, pero se recomienda incorporar ítems de cobertura/JaCoCo al generar checklists de calidad)

Seguimiento (TODOs) diferidos:
  - RATIFICATION_DATE se fija como la fecha de esta ratificación inicial (2026-07-04) al no existir una fecha previa documentada.
-->

# Wolverine Service Constitution

## Principios Fundamentales

### I. Arquitectura Limpia (Clean Architecture)
El sistema DEBE estructurarse siguiendo la Arquitectura Limpia propuesta por Robert C. Martin.
Las capas DEBEN organizarse de adentro hacia afuera: Entidades (reglas de negocio empresariales),
Casos de Uso (reglas de negocio de la aplicación), Adaptadores de Interfaz (controladores,
presentadores, gateways) e Infraestructura (frameworks, UI, bases de datos, dispositivos externos).
La regla de dependencia es NO NEGOCIABLE: las dependencias de código fuente DEBEN apuntar siempre
hacia adentro; ninguna capa interna puede conocer ni depender de una capa externa. Los detalles de
infraestructura (framework web, ORM, proveedores externos) DEBEN acceder al dominio únicamente a
través de interfaces (puertos) definidas por las capas internas, nunca al revés. Los casos de uso y
las entidades DEBEN ser independientes de frameworks, UI y bases de datos, permitiendo probarlos sin
levantar infraestructura externa.
**Razón**: Esta separación garantiza que las reglas de negocio permanezcan estables ante cambios de
frameworks, bases de datos o mecanismos de entrega, y habilita pruebas rápidas y aisladas del núcleo
del negocio.

### II. Pruebas Basadas en Comportamiento (BDD)
Toda funcionalidad DEBE contar con pruebas unitarias, de integración y funcionales, redactadas bajo el
enfoque BDD (Behavior-Driven Development), usando el formato Given-When-Then (o equivalente
Dado-Cuando-Entonces) para expresar el comportamiento esperado en lenguaje comprensible por negocio y
equipo técnico. Las pruebas unitarias DEBEN validar el comportamiento de clases y casos de uso de
forma aislada (con dobles de prueba para dependencias externas). Las pruebas de integración DEBEN
validar la correcta colaboración entre adaptadores (persistencia, mensajería, clientes externos) y el
dominio. Las pruebas funcionales DEBEN validar los flujos completos de negocio a través de los puntos
de entrada de la aplicación (API), verificando el comportamiento observable end-to-end. Los escenarios
BDD DEBEN escribirse antes o durante el desarrollo de la funcionalidad correspondiente, nunca como una
tarea posterior opcional.
**Razón**: BDD alinea el lenguaje de negocio y desarrollo, reduce ambigüedad en los requisitos y
asegura que cada capa de pruebas cumpla un propósito claro y no redundante.

### III. Buenas Prácticas de Programación (SOLID, YAGNI, DRY)
Todo el código DEBE cumplir los principios SOLID (Responsabilidad Única, Abierto/Cerrado, Sustitución
de Liskov, Segregación de Interfaces, Inversión de Dependencias). Se DEBE aplicar YAGNI (You Aren't
Gonna Need It): no se DEBE construir funcionalidad, abstracciones o configuraciones especulativas que
no respondan a un requisito actual y verificado. Se DEBE aplicar DRY (Don't Repeat Yourself): la
lógica de negocio y las reglas de validación NO DEBEN duplicarse entre capas o módulos; la duplicación
detectada en revisión de código DEBE resolverse mediante una abstracción adecuada antes de fusionar el
cambio. Las revisiones de código DEBEN verificar explícitamente el cumplimiento de estos tres
principios como criterio de aceptación.
**Razón**: Estos principios reducen el acoplamiento, evitan sobre-ingeniería y mantienen el código
base mantenible y comprensible a medida que el sistema crece.

### IV. API First con Contrato OpenAPI
El diseño de toda API DEBE seguir el enfoque API First: el contrato OpenAPI (versión 3.x) DEBE
definirse y aprobarse ANTES de escribir la implementación del endpoint correspondiente. El contrato
OpenAPI es la fuente de verdad de la API y DEBE mantenerse versionado en el repositorio junto con el
código. La generación de interfaces, modelos (DTOs) y stubs de servidor/cliente DEBE realizarse
mediante `openapi-generator` a partir de dicho contrato; está prohibido escribir manualmente
estructuras que dupliquen lo que el generador produce a partir del contrato. Cualquier cambio en el
comportamiento observable de la API DEBE reflejarse primero en el contrato OpenAPI, seguido de la
regeneración de artefactos y luego la implementación.
**Razón**: Fijar el contrato antes que el código evita divergencias entre documentación e
implementación, habilita el desarrollo paralelo entre consumidores y proveedores, y garantiza
consistencia estructural en todos los endpoints del servicio.

### V. Cobertura de Pruebas y Calidad (JaCoCo)
El proyecto DEBE utilizar JaCoCo para generar reportes de cobertura de pruebas en cada build. Se DEBEN
cumplir, como mínimo, los siguientes umbrales NO NEGOCIABLES: cobertura por clase superior al 80%
(> 80%) y cobertura global del proyecto igual o superior al 80% (≥ 80%). El build DEBE fallar
automáticamente si alguno de estos umbrales no se cumple, actuando como puerta de calidad obligatoria
antes de integrar cambios a la rama principal. Las exclusiones de cobertura (por ejemplo, código
generado por `openapi-generator`, clases de configuración pura) DEBEN documentarse explícitamente y
justificarse en la configuración de JaCoCo; no se permiten exclusiones para evadir el cumplimiento de
umbrales en código de negocio.
**Razón**: Los umbrales cuantitativos verificables automáticamente previenen la degradación silenciosa
de la calidad y aseguran que el trabajo de pruebas descrito en el Principio II se traduzca en
cobertura real y medible.

## Estándares Técnicos y Herramientas

El stack tecnológico y las herramientas de calidad DEBEN mantenerse alineadas con los principios
anteriores: `openapi-generator` para la generación de artefactos de API a partir del contrato OpenAPI,
y JaCoCo (integrado en el build, p. ej. Maven o Gradle) para la generación y verificación de reportes
de cobertura. Toda nueva dependencia o herramienta que afecte la estructura de capas, el flujo de
pruebas o los reportes de calidad DEBE justificarse frente a los principios de esta constitution antes
de su adopción.

## Flujo de Trabajo y Puertas de Calidad

Toda Pull Request DEBE verificar, como condición de aceptación: (1) respeto de la regla de dependencia
de la Arquitectura Limpia; (2) existencia de pruebas unitarias, de integración y funcionales en formato
BDD para la funcionalidad afectada; (3) ausencia de violaciones evidentes a SOLID, YAGNI o DRY;
(4) actualización del contrato OpenAPI y regeneración de artefactos mediante `openapi-generator` cuando
se modifique una API; y (5) cumplimiento de los umbrales de cobertura de JaCoCo (> 80% por clase,
≥ 80% global) en el reporte generado por el build. Las Pull Requests que no cumplan alguno de estos
puntos DEBEN rechazarse o corregirse antes de la fusión, salvo justificación explícita documentada y
aprobada según el proceso de la sección Governance.

## Governance

Esta constitution prevalece sobre cualquier otra práctica, guía o convención informal del proyecto.
Toda enmienda DEBE proponerse por escrito, describir el impacto en los principios existentes, indicar
el tipo de cambio (MAJOR/MINOR/PATCH) según versionado semántico, y ser aprobada antes de su fusión
a la rama principal. El versionado de esta constitution sigue semver: MAJOR para eliminaciones o
redefiniciones incompatibles de principios, MINOR para la incorporación de nuevos principios o guías
materialmente ampliadas, y PATCH para aclaraciones o correcciones de redacción sin cambio semántico.
Cualquier excepción a un principio NO NEGOCIABLE (Arquitectura Limpia, BDD, SOLID/YAGNI/DRY, API First,
umbrales de JaCoCo) DEBE documentarse en la sección de Complexity Tracking del plan correspondiente,
justificando por qué la alternativa más simple resulta insuficiente. Toda revisión de código y todo
plan de implementación DEBEN verificar el cumplimiento de esta constitution; el incumplimiento sin
justificación aprobada bloquea la fusión del cambio.

**Version**: 1.0.0 | **Ratified**: 2026-07-04 | **Last Amended**: 2026-07-04
