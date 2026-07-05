package org.ups.wolverine.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Reserva(
        UUID id,
        UUID espacioId,
        EstadoReserva estado,
        CanalOrigen canalOrigen,
        Instant fechaConfirmacion
) {
    public Reserva {
        Objects.requireNonNull(id, "id es requerido");
        Objects.requireNonNull(espacioId, "espacioId es requerido");
        Objects.requireNonNull(estado, "estado es requerido");
        Objects.requireNonNull(canalOrigen, "canalOrigen es requerido");
        if (estado == EstadoReserva.CONFIRMADA) {
            Objects.requireNonNull(fechaConfirmacion,
                    "fechaConfirmacion es requerida cuando estado es CONFIRMADA");
        }
    }
}
