package cl.duoc.disenourbano.dto;

public record LoginResponse(String token, String nombre, String correo, String rol) {
}
