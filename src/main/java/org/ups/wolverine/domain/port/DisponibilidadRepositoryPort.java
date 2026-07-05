package org.ups.wolverine.domain.port;

import org.ups.wolverine.domain.model.Espacio;

import java.util.List;

public interface DisponibilidadRepositoryPort {

    List<Espacio> obtenerEspaciosConEstadoActual();
}
