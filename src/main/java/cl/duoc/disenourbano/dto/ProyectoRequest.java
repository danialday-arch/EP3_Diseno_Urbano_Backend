package cl.duoc.disenourbano.dto;

import java.time.LocalDate;

public record ProyectoRequest(
        String code,
        String name,
        LocalDate startDate,
        String status,
        Integer progress,
        Long estimatedCost,
        String image,
        Long clienteId) {
}
