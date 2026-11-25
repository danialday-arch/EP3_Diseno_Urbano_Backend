package cl.duoc.disenourbano.dto;

import java.time.LocalDate;

public record EntregableRequest(Long proyectoId, String descripcion, String version, LocalDate fecha) {
}
