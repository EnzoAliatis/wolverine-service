package org.ups.wolverine.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.wolverine.adapter.out.persistence.entity.ReservaEntity;
import org.ups.wolverine.domain.model.EstadoReserva;

import java.util.List;
import java.util.UUID;

public interface ReservaJpaRepository extends JpaRepository<ReservaEntity, UUID> {

    List<ReservaEntity> findByEstado(EstadoReserva estado);

    List<ReservaEntity> findByEspacioIdAndEstado(UUID espacioId, EstadoReserva estado);
}
