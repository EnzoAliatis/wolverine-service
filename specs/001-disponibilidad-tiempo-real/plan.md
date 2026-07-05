# Implementation Plan: Vista Unificada de Disponibilidad en Tiempo Real

**Branch**: `001-disponibilidad-tiempo-real` | **Date**: 2026-07-04 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-disponibilidad-tiempo-real/spec.md`

## Summary

Exponer un servicio backend que consolide, en un único contrato API, el estado de disponibilidad
(libre/ocupado) de todos los espacios/turnos del negocio, a partir de las reservas confirmadas
registradas en el sistema (independientemente de su canal de origen: WhatsApp, Instagram, formulario
web). El enfoque técnico sigue Clean Architecture: un dominio puro (Espacio/Turno, Reserva, Canal de
Origen) orquestado por un caso de uso de consulta de disponibilidad, expuesto mediante un adaptador
REST generado a partir de un contrato OpenAPI (API First), y persistido mediante un adaptador JPA/H2.
La actualización a menos de 5 segundos se resuelve con una estrategia de sondeo (polling) de intervalo
corto desde el cliente consumidor, evitando infraestructura de push (WebSocket/SSE) no requerida en
este alcance (YAGNI).

## Technical Context

**Language/Version**: Java 26 (toolchain Gradle) con Spring Boot 4.1.0

**Primary Dependencies**: Spring Web MVC, Spring Data JPA, Lombok, plugin Gradle
`org.openapi.generator` (contrato → interfaces/DTOs del servidor), plugin Gradle `jacoco`,
Cucumber-JVM (`io.cucumber:cucumber-java`, `io.cucumber:cucumber-junit-platform-engine`) para BDD

**Storage**: H2 (uso actual del proyecto para desarrollo/pruebas); esquema relacional para
Espacio/Turno y Reserva

**Testing**: JUnit 5 + Spring Boot Test (unitarias e integración), Cucumber-JVM sobre JUnit Platform
(funcionales, formato Gherkin Given-When-Then), JaCoCo para reporte y verificación de cobertura

**Target Platform**: Servidor Linux (servicio backend desplegable, sin componente de frontend en este
alcance)

**Project Type**: Web service (backend único, arquitectura en capas dentro de un solo módulo Gradle)

**Performance Goals**: Una reserva confirmada debe reflejarse como "ocupado" en la respuesta del
endpoint de disponibilidad en menos de 5 segundos desde su confirmación (persistencia + lectura
consistente, sin caché obsoleta)

**Constraints**: Latencia de propagación < 5s (FR-002); el endpoint debe responder con el estado
consolidado de todos los espacios/turnos en una sola llamada (FR-001, FR-003, FR-004); sin
dependencia de polling agresivo que degrade el servidor (se documenta intervalo recomendado en
quickstart.md, no impuesto por este backend)

**Scale/Scope**: Un negocio (un único dueño/tenant) con un conjunto acotado de espacios/turnos
(decenas), y un volumen de reservas concurrentes bajo (uso típico de una PyME)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Evaluación | Estado |
|-----------|------------|--------|
| I. Arquitectura Limpia | Diseño en capas domain → application (casos de uso) → adapter (web/persistencia) → infrastructure, con la regla de dependencia hacia adentro (ver Project Structure) | PASS |
| II. BDD (unit/integración/funcional) | Se planifican pruebas unitarias (dominio/casos de uso), de integración (adaptador de persistencia) y funcionales (Cucumber sobre el endpoint) en Given-When-Then, alineadas 1:1 con los Acceptance Scenarios del spec | PASS |
| III. SOLID / YAGNI / DRY | Un solo caso de uso (ConsultarDisponibilidad) con responsabilidad única; se descarta infraestructura de push (WebSocket/SSE) por YAGNI hasta que se demuestre necesidad real; sin duplicación de reglas de mapeo (mappers centralizados) | PASS |
| IV. API First + OpenAPI | Contrato `contracts/openapi.yaml` definido antes de la implementación; interfaces de servidor generadas con `openapi-generator` (plugin Gradle) | PASS |
| V. Cobertura JaCoCo | Se añade el plugin `jacoco` con umbrales >80% por clase y ≥80% global como verificación de build (detallado en quickstart.md) | PASS |

No se identifican violaciones. No aplica Complexity Tracking.

## Project Structure

### Documentation (this feature)

```text
specs/001-disponibilidad-tiempo-real/
├── plan.md              # Este archivo (/speckit-plan)
├── research.md          # Fase 0 (/speckit-plan)
├── data-model.md         # Fase 1 (/speckit-plan)
├── quickstart.md         # Fase 1 (/speckit-plan)
├── contracts/
│   └── openapi.yaml      # Fase 1 (/speckit-plan) - contrato API First
└── tasks.md              # Fase 2 (/speckit-tasks) - no generado por este comando
```

### Source Code (repository root)

```text
src/main/java/org/ups/wolverine/
├── domain/
│   ├── model/               # Espacio, Reserva, CanalOrigen (entidades de dominio puras)
│   └── port/                 # Interfaces (puertos) que el dominio expone hacia afuera
│       └── DisponibilidadRepositoryPort.java
├── application/
│   └── usecase/
│       └── ConsultarDisponibilidadUseCase.java
├── adapter/
│   ├── in/web/
│   │   ├── DisponibilidadController.java   # Implementa la interfaz generada por openapi-generator
│   │   └── mapper/                          # Domain <-> DTO (OpenAPI) mappers
│   └── out/persistence/
│       ├── entity/                          # Entidades JPA (EspacioEntity, ReservaEntity)
│       ├── EspacioJpaRepository.java
│       ├── ReservaJpaRepository.java
│       └── DisponibilidadRepositoryAdapter.java  # Implementa DisponibilidadRepositoryPort
└── WolverineServiceApplication.java          # Entry point (ya existente)

build/generated/openapi/                       # Código generado por openapi-generator (no versionado)

src/test/java/org/ups/wolverine/
├── unit/
│   └── application/usecase/ConsultarDisponibilidadUseCaseTest.java
├── integration/
│   └── adapter/out/persistence/DisponibilidadRepositoryAdapterIT.java
└── functional/
    └── DisponibilidadFunctionalTestRunner.java   # Runner Cucumber-JUnit Platform

src/test/resources/features/
└── disponibilidad_tiempo_real.feature            # Escenarios Gherkin (US-01)
```

**Structure Decision**: Proyecto único (backend web-service) sobre el módulo Gradle existente
`wolverine-service` (paquete base `org.ups.wolverine`). Se organiza en capas de Clean Architecture
dentro de `src/main/java`, y las pruebas se separan por tipo (`unit`, `integration`, `functional`)
bajo `src/test/java`, con los archivos `.feature` de Cucumber en `src/test/resources/features`. No se
requiere una estructura multi-proyecto (frontend/backend/móvil) porque esta historia no incluye una
interfaz de usuario propia: expone un contrato API consumido por clientes externos (frontend futuro
fuera de este alcance).

## Complexity Tracking

> No aplica: el Constitution Check no reporta violaciones.
