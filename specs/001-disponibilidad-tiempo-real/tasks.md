---

description: "Task list template for feature implementation"
---

# Tasks: Vista Unificada de Disponibilidad en Tiempo Real

**Input**: Design documents from `/specs/001-disponibilidad-tiempo-real/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md,
data-model.md, contracts/

**Tests**: Se incluyen tareas de prueba (unitarias, integración y funcionales BDD) porque el
Principio II de la constitution (`.specify/memory/constitution.md`) las exige de forma NO NEGOCIABLE
para toda funcionalidad, no son opcionales en este proyecto.

**Organization**: Existe una única historia de usuario en el spec (US1, P1), por lo que toda la fase
3 corresponde a esa historia.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Puede ejecutarse en paralelo (archivos distintos, sin dependencias pendientes)
- **[Story]**: Historia de usuario a la que pertenece la tarea (US1)
- Cada tarea incluye la ruta de archivo exacta

## Path Conventions

Proyecto único (Gradle/Spring Boot): `src/main/java/org/ups/wolverine/...`,
`src/test/java/org/ups/wolverine/...`, `src/test/resources/features/...` (ver `plan.md` §Project
Structure).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Preparar el build para cumplir API First (Principio IV) y cobertura JaCoCo (Principio V)
antes de escribir cualquier código de dominio.

- [X] T001 Configurar el plugin Gradle `jacoco` en `build.gradle`: tarea `jacocoTestCoverageVerification`
  enlazada a `check`, con regla `CLASS` (mínimo 80% `INSTRUCTION`/`LINE` por clase) y regla `BUNDLE`
  (mínimo 80% global), excluyendo `build/generated/openapi/**` y
  `org/ups/wolverine/WolverineServiceApplication.class`
- [X] T002 [P] Configurar el plugin Gradle `org.openapi.generator` en `build.gradle`: generador
  `spring`, `interfaceOnly: true`, entrada `src/main/resources/openapi/openapi.yaml`, salida
  `build/generated/openapi`, y registrar dicha salida como source set adicional de `main`
- [X] T003 [P] Agregar dependencias Cucumber-JVM (`io.cucumber:cucumber-java`,
  `io.cucumber:cucumber-junit-platform-engine`) como `testImplementation` en `build.gradle` y
  confirmar que `useJUnitPlatform()` las descubre
- [X] T004 Copiar `specs/001-disponibilidad-tiempo-real/contracts/openapi.yaml` a
  `src/main/resources/openapi/openapi.yaml` como fuente del contrato usada por el build
  (`openApiGenerate`)

**Checkpoint**: `./gradlew openApiGenerate` genera interfaces/DTOs y `./gradlew check` ejecuta
verificación JaCoCo (aunque aún sin cobertura de negocio real).

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Modelo de dominio y capa de persistencia que la única historia de usuario necesita.

**⚠️ CRITICAL**: Ninguna tarea de la Fase 3 puede iniciarse hasta completar esta fase.

- [X] T005 [P] Crear modelo de dominio `Espacio` en
  `src/main/java/org/ups/wolverine/domain/model/Espacio.java` (campos `id`, `nombre`, `desde`,
  `hasta` según `data-model.md`)
- [X] T006 [P] Crear enum de dominio `EstadoDisponibilidad` (`LIBRE`, `OCUPADO`) en
  `src/main/java/org/ups/wolverine/domain/model/EstadoDisponibilidad.java`
- [X] T007 [P] Crear modelo de dominio `Reserva` y enum `EstadoReserva` (`CONFIRMADA`, `CANCELADA`) en
  `src/main/java/org/ups/wolverine/domain/model/Reserva.java`
- [X] T008 [P] Crear enum de dominio `CanalOrigen` (`WHATSAPP`, `INSTAGRAM`, `FORMULARIO_WEB`) en
  `src/main/java/org/ups/wolverine/domain/model/CanalOrigen.java`
- [X] T009 Crear interfaz de puerto `DisponibilidadRepositoryPort` (método
  `List<Espacio> obtenerEspaciosConEstadoActual()` o equivalente) en
  `src/main/java/org/ups/wolverine/domain/port/DisponibilidadRepositoryPort.java` (depende de
  T005-T008)
- [X] T010 [P] Crear entidad JPA `EspacioEntity` en
  `src/main/java/org/ups/wolverine/adapter/out/persistence/entity/EspacioEntity.java`
- [X] T011 [P] Crear entidad JPA `ReservaEntity` (con relación a `EspacioEntity`, `estado`,
  `canalOrigen`, `fechaConfirmacion`) en
  `src/main/java/org/ups/wolverine/adapter/out/persistence/entity/ReservaEntity.java`
- [X] T012 [P] Crear `EspacioJpaRepository extends JpaRepository<EspacioEntity, UUID>` en
  `src/main/java/org/ups/wolverine/adapter/out/persistence/EspacioJpaRepository.java`
- [X] T013 [P] Crear `ReservaJpaRepository extends JpaRepository<ReservaEntity, UUID>` con consulta de
  reservas `CONFIRMADA` vigentes por espacio en
  `src/main/java/org/ups/wolverine/adapter/out/persistence/ReservaJpaRepository.java`
- [X] T014 Implementar `DisponibilidadRepositoryAdapter implements DisponibilidadRepositoryPort` (mapea
  `EspacioEntity`/`ReservaEntity` → `Espacio` con `EstadoDisponibilidad` calculado) en
  `src/main/java/org/ups/wolverine/adapter/out/persistence/DisponibilidadRepositoryAdapter.java`
  (depende de T009, T010-T013)

**Checkpoint**: El dominio y la persistencia compilan de forma independiente del adaptador web; listos
para que la Fase 3 implemente el caso de uso y el controlador.

---

## Phase 3: User Story 1 - Vista unificada de disponibilidad (Priority: P1) 🎯 MVP

**Goal**: El dueño de negocio consulta un único endpoint y ve el estado (libre/ocupado) de todos los
espacios/turnos, actualizado a menos de 5 segundos tras cualquier confirmación, sin importar el canal
de origen de la reserva.

**Independent Test**: Confirmar una reserva y, dentro de los siguientes 5 segundos, invocar
`GET /api/v1/disponibilidad` y verificar que el espacio/turno correspondiente aparece `OCUPADO`
mientras el resto permanece con su estado real (ver `quickstart.md`).

### Tests for User Story 1 (BDD obligatorio por Principio II) ⚠️

> **NOTE**: Escribir estas pruebas PRIMERO y confirmar que fallan antes de implementar T020-T022.

- [X] T015 [P] [US1] Escribir el archivo Gherkin con los 3 Acceptance Scenarios del spec (reservas
  confirmadas visibles, bloqueo en <5s, un solo canal unificado) en
  `src/test/resources/features/disponibilidad_tiempo_real.feature`
- [X] T016 [P] [US1] Crear el runner Cucumber-JUnit Platform en
  `src/test/java/org/ups/wolverine/functional/DisponibilidadFunctionalTestRunner.java`
- [X] T017 [P] [US1] Implementar los step definitions (Dado/Cuando/Entonces) que invocan el endpoint
  real (`@SpringBootTest` + `MockMvc`/`TestRestTemplate`) en
  `src/test/java/org/ups/wolverine/functional/DisponibilidadSteps.java`
- [X] T018 [P] [US1] Escribir prueba unitaria de `ConsultarDisponibilidadUseCase` (con
  `DisponibilidadRepositoryPort` mockeado) en
  `src/test/java/org/ups/wolverine/unit/application/usecase/ConsultarDisponibilidadUseCaseTest.java`
- [X] T019 [P] [US1] Escribir prueba de integración de `DisponibilidadRepositoryAdapter` contra H2 en
  `src/test/java/org/ups/wolverine/integration/adapter/out/persistence/DisponibilidadRepositoryAdapterIT.java`

### Implementation for User Story 1

- [X] T020 [US1] Implementar `ConsultarDisponibilidadUseCase` (orquesta
  `DisponibilidadRepositoryPort`, construye la vista de disponibilidad) en
  `src/main/java/org/ups/wolverine/application/usecase/ConsultarDisponibilidadUseCase.java` (depende
  de T009, T014, T018)
- [X] T021 [US1] Implementar el mapper Dominio → DTO generado
  (`Espacio`/`EstadoDisponibilidad` → `EspacioDisponibilidadDto`/`VistaDisponibilidadDto`) en
  `src/main/java/org/ups/wolverine/adapter/in/web/mapper/DisponibilidadDtoMapper.java` (depende de
  T002, T004)
- [X] T022 [US1] Implementar `DisponibilidadController` que implementa la interfaz `DisponibilidadApi`
  generada por `openapi-generator` y delega en `ConsultarDisponibilidadUseCase` en
  `src/main/java/org/ups/wolverine/adapter/in/web/DisponibilidadController.java` (depende de T020,
  T021)
- [X] T021b [US1] **(Corregida tras /speckit-analyze)** Añadir escenario funcional Gherkin + step
  `laRespuestaIncluyeUnMomentoDeGeneracionValidoYReciente` que assert sobre el campo `"generadoEn"` en
  el JSON real de `GET /disponibilidad` en
  `src/test/resources/features/disponibilidad_tiempo_real.feature` y
  `src/test/java/org/ups/wolverine/functional/DisponibilidadSteps.java` (FR-006 a nivel API; la
  versión anterior de esta tarea citaba incorrectamente una aserción de nivel de dominio como
  evidencia — corregido)
- [X] T026 [US1] Añadir test de integración de concurrencia (`dosConfirmacionesCasiSimultaneasSobreElMismoEspacioNoProducenEstadoContradictorio`)
  que confirme casi simultáneamente dos reservas para el mismo espacio y verifique estado final
  consistente (un solo `OCUPADO`, sin duplicados) en
  `src/test/java/org/ups/wolverine/integration/adapter/out/persistence/DisponibilidadRepositoryAdapterIT.java`
  (Edge Case de concurrencia del spec.md)
- [X] T027 [US1] Añadir escenario funcional Gherkin "Espacios existentes sin ninguna reserva se
  muestran todos libres sin error" + steps `queExistenEspaciosSinNingunaReservaRegistrada` /
  `todosLosEspaciosAparecenLibresSinErrores` en
  `src/test/resources/features/disponibilidad_tiempo_real.feature` y
  `src/test/java/org/ups/wolverine/functional/DisponibilidadSteps.java` (Edge Case "sin reservas
  activas" del spec.md, a nivel API)
- [X] T028 [US1] Añadir escenario funcional Gherkin "Una confirmación que no llega a tiempo no
  bloquea el último estado conocido del resto" + steps
  `queUnEspacioTieneReservaConfirmadaYOtroEsperaUnaConfirmacionQueNoLlegaATiempo` /
  `laVistaRespondeSinErrorMostrandoElUltimoEstadoConocidoDeCadaEspacio` en
  `src/test/resources/features/disponibilidad_tiempo_real.feature` y
  `src/test/java/org/ups/wolverine/functional/DisponibilidadSteps.java` (Edge Case "canal con
  latencia/caída" del spec.md — reclasificado de "fuera de alcance" a cubierto, ya que es una
  propiedad del lado de lectura verificable sin simular ningún canal real)

**Checkpoint**: `./gradlew test` pasa con las pruebas unitarias, de integración y funcionales en
verde; `GET /api/v1/disponibilidad` responde según `contracts/openapi.yaml`.

---

## Phase 4: Polish & Cross-Cutting Concerns

**Purpose**: Verificación final de calidad transversal exigida por la constitution.

- [X] T023 [P] Ejecutar `./gradlew check` y confirmar que JaCoCo reporta cobertura por clase > 80% y
  cobertura global ≥ 80%; ajustar pruebas de T015-T019 si algún umbral falla
- [X] T024 [P] Ejecutar manualmente los pasos de `specs/001-disponibilidad-tiempo-real/quickstart.md`
  (generación OpenAPI, `bootRun`, `curl` a `/api/v1/disponibilidad`, validación de propagación <5s)
- [X] T025 Revisar el código de la Fase 2 y 3 contra SOLID/YAGNI/DRY (Principio III): sin lógica
  duplicada entre `DisponibilidadDtoMapper` y `DisponibilidadRepositoryAdapter`, sin abstracciones
  no utilizadas

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias — puede iniciarse de inmediato
- **Foundational (Phase 2)**: Depende de Setup (T001-T004) — BLOQUEA la Fase 3
- **User Story 1 (Phase 3)**: Depende de Foundational (Phase 2) completa
- **Polish (Phase 4)**: Depende de que la Fase 3 esté completa

### Dentro de la Fase 3

- Tests (T015-T019) DEBEN escribirse y fallar antes de implementar T020-T022
- T020 (caso de uso) antes de T022 (controlador)
- T021 (mapper) antes de T022 (controlador)

### Parallel Opportunities

- T002 y T003 (Setup) en paralelo entre sí, después de T001
- T005-T008 (modelos de dominio) en paralelo entre sí
- T010-T013 (entidades y repositorios JPA) en paralelo entre sí, después de T005-T008
- T015-T019 (todas las pruebas de US1) en paralelo entre sí
- T023 y T024 (Polish) en paralelo entre sí

---

## Parallel Example: User Story 1

```bash
# Lanzar todas las pruebas de la Historia de Usuario 1 en paralelo:
Task: "Escribir feature Gherkin en src/test/resources/features/disponibilidad_tiempo_real.feature"
Task: "Crear runner Cucumber en src/test/java/org/ups/wolverine/functional/DisponibilidadFunctionalTestRunner.java"
Task: "Implementar step definitions en src/test/java/org/ups/wolverine/functional/DisponibilidadSteps.java"
Task: "Prueba unitaria del caso de uso en src/test/java/org/ups/wolverine/unit/application/usecase/ConsultarDisponibilidadUseCaseTest.java"
Task: "Prueba de integración del adaptador en src/test/java/org/ups/wolverine/integration/adapter/out/persistence/DisponibilidadRepositoryAdapterIT.java"
```

---

## Implementation Strategy

### MVP First (única historia de usuario)

1. Completar Fase 1: Setup
2. Completar Fase 2: Foundational (bloquea la Fase 3)
3. Completar Fase 3: User Story 1 (tests primero, luego implementación)
4. **STOP and VALIDATE**: ejecutar `quickstart.md` y confirmar los 3 Acceptance Scenarios
5. Completar Fase 4: Polish (cobertura JaCoCo, revisión SOLID/YAGNI/DRY)

---

## Notes

- [P] = archivos distintos, sin dependencias pendientes
- [US1] identifica todas las tareas de la única historia de usuario del spec
- Verificar que las pruebas de T015-T019 fallan antes de implementar T020-T022
- Hacer commit después de cada tarea o grupo lógico
- Detenerse en el checkpoint de la Fase 3 para validar la historia de forma independiente antes de
  pasar a Polish
