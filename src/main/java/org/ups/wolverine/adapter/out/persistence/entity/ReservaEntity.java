package org.ups.wolverine.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.ups.wolverine.domain.model.CanalOrigen;
import org.ups.wolverine.domain.model.EstadoReserva;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reserva")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservaEntity {

    @Id
    private UUID id;

    private UUID espacioId;

    @Enumerated(EnumType.STRING)
    private EstadoReserva estado;

    @Enumerated(EnumType.STRING)
    private CanalOrigen canalOrigen;

    private Instant fechaConfirmacion;
}
