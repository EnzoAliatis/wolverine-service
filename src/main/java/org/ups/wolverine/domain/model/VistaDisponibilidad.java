package org.ups.wolverine.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record VistaDisponibilidad(
        List<Espacio> espacios,
        Instant generadoEn
) {
    public VistaDisponibilidad {
        Objects.requireNonNull(espacios, "espacios es requerido");
        Objects.requireNonNull(generadoEn, "generadoEn es requerido");
        espacios = List.copyOf(espacios);
    }
}
