package org.ups.wolverine.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.ups.wolverine.adapter.in.web.api.DisponibilidadApi;
import org.ups.wolverine.adapter.in.web.dto.VistaDisponibilidad;
import org.ups.wolverine.adapter.in.web.mapper.DisponibilidadDtoMapper;
import org.ups.wolverine.application.usecase.ConsultarDisponibilidadUseCase;

@RestController
public class DisponibilidadController implements DisponibilidadApi {

    private final ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase;
    private final DisponibilidadDtoMapper disponibilidadDtoMapper;

    public DisponibilidadController(ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase,
                                     DisponibilidadDtoMapper disponibilidadDtoMapper) {
        this.consultarDisponibilidadUseCase = consultarDisponibilidadUseCase;
        this.disponibilidadDtoMapper = disponibilidadDtoMapper;
    }

    @Override
    public ResponseEntity<VistaDisponibilidad> obtenerDisponibilidad() {
        VistaDisponibilidad dto = disponibilidadDtoMapper.aDto(consultarDisponibilidadUseCase.ejecutar());
        return ResponseEntity.ok(dto);
    }
}
