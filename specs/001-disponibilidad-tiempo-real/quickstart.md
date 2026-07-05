# Quickstart: Vista Unificada de Disponibilidad en Tiempo Real

## Prerrequisitos

- JDK 26 instalado (o toolchain gestionado por Gradle)
- Repositorio en la raíz `wolverine-service` con este feature implementado sobre
  `contracts/openapi.yaml` (ver [data-model.md](./data-model.md) para el modelo subyacente)

## 1. Generar artefactos API desde el contrato

```bash
./gradlew openApiGenerate
```

Esto regenera las interfaces de servidor y DTOs en `build/generated/openapi` a partir de
`contracts/openapi.yaml` (o su copia sincronizada bajo `src/main/resources/openapi/`), sin necesidad
de escribirlos a mano (Principio IV - API First).

## 2. Levantar el servicio

```bash
./gradlew bootRun
```

El servicio queda disponible en `http://localhost:8080` (perfil por defecto, base H2 en memoria).

## 3. Validar el escenario end-to-end (Acceptance Scenario 1 y 3)

```bash
curl -s http://localhost:8080/api/v1/disponibilidad | jq
```

**Resultado esperado**: un objeto `VistaDisponibilidad` con la lista completa de espacios/turnos del
negocio y su estado (`LIBRE`/`OCUPADO`), sin necesidad de consultar ninguna otra fuente (FR-001,
FR-003, FR-004).

## 4. Validar la propagación en menos de 5 segundos (Acceptance Scenario 2)

1. Confirmar una reserva sobre un espacio/turno que figura `LIBRE` (vía el mecanismo de creación de
   reservas correspondiente, fuera del alcance de este contrato de solo lectura).
2. Repetir la consulta del paso 3 dentro de los siguientes 5 segundos.
3. **Resultado esperado**: el espacio/turno reservado ahora aparece con `estado: OCUPADO`.

Para un consumidor de la vista (frontend u otro cliente), se recomienda un intervalo de sondeo
(polling) de 2-3 segundos sobre `GET /api/v1/disponibilidad` para garantizar el margen de 5s definido
en FR-002 (ver decisión y alternativas descartadas en [research.md](./research.md)).

## 5. Ejecutar las pruebas (unitarias, integración y funcionales BDD)

```bash
./gradlew test
```

Incluye:
- Pruebas unitarias del caso de uso (`src/test/java/.../unit`)
- Pruebas de integración del adaptador de persistencia (`src/test/java/.../integration`)
- Pruebas funcionales Cucumber (`src/test/resources/features/disponibilidad_tiempo_real.feature`),
  que ejecutan literalmente los tres Acceptance Scenarios del [spec.md](./spec.md) en formato
  Dado/Cuando/Entonces.

## 6. Verificar cobertura con JaCoCo

```bash
./gradlew check
```

`check` incluye `jacocoTestCoverageVerification`, que falla el build si la cobertura por clase no
supera 80% o si la cobertura global no alcanza 80% (Principio V). El reporte HTML se genera en
`build/reports/jacoco/test/html/index.html`.
