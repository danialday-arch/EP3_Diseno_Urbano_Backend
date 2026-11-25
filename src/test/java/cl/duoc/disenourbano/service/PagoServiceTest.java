package cl.duoc.disenourbano.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cl.duoc.disenourbano.dto.PagoRequest;
import cl.duoc.disenourbano.model.Pago;
import cl.duoc.disenourbano.model.Proyecto;
import cl.duoc.disenourbano.model.Rol;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.PagoRepository;
import cl.duoc.disenourbano.repository.ProyectoRepository;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PagoService pagoService;

    private Usuario cliente(Long id) {
        Usuario usuario = new Usuario("Ana Rojas", "ana@demo.cl", "clave", Rol.CLIENTE);
        usuario.setId(id);
        return usuario;
    }

    private Proyecto proyectoDe(Usuario duenio) {
        Proyecto proyecto = new Proyecto();
        proyecto.setStatus("PLANIFICADO");
        proyecto.setEstimatedCost(280000000L);
        proyecto.setCliente(duenio);
        return proyecto;
    }

    private PagoRequest datos(String correo) {
        return new PagoRequest(1L, "Ana Rojas", correo, "Av. Central 123", "Maipu");
    }

    @Test
    void elMontoEsElDiezPorCientoDelCosto() {
        Usuario ana = cliente(2L);
        when(usuarioRepository.findByCorreo("ana@demo.cl")).thenReturn(Optional.of(ana));
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyectoDe(ana)));
        when(pagoRepository.save(any(Pago.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Pago pago = pagoService.crear(datos("ana@correo.cl"), "ana@demo.cl");

        assertEquals(28000000L, pago.getMonto());
    }

    @Test
    void noSePuedePagarUnProyectoDeOtroCliente() {
        when(usuarioRepository.findByCorreo("ana@demo.cl")).thenReturn(Optional.of(cliente(2L)));
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyectoDe(cliente(7L))));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> pagoService.crear(datos("ana@correo.cl"), "ana@demo.cl"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    @Test
    void rechazaUnCorreoInvalido() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> pagoService.crear(datos("a@b"), "ana@demo.cl"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }
}
