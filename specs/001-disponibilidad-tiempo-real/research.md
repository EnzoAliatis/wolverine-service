# Research: Vista Unificada de Disponibilidad en Tiempo Real

## 1. Mecanismo de actualización "en menos de 5 segundos"

**Decision**: Exponer un único endpoint de lectura (`GET /disponibilidad`) que consulte el estado
actual de forma consistente (sin caché), y documentar en `quickstart.md` un intervalo de sondeo
(polling) recomendado de 2-3 segundos para los clientes consumidores.

**Rationale**: El criterio de aceptación exige que el nuevo estado se refleje en <5s, no que el
servidor empuje la actualización proactivamente. Un endpoint de lectura sin caché, respaldado por una
consulta directa a la base de datos transaccional, garantiza que cualquier sondeo con intervalo ≤3s
cumpla el margen de 5s con holgura. Esto evita construir infraestructura de push (WebSocket/SSE) que
no está solicitada por ningún criterio de aceptación, en línea con el principio YAGNI de la
constitution.

**Alternatives considered**:
- *Server-Sent Events (SSE)*: entrega push más eficiente en ancho de banda, pero añade complejidad de
  gestión de conexiones abiertas y reconexión sin que exista un requisito explícito que lo justifique.
  Rechazada por ahora; puede reconsiderarse si una futura historia exige notificación instantánea.
- *WebSocket*: mismo argumento que SSE, con mayor complejidad de infraestructura bidireccional
  innecesaria para un caso de solo lectura. Rechazada.
- *Caché con invalidación por evento*: introduce una capa adicional de consistencia eventual que
  podría violar el margen de 5s si la invalidación falla o se retrasa. Rechazada por simplicidad y
  por preferir lectura directa y consistente.

## 2. Generación de artefactos API a partir de OpenAPI

**Decision**: Usar el plugin Gradle `org.openapi.generator` (`openapi-generator-gradle-plugin`) con
generador `spring`, apuntando a `specs/001-disponibilidad-tiempo-real/contracts/openapi.yaml` (o una
copia sincronizada en `src/main/resources/openapi/`), generando únicamente interfaces de servidor
(`interfaceOnly: true`) y modelos (DTOs) en `build/generated/openapi`, incluidos como source set
adicional.

**Rationale**: Cumple el Principio IV (API First) de la constitution: el contrato es la fuente de
verdad y el código de interfaz/DTO nunca se escribe a mano. `interfaceOnly: true` evita que el
generador produzca implementaciones de controlador, dejando esa responsabilidad al adaptador de
Clean Architecture (`DisponibilidadController`), que implementa la interfaz generada.

**Alternatives considered**:
- *Escribir DTOs y interfaces de controlador manualmente*: rechazada, contradice explícitamente el
  Principio IV, que prohíbe duplicar a mano lo que el generador produce a partir del contrato.
- *Generar también el cliente*: no se requiere cliente en este alcance (no hay otro servicio
  consumidor interno); se difiere hasta que exista una necesidad real.

## 3. Framework BDD para pruebas funcionales

**Decision**: Cucumber-JVM (`io.cucumber:cucumber-java` + `io.cucumber:cucumber-junit-platform-engine`)
ejecutado sobre JUnit 5 Platform, con archivos `.feature` en `src/test/resources/features` redactados
en español (Dado/Cuando/Entonces) reflejando literalmente los Acceptance Scenarios del spec.

**Rationale**: Es el estándar de facto para BDD en el ecosistema Java/Spring, se integra de forma
nativa con JUnit Platform (mismo runner que las pruebas unitarias/integración) y con JaCoCo para
cobertura, sin herramientas adicionales de build.

**Alternatives considered**:
- *JBehave*: alternativa BDD más antigua y con menor mantenimiento activo; rechazada por menor
  integración con el ecosistema Spring Boot actual.
- *Pruebas de integración "planas" con JUnit + Given/When/Then como comentarios*: no cumple el
  Principio II de la constitution, que exige el uso explícito del concepto BDD, no solo la
  convención de nombres.

## 4. Verificación de cobertura con JaCoCo

**Decision**: Configurar el plugin Gradle `jacoco` con `jacocoTestCoverageVerification` enlazado a la
tarea `check`, definiendo dos reglas: (a) regla `CLASS` con mínimo `INSTRUCTION`/`LINE` > 80% por
clase, y (b) regla `BUNDLE` (global) con mínimo ≥ 80%. Se excluyen del reporte los paquetes de código
generado por `openapi-generator` (`build/generated/openapi/**`) y clases de configuración pura
(`**/WolverineServiceApplication.class`), documentando la exclusión explícitamente en `build.gradle`.

**Rationale**: Cumple el Principio V de la constitution de forma automática y verificable en cada
build, sin depender de revisión manual. Las exclusiones están justificadas: el código generado no es
propiedad del equipo (se regenera desde el contrato) y la clase de arranque de Spring Boot no contiene
lógica de negocio.

**Alternatives considered**:
- *Solo cobertura global sin regla por clase*: rechazada, no cumple el requisito explícito de la
  constitution de cobertura por clase > 80%.
- *Excluir más paquetes "por comodidad"*: rechazada; la constitution exige justificar cada exclusión
  y prohíbe excluir código de negocio para evadir el umbral.

## Resumen de resolución de NEEDS CLARIFICATION

No quedaron marcadores `[NEEDS CLARIFICATION]` en la Technical Context del plan: todas las
decisiones técnicas se resolvieron con los defaults razonables documentados arriba, consistentes con
el stack ya presente en el repositorio (Java 26 / Spring Boot 4.1.0 / Gradle) y con la constitution
del proyecto.
