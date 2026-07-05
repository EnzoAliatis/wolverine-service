# Feature Specification: Vista Unificada de Disponibilidad en Tiempo Real

**Feature Branch**: `001-disponibilidad-tiempo-real`

**Created**: 2026-07-04

**Status**: Draft

**Input**: User description: "US-01 · Vista unificada de disponibilidad en tiempo real · épica E-01 · 3 pts — Como dueño de negocio, quiero ver en tiempo real qué espacios o turnos están disponibles desde un solo lugar, para gestionar mi agenda sin tener que revisar WhatsApp, Instagram o el calendario del celular."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Vista unificada de disponibilidad (Priority: P1)

Como dueño de negocio, quiero ver en tiempo real qué espacios o turnos están disponibles desde un
solo lugar, para gestionar mi agenda sin tener que revisar WhatsApp, Instagram o el calendario del
celular.

**Why this priority**: Es la única historia de la épica E-01 en este incremento y resuelve el dolor
principal identificado (`pain:multi-canal-reservas`, `pain:agenda-dispersa`): el dueño hoy debe
consultar múltiples canales para saber qué está disponible, lo que genera errores de doble reserva y
pérdida de tiempo. Sin esta vista no existe un punto único de verdad sobre la disponibilidad.

**Independent Test**: Puede probarse de forma independiente generando reservas confirmadas
provenientes de distintos orígenes (WhatsApp, Instagram, formulario web) y verificando que el dueño,
al abrir una única pantalla, ve el estado real de ocupación de todos los espacios/turnos sin consultar
ninguna otra aplicación.

**Acceptance Scenarios**:

1. **Given** existen reservas confirmadas en el sistema, **When** el dueño abre la vista de
   disponibilidad, **Then** ve los espacios ocupados y los libres actualizados al momento presente.
2. **Given** un cliente acaba de confirmar una reserva, **When** el dueño consulta la vista, **Then**
   el nuevo espacio aparece bloqueado en menos de 5 segundos.
3. **Given** el dueño gestiona reservas provenientes de distintos canales (WhatsApp, Instagram,
   formulario web), **When** accede a la vista de disponibilidad, **Then** todos los espacios se
   muestran en una sola pantalla sin necesidad de alternar entre aplicaciones.

---

### Edge Cases

- ¿Qué sucede cuando dos reservas de canales distintos intentan confirmarse para el mismo
  espacio/turno de forma casi simultánea? La vista debe reflejar el estado final consistente
  (un solo espacio ocupado, no un estado contradictorio).
- ¿Qué sucede si un canal de origen no logra entregar la confirmación de una reserva a tiempo
  (por ejemplo, latencia o caída del canal)? La vista debe indicar el último estado conocido y no
  bloquear la visualización del resto de los espacios.
- ¿Qué sucede cuando no existen reservas activas para el período consultado? La vista debe mostrar
  todos los espacios/turnos como libres, sin errores ni pantallas vacías.
- ¿Qué sucede si el dueño consulta la vista mientras pierde conectividad momentáneamente? La vista
  debe indicar que la información podría estar desactualizada en lugar de mostrar datos como si
  estuvieran al día.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE mostrar, en una única pantalla, el estado de disponibilidad (ocupado o
  libre) de todos los espacios/turnos del negocio, reflejando la información al momento en que el
  dueño abre la vista.
- **FR-002**: El sistema DEBE actualizar el estado de un espacio/turno a "ocupado" en un plazo menor a
  5 segundos desde el momento en que una reserva queda confirmada.
- **FR-003**: El sistema DEBE consolidar en la vista de disponibilidad las reservas confirmadas
  provenientes de todos los canales soportados (WhatsApp, Instagram, formulario web), sin distinguir
  visualmente pasos adicionales por canal de origen.
- **FR-004**: El sistema DEBE permitir al dueño identificar, para cada espacio/turno, si está libre u
  ocupado, sin necesidad de navegar a otra pantalla o aplicación externa.
- **FR-005**: El sistema DEBE exponer el estado de disponibilidad mediante una operación de lectura
  sin caché, apta para ser consultada repetidamente (sondeo) por un cliente, de modo que un cliente
  futuro pueda refrescar la vista sin intervención manual del dueño. La actualización automática de
  la pantalla es responsabilidad del cliente consumidor (fuera de alcance de este backend, ver
  Assumptions).
- **FR-006**: El sistema DEBE incluir en cada respuesta de disponibilidad un momento de generación
  (`generadoEn`) verificable, para que un cliente futuro pueda determinar si los datos mostrados están
  desactualizados y presentar un indicador en consecuencia. La construcción del indicador visual es
  responsabilidad del cliente consumidor (fuera de alcance de este backend).

### Key Entities *(include if feature involves data)*

- **Espacio/Turno**: Representa una unidad reservable del negocio (por ejemplo, una silla, cancha,
  consultorio o franja horaria). Atributos clave: identificador, estado actual (libre/ocupado),
  horario o período al que corresponde.
- **Reserva**: Representa una confirmación de uso de un Espacio/Turno por parte de un cliente.
  Atributos clave: espacio/turno asociado, estado (confirmada/cancelada), canal de origen, momento de
  confirmación.
- **Canal de Origen**: Representa el medio por el cual llegó la reserva (WhatsApp, Instagram,
  formulario web). Se relaciona con una Reserva para fines de trazabilidad, pero no condiciona cómo
  se muestra la disponibilidad al dueño.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: El dueño puede determinar el estado de disponibilidad de todos los espacios/turnos del
  negocio consultando una única pantalla, sin abrir ninguna otra aplicación.
- **SC-002**: El 100% de las reservas confirmadas se reflejan como "ocupado" en la vista de
  disponibilidad en menos de 5 segundos desde su confirmación, verificado mediante prueba funcional
  por solicitud individual (sin garantía estadística bajo carga, fuera de alcance de esta historia).
- **SC-003**: El 100% de las reservas confirmadas, independientemente de su canal de origen, son
  visibles en la vista unificada de disponibilidad.
- **SC-004**: El dueño reduce a cero la necesidad de alternar entre WhatsApp, Instagram y el
  calendario del celular para conocer qué espacios/turnos están disponibles en un momento dado.

## Assumptions

- Las reservas confirmadas por WhatsApp, Instagram y formulario web ya llegan al sistema a través de
  mecanismos de ingesta existentes o a implementarse por separado; esta funcionalidad se limita a
  consolidar y visualizar dicha información, no a la integración con cada canal.
- "Tiempo real" se interpreta, según el criterio de aceptación explícito, como una actualización de
  la vista en un plazo menor a 5 segundos tras la confirmación de una reserva.
- Un único dueño de negocio (o un conjunto de usuarios con el mismo rol) es quien consulta esta vista;
  el control de permisos por rol de usuario está fuera del alcance de esta historia.
- El negocio cuenta con un conjunto conocido y finito de espacios/turnos administrados dentro del
  sistema (no se contempla en esta historia el alta/baja de espacios, solo la visualización de su
  disponibilidad).
- El refresco automático de la pantalla (sin recarga manual del dueño) es responsabilidad de un
  cliente/frontend futuro que consuma este endpoint mediante sondeo; esta historia entrega únicamente
  el backend de lectura consistente que lo hace posible (FR-005).
