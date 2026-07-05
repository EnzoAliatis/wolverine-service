package org.ups.wolverine.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Espacio(
        UUID id,
        String nombre,
        Instant desde,
        Instant hasta,
        EstadoDisponibilidad estadoActual
) {
    public Espacio {
        Objects.requireNonNull(id, "id es requerido");
        Objects.requireNonNull(nombre, "nombre es requerido");
        Objects.requireNonNull(desde, "desde es requerido");
        Objects.requireNonNull(hasta, "hasta es requerido");
        Objects.requireNonNull(estadoActual, "estadoActual es requerido");
        if (!hasta.isAfter(desde)) {
            throw new IllegalArgumentException("hasta debe ser posterior a desde");
        }
        if (nombre.isBlank()) {
            throw new IllegalArgumentException("nombre no puede estar vacío");
        }
    }
}
