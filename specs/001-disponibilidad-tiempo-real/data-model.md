# Data Model: Vista Unificada de Disponibilidad en Tiempo Real

## Entidades de Dominio

### Espacio (Espacio/Turno)

Representa una unidad reservable del negocio.

| Campo | Tipo | Descripción | Reglas de validación |
|-------|------|--------------|-----------------------|
| id | UUID | Identificador único del espacio/turno | Requerido, inmutable |
| nombre | String | Nombre visible del espacio/turno (p. ej. "Cancha 1", "Silla 3", "09:00-10:00") | Requerido, no vacío |
| estadoActual | Enum `EstadoDisponibilidad` (`LIBRE`, `OCUPADO`) | Estado calculado a partir de las reservas confirmadas vigentes | Derivado, no se persiste directamente; se calcula en el caso de uso a partir de `Reserva` |
| desde | Instant | Inicio del período que representa el espacio/turno | Requerido |
| hasta | Instant | Fin del período que representa el espacio/turno | Requerido, `hasta` > `desde` |

**Relaciones**: Un `Espacio` puede tener cero o una `Reserva` con estado `CONFIRMADA` vigente en un
momento dado (no se permiten dos reservas confirmadas simultáneas sobre el mismo espacio/turno para el
mismo período — ver Edge Case de doble reserva).

### Reserva

Representa la confirmación de uso de un `Espacio` por parte de un cliente.

| Campo | Tipo | Descripción | Reglas de validación |
|-------|------|--------------|-----------------------|
| id | UUID | Identificador único de la reserva | Requerido, inmutable |
| espacioId | UUID | Referencia al `Espacio` reservado | Requerido, debe existir |
| estado | Enum `EstadoReserva` (`CONFIRMADA`, `CANCELADA`) | Estado de la reserva | Requerido |
| canalOrigen | Enum `CanalOrigen` (`WHATSAPP`, `INSTAGRAM`, `FORMULARIO_WEB`) | Canal por el cual llegó la reserva | Requerido |
| fechaConfirmacion | Instant | Momento en que la reserva pasó a `CONFIRMADA` | Requerido cuando `estado = CONFIRMADA` |

**Relaciones**: Cada `Reserva` referencia exactamente un `Espacio`. Solo las reservas con
`estado = CONFIRMADA` afectan el `estadoActual` del espacio asociado (FR-001, FR-002).

**Reglas de estado (derivadas del spec)**:
- Al confirmarse una `Reserva` (transición a `CONFIRMADA`), el `Espacio` asociado DEBE reflejarse como
  `OCUPADO` en, como máximo, 5 segundos (FR-002).
- Al no existir ninguna `Reserva` `CONFIRMADA` vigente para un `Espacio`, este DEBE reflejarse como
  `LIBRE` (Edge Case: sin reservas activas).

### CanalOrigen (Value Object / Enum)

Representa el medio por el cual llegó una reserva: `WHATSAPP`, `INSTAGRAM`, `FORMULARIO_WEB`. Se usa
únicamente con fines de trazabilidad dentro de `Reserva`; no condiciona el cálculo de disponibilidad
ni la presentación en la vista unificada (FR-003).

## Vista de Disponibilidad (modelo de lectura, no persistido)

Agregado de solo lectura devuelto por el caso de uso `ConsultarDisponibilidadUseCase`, construido a
partir de todos los `Espacio` y sus `Reserva` confirmadas vigentes al momento de la consulta.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| espacios | Lista de `EspacioDisponibilidad` | Un ítem por cada `Espacio` del negocio |
| generadoEn | Instant | Momento en que se calculó la vista (para diagnósticos de frescura, Edge Case de conectividad) |

`EspacioDisponibilidad`: `espacioId`, `nombre`, `estado` (`LIBRE`/`OCUPADO`), `desde`, `hasta`.

## Notas de implementación (Clean Architecture)

- Las entidades de dominio (`Espacio`, `Reserva`, `CanalOrigen`) son POJOs puros sin anotaciones de
  persistencia ni de framework web.
- Las entidades JPA (`EspacioEntity`, `ReservaEntity`) viven en `adapter/out/persistence/entity` y se
  mapean hacia/desde el dominio mediante mappers dedicados, evitando que `javax.persistence`/
  `jakarta.persistence` contamine el dominio (Principio I).
- Los DTOs expuestos por la API (`EspacioDisponibilidadDto`, etc.) son generados por
  `openapi-generator` a partir de `contracts/openapi.yaml` y se mapean desde el modelo de lectura de
  dominio en `adapter/in/web/mapper` (Principio IV).
