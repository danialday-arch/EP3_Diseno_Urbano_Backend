package cl.duoc.disenourbano.service;

import cl.duoc.disenourbano.dto.UsuarioRequest;
import cl.duoc.disenourbano.model.Rol;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void listarYListarClientesRetornanListas() {
        Usuario u1 = new Usuario("Cliente 1", "c1@duoc.cl", "hash", Rol.CLIENTE);
        when(usuarioRepository.findAll()).thenReturn(List.of(u1));
        when(usuarioRepository.findByRol(Rol.CLIENTE)).thenReturn(List.of(u1));

        assertEquals(1, usuarioService.listar().size());
        assertEquals(1, usuarioService.listarClientes().size());
    }

    @Test
    void crearUsuarioExitosoCodificaClaveYGuarda() {
        UsuarioRequest req = new UsuarioRequest("Carlos", "Carlos@Duoc.cl", "clave123", Rol.CLIENTE);
        when(usuarioRepository.existsByCorreo("carlos@duoc.cl")).thenReturn(false);
        when(passwordEncoder.encode("clave123")).thenReturn("encoded123");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario creado = usuarioService.crear(req);

        assertEquals("Carlos", creado.getNombre());
        assertEquals("carlos@duoc.cl", creado.getCorreo());
        assertEquals("encoded123", creado.getClave());
        assertEquals(Rol.CLIENTE, creado.getRol());
    }

    @Test
    void crearUsuarioCorreoInvalidoLanzaBadRequest() {
        UsuarioRequest req = new UsuarioRequest("Carlos", "correo-malo", "clave123", Rol.CLIENTE);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> usuarioService.crear(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void crearUsuarioClaveCortaLanzaBadRequest() {
        UsuarioRequest req = new UsuarioRequest("Carlos", "carlos@duoc.cl", "123", Rol.CLIENTE);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> usuarioService.crear(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void crearUsuarioDuplicadoLanzaConflict() {
        UsuarioRequest req = new UsuarioRequest("Carlos", "carlos@duoc.cl", "clave123", Rol.CLIENTE);
        when(usuarioRepository.existsByCorreo("carlos@duoc.cl")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> usuarioService.crear(req));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void actualizarUsuarioExitosoModificaDatos() {
        Usuario existente = new Usuario("Antiguo", "antiguo@duoc.cl", "hashOld", Rol.CLIENTE);
        ReflectionTestUtils.setField(existente, "id", 1L);
        UsuarioRequest req = new UsuarioRequest("Nuevo Nombre", "nuevo@duoc.cl", "nuevaClave123", Rol.ARQUITECTO);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByCorreo("nuevo@duoc.cl")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("nuevaClave123")).thenReturn("hashNew");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario actualizado = usuarioService.actualizar(1L, req);

        assertEquals("Nuevo Nombre", actualizado.getNombre());
        assertEquals("nuevo@duoc.cl", actualizado.getCorreo());
        assertEquals(Rol.ARQUITECTO, actualizado.getRol());
        assertEquals("hashNew", actualizado.getClave());
    }

    @Test
    void actualizarUsuarioInexistenteLanzaNotFound() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        UsuarioRequest req = new UsuarioRequest("Nombre", "n@duoc.cl", "123456", Rol.CLIENTE);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> usuarioService.actualizar(99L, req));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void eliminarPropioAdminLanzaConflict() {
        Usuario admin = new Usuario("Admin", "admin@duoc.cl", "hash", Rol.ADMIN);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.eliminar(1L, "admin@duoc.cl"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void eliminarOtroUsuarioExitoso() {
        Usuario cliente = new Usuario("Cliente", "cliente@duoc.cl", "hash", Rol.CLIENTE);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(cliente));

        usuarioService.eliminar(2L, "admin@duoc.cl");

        verify(usuarioRepository).deleteById(2L);
    }
}