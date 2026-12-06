package cl.duoc.disenourbano.service;

import cl.duoc.disenourbano.dto.LoginRequest;
import cl.duoc.disenourbano.dto.LoginResponse;
import cl.duoc.disenourbano.model.Rol;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import cl.duoc.disenourbano.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void loginExitosoRetornaTokenYDatos() {
        Usuario usuario = new Usuario("Ana Admin", "admin@duoc.cl", "hashClave", Rol.ADMIN);
        when(usuarioRepository.findByCorreo("admin@duoc.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("123456", "hashClave")).thenReturn(true);
        when(jwtService.generarToken(usuario)).thenReturn("token-jwt-valido");

        LoginResponse res = authService.login(new LoginRequest("  ADMIN@duoc.cl ", "123456"));

        assertEquals("token-jwt-valido", res.token());
        assertEquals("Ana Admin", res.nombre());
        assertEquals("admin@duoc.cl", res.correo());
        assertEquals("ADMIN", res.rol());
    }

    @Test
    void loginConCamposVaciosLanzaBadRequest() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.login(new LoginRequest("", "123456")));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void loginUsuarioNoEncontradoLanzaUnauthorized() {
        when(usuarioRepository.findByCorreo("noexiste@duoc.cl")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.login(new LoginRequest("noexiste@duoc.cl", "123456")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void loginClaveIncorrectaLanzaUnauthorized() {
        Usuario usuario = new Usuario("Cliente", "cliente@duoc.cl", "hashReal", Rol.CLIENTE);
        when(usuarioRepository.findByCorreo("cliente@duoc.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("malaClave", "hashReal")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.login(new LoginRequest("cliente@duoc.cl", "malaClave")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void renovarSesionValidaGeneraNuevoToken() {
        Usuario usuario = new Usuario("Arq", "arq@duoc.cl", "hash", Rol.ARQUITECTO);
        when(usuarioRepository.findByCorreo("arq@duoc.cl")).thenReturn(Optional.of(usuario));
        when(jwtService.generarToken(usuario)).thenReturn("nuevo-token");

        LoginResponse res = authService.renovar("arq@duoc.cl");

        assertEquals("nuevo-token", res.token());
        assertEquals("ARQUITECTO", res.rol());
    }

    @Test
    void perfilInexistenteLanzaUnauthorized() {
        when(usuarioRepository.findByCorreo("perdido@duoc.cl")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.perfil("perdido@duoc.cl"));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }
}