package cl.duoc.disenourbano.dto;

import cl.duoc.disenourbano.model.Rol;

public record UsuarioRequest(String nombre, String correo, String clave, Rol rol) {
}
