package org.ups.wolverine.adapter.out.persistence;

import org.springframework.stereotype.Component;
import org.ups.wolverine.adapter.out.persistence.entity.EspacioEntity;
import org.ups.wolverine.adapter.out.persistence.entity.ReservaEntity;
import org.ups.wolverine.domain.model.Espacio;
import org.ups.wolverine.domain.model.EstadoDisponibilidad;
import org.ups.wolverine.domain.model.EstadoReserva;
import org.ups.wolverine.domain.model.Reserva;
import org.ups.wolverine.domain.port.DisponibilidadRepositoryPort;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class DisponibilidadRepositoryAdapter implements DisponibilidadRepositoryPort {

    private final EspacioJpaRepository espacioJpaRepository;
    private final ReservaJpaRepository reservaJpaRepository;

    public DisponibilidadRepositoryAdapter(EspacioJpaRepository espacioJpaRepository,
                                            ReservaJpaRepository reservaJpaRepository) {
        this.espacioJpaRepository = espacioJpaRepository;
        this.reservaJpaRepository = reservaJpaRepository;
    }

    @Override
    public List<Espacio> obtenerEspaciosConEstadoActual() {
        Set<UUID> espaciosOcupados = reservaJpaRepository.findByEstado(EstadoReserva.CONFIRMADA)
                .stream()
                .map(this::aReservaDeDominio)
                .map(Reserva::espacioId)
                .collect(Collectors.toSet());

        return espacioJpaRepository.findAll()
                .stream()
                .map(entity -> aEspacioDeDominio(entity, espaciosOcupados))
                .toList();
    }

    private Reserva aReservaDeDominio(ReservaEntity entity) {
        return new Reserva(entity.getId(), entity.getEspacioId(), entity.getEstado(),
                entity.getCanalOrigen(), entity.getFechaConfirmacion());
    }

    private Espacio aEspacioDeDominio(EspacioEntity entity, Set<UUID> espaciosOcupados) {
        EstadoDisponibilidad estado = espaciosOcupados.contains(entity.getId())
                ? EstadoDisponibilidad.OCUPADO
                : EstadoDisponibilidad.LIBRE;
        return new Espacio(entity.getId(), entity.getNombre(), entity.getDesde(), entity.getHasta(), estado);
    }
}
