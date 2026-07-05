package org.ups.wolverine.adapter.in.web.mapper;

import org.springframework.stereotype.Component;
import org.ups.wolverine.adapter.in.web.dto.EspacioDisponibilidad;
import org.ups.wolverine.adapter.in.web.dto.EstadoDisponibilidad;
import org.ups.wolverine.adapter.in.web.dto.VistaDisponibilidad;
import org.ups.wolverine.domain.model.Espacio;

import java.time.ZoneOffset;

@Component
public class DisponibilidadDtoMapper {

    public VistaDisponibilidad aDto(org.ups.wolverine.domain.model.VistaDisponibilidad vista) {
        VistaDisponibilidad dto = new VistaDisponibilidad();
        vista.espacios().forEach(espacio -> dto.addEspaciosItem(aDto(espacio)));
        dto.setGeneradoEn(vista.generadoEn().atOffset(ZoneOffset.UTC));
        return dto;
    }

    private EspacioDisponibilidad aDto(Espacio espacio) {
        return new EspacioDisponibilidad()
                .espacioId(espacio.id())
                .nombre(espacio.nombre())
                .estado(aDto(espacio.estadoActual()))
                .desde(espacio.desde().atOffset(ZoneOffset.UTC))
                .hasta(espacio.hasta().atOffset(ZoneOffset.UTC));
    }

    private EstadoDisponibilidad aDto(org.ups.wolverine.domain.model.EstadoDisponibilidad estado) {
        return EstadoDisponibilidad.valueOf(estado.name());
    }
}
