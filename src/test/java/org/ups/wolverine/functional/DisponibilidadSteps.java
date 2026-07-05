package org.ups.wolverine.functional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.ups.wolverine.adapter.out.persistence.EspacioJpaRepository;
import org.ups.wolverine.adapter.out.persistence.ReservaJpaRepository;
import org.ups.wolverine.adapter.out.persistence.entity.EspacioEntity;
import org.ups.wolverine.adapter.out.persistence.entity.ReservaEntity;
import org.ups.wolverine.domain.model.CanalOrigen;
import org.ups.wolverine.domain.model.EstadoReserva;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class DisponibilidadSteps {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Autowired
    private EspacioJpaRepository espacioJpaRepository;

    @Autowired
    private ReservaJpaRepository reservaJpaRepository;

    private final List<UUID> espaciosOcupadosEsperados = new ArrayList<>();
    private final List<UUID> espaciosSinReservaEsperados = new ArrayList<>();
    private UUID espacioLibreEsperado;
    private Instant momentoConfirmacion;
    private Instant momentoAntesDeConsultar;
    private JsonNode vistaDisponibilidad;

    @Before
    public void limpiarDatos() {
        reservaJpaRepository.deleteAll();
        espacioJpaRepository.deleteAll();
        espaciosOcupadosEsperados.clear();
        espaciosSinReservaEsperados.clear();
        espacioLibreEsperado = null;
        momentoConfirmacion = null;
        momentoAntesDeConsultar = null;
        vistaDisponibilidad = null;
    }

    @Dado("que existen reservas confirmadas en el sistema")
    public void queExistenReservasConfirmadasEnElSistema() {
        UUID espacioOcupado = crearEspacio("Cancha 1");
        espacioLibreEsperado = crearEspacio("Cancha 2");
        confirmarReserva(espacioOcupado, CanalOrigen.WHATSAPP);
        espaciosOcupadosEsperados.add(espacioOcupado);
    }

    @Cuando("el dueño abre la vista de disponibilidad")
    public void elDuenoAbreLaVistaDeDisponibilidad() throws Exception {
        momentoAntesDeConsultar = Instant.now();
        consultarVistaDisponibilidad();
    }

    @Entonces("ve los espacios ocupados y los libres actualizados al momento presente")
    public void veLosEspaciosOcupadosYLosLibresActualizados() {
        assertThat(estadoDe(espaciosOcupadosEsperados.get(0))).isEqualTo("OCUPADO");
        assertThat(estadoDe(espacioLibreEsperado)).isEqualTo("LIBRE");
    }

    @Dado("que un cliente acaba de confirmar una reserva")
    public void queUnClienteAcabaDeConfirmarUnaReserva() {
        UUID espacio = crearEspacio("Cancha 3");
        confirmarReserva(espacio, CanalOrigen.FORMULARIO_WEB);
        momentoConfirmacion = Instant.now();
        espaciosOcupadosEsperados.add(espacio);
    }

    @Cuando("el dueño consulta la vista")
    public void elDuenoConsultaLaVista() throws Exception {
        consultarVistaDisponibilidad();
    }

    @Entonces("el nuevo espacio aparece bloqueado en menos de 5 segundos")
    public void elNuevoEspacioApareceBloqueadoEnMenosDe5Segundos() {
        long segundosTranscurridos = ChronoUnit.SECONDS.between(momentoConfirmacion, Instant.now());
        assertThat(segundosTranscurridos).isLessThan(5);
        assertThat(estadoDe(espaciosOcupadosEsperados.get(espaciosOcupadosEsperados.size() - 1)))
                .isEqualTo("OCUPADO");
    }

    @Dado("que el dueño gestiona reservas provenientes de distintos canales, WhatsApp, Instagram y formulario web")
    public void queElDuenoGestionaReservasDeDistintosCanales() {
        UUID espacioWhatsapp = crearEspacio("Turno WhatsApp");
        UUID espacioInstagram = crearEspacio("Turno Instagram");
        UUID espacioFormulario = crearEspacio("Turno Formulario Web");
        confirmarReserva(espacioWhatsapp, CanalOrigen.WHATSAPP);
        confirmarReserva(espacioInstagram, CanalOrigen.INSTAGRAM);
        confirmarReserva(espacioFormulario, CanalOrigen.FORMULARIO_WEB);
        espaciosOcupadosEsperados.add(espacioWhatsapp);
        espaciosOcupadosEsperados.add(espacioInstagram);
        espaciosOcupadosEsperados.add(espacioFormulario);
    }

    @Cuando("accede a la vista de disponibilidad")
    public void accedeALaVistaDeDisponibilidad() throws Exception {
        consultarVistaDisponibilidad();
    }

    @Entonces("todos los espacios se muestran en una sola pantalla sin necesidad de alternar entre aplicaciones")
    public void todosLosEspaciosSeMuestranEnUnaSolaPantalla() {
        assertThat(vistaDisponibilidad.get("espacios")).hasSize(espaciosOcupadosEsperados.size());
        for (UUID espacioId : espaciosOcupadosEsperados) {
            assertThat(estadoDe(espacioId)).isEqualTo("OCUPADO");
        }
    }

    @Dado("que existen espacios sin ninguna reserva registrada")
    public void queExistenEspaciosSinNingunaReservaRegistrada() {
        espaciosSinReservaEsperados.add(crearEspacio("Cancha Sin Reservas 1"));
        espaciosSinReservaEsperados.add(crearEspacio("Cancha Sin Reservas 2"));
    }

    @Dado("que un espacio tiene una reserva confirmada y otro espacio espera una confirmación que no llega a tiempo")
    public void queUnEspacioTieneReservaConfirmadaYOtroEsperaUnaConfirmacionQueNoLlegaATiempo() {
        UUID espacioConConfirmacion = crearEspacio("Cancha Confirmada");
        confirmarReserva(espacioConConfirmacion, CanalOrigen.WHATSAPP);
        espaciosOcupadosEsperados.add(espacioConConfirmacion);

        // Representa una reserva cuyo canal de origen sufre latencia/caída: el espacio existe,
        // pero la confirmación aún no llegó a la base de datos al momento de la consulta.
        UUID espacioConConfirmacionPendiente = crearEspacio("Cancha Confirmación Pendiente");
        espaciosSinReservaEsperados.add(espacioConConfirmacionPendiente);
    }

    @Entonces("todos los espacios aparecen libres sin errores")
    public void todosLosEspaciosAparecenLibresSinErrores() {
        assertThat(vistaDisponibilidad.get("espacios")).hasSize(espaciosSinReservaEsperados.size());
        for (UUID espacioId : espaciosSinReservaEsperados) {
            assertThat(estadoDe(espacioId)).isEqualTo("LIBRE");
        }
    }

    @Entonces("la vista responde sin error mostrando el último estado conocido de cada espacio")
    public void laVistaRespondeSinErrorMostrandoElUltimoEstadoConocidoDeCadaEspacio() {
        for (UUID espacioId : espaciosOcupadosEsperados) {
            assertThat(estadoDe(espacioId)).isEqualTo("OCUPADO");
        }
        for (UUID espacioId : espaciosSinReservaEsperados) {
            assertThat(estadoDe(espacioId)).isEqualTo("LIBRE");
        }
    }

    @Entonces("la respuesta incluye un momento de generación válido y reciente")
    public void laRespuestaIncluyeUnMomentoDeGeneracionValidoYReciente() {
        assertThat(vistaDisponibilidad.has("generadoEn")).isTrue();
        Instant generadoEn = Instant.parse(vistaDisponibilidad.get("generadoEn").asText());
        assertThat(generadoEn).isAfterOrEqualTo(momentoAntesDeConsultar);
        assertThat(generadoEn).isBeforeOrEqualTo(Instant.now());
    }

    private void consultarVistaDisponibilidad() throws Exception {
        MvcResult result = mockMvc.perform(get("/disponibilidad"))
                .andExpect(status().isOk())
                .andReturn();
        vistaDisponibilidad = objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private String estadoDe(UUID espacioId) {
        for (JsonNode espacio : vistaDisponibilidad.get("espacios")) {
            if (espacio.get("espacioId").asText().equals(espacioId.toString())) {
                return espacio.get("estado").asText();
            }
        }
        throw new IllegalStateException("Espacio no encontrado en la vista de disponibilidad: " + espacioId);
    }

    private UUID crearEspacio(String nombre) {
        UUID id = UUID.randomUUID();
        Instant ahora = Instant.now();
        espacioJpaRepository.save(new EspacioEntity(id, nombre, ahora, ahora.plusSeconds(3600)));
        return id;
    }

    private void confirmarReserva(UUID espacioId, CanalOrigen canalOrigen) {
        reservaJpaRepository.save(new ReservaEntity(
                UUID.randomUUID(), espacioId, EstadoReserva.CONFIRMADA, canalOrigen, Instant.now()));
    }
}
