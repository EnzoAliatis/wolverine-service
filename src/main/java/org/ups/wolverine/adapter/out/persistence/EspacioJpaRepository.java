package org.ups.wolverine.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.wolverine.adapter.out.persistence.entity.EspacioEntity;

import java.util.UUID;

public interface EspacioJpaRepository extends JpaRepository<EspacioEntity, UUID> {
}
