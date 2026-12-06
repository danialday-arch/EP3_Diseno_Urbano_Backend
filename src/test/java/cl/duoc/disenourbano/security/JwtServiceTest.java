package cl.duoc.disenourbano.security;

import cl.duoc.disenourbano.model.Rol;
import cl.duoc.disenourbano.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "ClaveSecretaMuySeguraParaPruebasUnitariasDeDisenoUrbano2026!",
            3600000L
    );

    @Test
    void generarYLeerTokenExtraeClaimsCorrectamente() {
        Usuario usuario = new Usuario("Elena Arquitecta", "elena@duoc.cl", "hash", Rol.ARQUITECTO);

        String token = jwtService.generarToken(usuario);
        assertNotNull(token);

        Claims claims = jwtService.leerToken(token);
        assertEquals("elena@duoc.cl", claims.getSubject());
        assertEquals("ARQUITECTO", claims.get("rol"));
        assertEquals("Elena Arquitecta", claims.get("nombre"));
    }

    @Test
    void leerTokenAlteradoLanzaExcepcion() {
        assertThrows(JwtException.class, () -> jwtService.leerToken("token.invalido.firmado"));
    }
}