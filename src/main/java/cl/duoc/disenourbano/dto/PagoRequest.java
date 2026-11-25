package cl.duoc.disenourbano.dto;

public record PagoRequest(Long proyectoId, String nombre, String correo, String calle, String comuna) {
}
