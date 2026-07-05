package org.ups.wolverine.integration.adapter.out.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.ups.wolverine.adapter.out.persistence.DisponibilidadRepositoryAdapter;
import org.ups.wolverine.adapter.out.persistence.EspacioJpaRepository;
import org.ups.wolverine.adapter.out.persistence.ReservaJpaRepository;
import org.ups.wolverine.adapter.out.persistence.entity.EspacioEntity;
import org.ups.wolverine.adapter.out.persistence.entity.ReservaEntity;
import org.ups.wolverine.domain.model.CanalOrigen;
import org.ups.wolverine.domain.model.Espacio;
import org.ups.wolverine.domain.model.EstadoDisponibilidad;
import org.ups.wolverine.domain.model.EstadoReserva;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(DisponibilidadRepositoryAdapterIT.AdapterTestConfig.class)
class DisponibilidadRepositoryAdapterIT {

    @Autowired
    private EspacioJpaRepository espacioJpaRepository;

    @Autowired
    private ReservaJpaRepository reservaJpaRepository;

    @Autowired
    private DisponibilidadRepositoryAdapter disponibilidadRepositoryAdapter;

    @Test
    void marcaComoOcupadoUnEspacioConReservaConfirmada() {
        Instant ahora = Instant.now();
        UUID espacioOcupadoId = UUID.randomUUID();
        UUID espacioLibreId = UUID.randomUUID();
        espacioJpaRepository.save(new EspacioEntity(espacioOcupadoId, "Cancha 1", ahora, ahora.plusSeconds(3600)));
        espacioJpaRepository.save(new EspacioEntity(espacioLibreId, "Cancha 2", ahora, ahora.plusSeconds(3600)));
        reservaJpaRepository.save(new ReservaEntity(UUID.randomUUID(), espacioOcupadoId,
                EstadoReserva.CONFIRMADA, CanalOrigen.INSTAGRAM, ahora));

        List<Espacio> espacios = disponibilidadRepositoryAdapter.obtenerEspaciosConEstadoActual();

        assertThat(espacios).hasSize(2);
        assertThat(estadoDe(espacios, espacioOcupadoId)).isEqualTo(EstadoDisponibilidad.OCUPADO);
        assertThat(estadoDe(espacios, espacioLibreId)).isEqualTo(EstadoDisponibilidad.LIBRE);
    }

    @Test
    void unaReservaCanceladaNoOcupaElEspacio() {
        Instant ahora = Instant.now();
        UUID espacioId = UUID.randomUUID();
        espacioJpaRepository.save(new EspacioEntity(espacioId, "Cancha 3", ahora, ahora.plusSeconds(3600)));
        reservaJpaRepository.save(new ReservaEntity(UUID.randomUUID(), espacioId,
                EstadoReserva.CANCELADA, CanalOrigen.WHATSAPP, ahora));

        List<Espacio> espacios = disponibilidadRepositoryAdapter.obtenerEspaciosConEstadoActual();

        assertThat(estadoDe(espacios, espacioId)).isEqualTo(EstadoDisponibilidad.LIBRE);
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void dosConfirmacionesCasiSimultaneasSobreElMismoEspacioNoProducenEstadoContradictorio() throws InterruptedException {
        Instant ahora = Instant.now();
        UUID espacioId = UUID.randomUUID();
        espacioJpaRepository.save(new EspacioEntity(espacioId, "Cancha Concurrencia", ahora, ahora.plusSeconds(3600)));

        int hilos = 2;
        ExecutorService executorService = Executors.newFixedThreadPool(hilos);
        CountDownLatch listos = new CountDownLatch(hilos);
        CountDownLatch salida = new CountDownLatch(1);
        try {
            for (int i = 0; i < hilos; i++) {
                CanalOrigen canal = i == 0 ? CanalOrigen.WHATSAPP : CanalOrigen.INSTAGRAM;
                executorService.submit(() -> {
                    listos.countDown();
                    try {
                        salida.await(5, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    reservaJpaRepository.save(new ReservaEntity(
                            UUID.randomUUID(), espacioId, EstadoReserva.CONFIRMADA, canal, Instant.now()));
                });
            }
            listos.await(5, TimeUnit.SECONDS);
            salida.countDown();
            executorService.shutdown();
            executorService.awaitTermination(5, TimeUnit.SECONDS);

            List<Espacio> espacios = disponibilidadRepositoryAdapter.obtenerEspaciosConEstadoActual();

            assertThat(espacios).filteredOn(espacio -> espacio.id().equals(espacioId)).hasSize(1);
            assertThat(estadoDe(espacios, espacioId)).isEqualTo(EstadoDisponibilidad.OCUPADO);
        } finally {
            reservaJpaRepository.findAll().stream()
                    .filter(reserva -> reserva.getEspacioId().equals(espacioId))
                    .forEach(reserva -> reservaJpaRepository.deleteById(reserva.getId()));
            espacioJpaRepository.deleteById(espacioId);
        }
    }

    private EstadoDisponibilidad estadoDe(List<Espacio> espacios, UUID espacioId) {
        return espacios.stream()
                .filter(espacio -> espacio.id().equals(espacioId))
                .findFirst()
                .orElseThrow()
                .estadoActual();
    }

    @TestConfiguration
    static class AdapterTestConfig {
        @Bean
        DisponibilidadRepositoryAdapter disponibilidadRepositoryAdapter(
                EspacioJpaRepository espacioJpaRepository, ReservaJpaRepository reservaJpaRepository) {
            return new DisponibilidadRepositoryAdapter(espacioJpaRepository, reservaJpaRepository);
        }
    }
}
