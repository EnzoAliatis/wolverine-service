package org.ups.wolverine.application.usecase;

import org.springframework.stereotype.Service;
import org.ups.wolverine.domain.model.VistaDisponibilidad;
import org.ups.wolverine.domain.port.DisponibilidadRepositoryPort;

import java.time.Instant;

@Service
public class ConsultarDisponibilidadUseCase {

    private final DisponibilidadRepositoryPort disponibilidadRepositoryPort;

    public ConsultarDisponibilidadUseCase(DisponibilidadRepositoryPort disponibilidadRepositoryPort) {
        this.disponibilidadRepositoryPort = disponibilidadRepositoryPort;
    }

    public VistaDisponibilidad ejecutar() {
        return new VistaDisponibilidad(
                disponibilidadRepositoryPort.obtenerEspaciosConEstadoActual(),
                Instant.now()
        );
    }
}
