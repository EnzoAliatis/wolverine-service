# language: es
Característica: Vista unificada de disponibilidad en tiempo real
  Como dueño de negocio
  Quiero ver en tiempo real qué espacios o turnos están disponibles desde un solo lugar
  Para gestionar mi agenda sin tener que revisar WhatsApp, Instagram o el calendario del celular

  Escenario: Ver espacios ocupados y libres actualizados al momento presente
    Dado que existen reservas confirmadas en el sistema
    Cuando el dueño abre la vista de disponibilidad
    Entonces ve los espacios ocupados y los libres actualizados al momento presente

  Escenario: Un espacio recién reservado se bloquea en menos de 5 segundos
    Dado que un cliente acaba de confirmar una reserva
    Cuando el dueño consulta la vista
    Entonces el nuevo espacio aparece bloqueado en menos de 5 segundos

  Escenario: Reservas de distintos canales se muestran en una sola pantalla
    Dado que el dueño gestiona reservas provenientes de distintos canales, WhatsApp, Instagram y formulario web
    Cuando accede a la vista de disponibilidad
    Entonces todos los espacios se muestran en una sola pantalla sin necesidad de alternar entre aplicaciones

  Escenario: La respuesta incluye un momento de generación verificable
    Dado que existen reservas confirmadas en el sistema
    Cuando el dueño abre la vista de disponibilidad
    Entonces la respuesta incluye un momento de generación válido y reciente

  Escenario: Espacios existentes sin ninguna reserva se muestran todos libres sin error
    Dado que existen espacios sin ninguna reserva registrada
    Cuando el dueño abre la vista de disponibilidad
    Entonces todos los espacios aparecen libres sin errores

  Escenario: Una confirmación que no llega a tiempo no bloquea el último estado conocido del resto
    Dado que un espacio tiene una reserva confirmada y otro espacio espera una confirmación que no llega a tiempo
    Cuando el dueño abre la vista de disponibilidad
    Entonces la vista responde sin error mostrando el último estado conocido de cada espacio
