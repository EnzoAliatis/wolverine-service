package org.ups.wolverine.unit.application.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.wolverine.application.usecase.ConsultarDisponibilidadUseCase;
import org.ups.wolverine.domain.model.Espacio;
import org.ups.wolverine.domain.model.EstadoDisponibilidad;
import org.ups.wolverine.domain.model.VistaDisponibilidad;
import org.ups.wolverine.domain.port.DisponibilidadRepositoryPort;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarDisponibilidadUseCaseTest {

    @Mock
    private DisponibilidadRepositoryPort disponibilidadRepositoryPort;

    @Test
    void devuelveTodosLosEspaciosConSuEstadoActual() {
        Instant ahora = Instant.now();
        Espacio libre = new Espacio(UUID.randomUUID(), "Cancha 1", ahora, ahora.plusSeconds(3600),
                EstadoDisponibilidad.LIBRE);
        Espacio ocupado = new Espacio(UUID.randomUUID(), "Cancha 2", ahora, ahora.plusSeconds(3600),
                EstadoDisponibilidad.OCUPADO);
        when(disponibilidadRepositoryPort.obtenerEspaciosConEstadoActual())
                .thenReturn(List.of(libre, ocupado));

        ConsultarDisponibilidadUseCase useCase =
                new ConsultarDisponibilidadUseCase(disponibilidadRepositoryPort);

        VistaDisponibilidad vista = useCase.ejecutar();

        assertThat(vista.espacios()).containsExactly(libre, ocupado);
        assertThat(vista.generadoEn()).isAfterOrEqualTo(ahora);
    }

    @Test
    void devuelveVistaVaciaCuandoNoHayEspacios() {
        when(disponibilidadRepositoryPort.obtenerEspaciosConEstadoActual())
                .thenReturn(List.of());

        ConsultarDisponibilidadUseCase useCase =
                new ConsultarDisponibilidadUseCase(disponibilidadRepositoryPort);

        VistaDisponibilidad vista = useCase.ejecutar();

        assertThat(vista.espacios()).isEmpty();
    }
}
