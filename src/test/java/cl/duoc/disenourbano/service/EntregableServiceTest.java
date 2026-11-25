package cl.duoc.disenourbano.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cl.duoc.disenourbano.dto.EntregableRequest;
import cl.duoc.disenourbano.dto.RevisionRequest;
import cl.duoc.disenourbano.model.Entregable;
import cl.duoc.disenourbano.model.EstadoEntregable;
import cl.duoc.disenourbano.model.Proyecto;
import cl.duoc.disenourbano.model.Rol;
import cl.duoc.disenourbano.model.TipoEntregable;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.EntregableRepository;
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
class EntregableServiceTest {

    @Mock
    private EntregableRepository entregableRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private EntregableService entregableService;

    private Usuario usuario(Long id, String correo, Rol rol) {
        Usuario usuario = new Usuario("Prueba", correo, "clave", rol);
        usuario.setId(id);
        return usuario;
    }

    private Entregable pendienteDe(Usuario cliente) {
        Proyecto proyecto = new Proyecto();
        proyecto.setCliente(cliente);
        Entregable entregable = new Entregable();
        entregable.setEstado(EstadoEntregable.PENDIENTE);
        entregable.setProyecto(proyecto);
        return entregable;
    }

    @Test
    void elTipoDependeDelRolYActualizaElHitoDelProyecto() {
        Proyecto proyecto = new Proyecto();
        proyecto.setStatus("PLANIFICADO");
        when(usuarioRepository.findByCorreo("arquitecto@demo.cl"))
                .thenReturn(Optional.of(usuario(3L, "arquitecto@demo.cl", Rol.ARQUITECTO)));
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));
        when(entregableRepository.save(any(Entregable.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Entregable creado = entregableService.crear(new EntregableRequest(1L, "Planta primer piso", null, null), "arquitecto@demo.cl");

        assertEquals(TipoEntregable.PLANO, creado.getTipo());
        assertEquals(EstadoEntregable.PENDIENTE, creado.getEstado());
        assertEquals("Plano 1.0", proyecto.getLastDeliverable());
    }

    @Test
    void elCoordinadorNoPuedeSubirEntregables() {
        when(usuarioRepository.findByCorreo("coordinador@demo.cl"))
                .thenReturn(Optional.of(usuario(4L, "coordinador@demo.cl", Rol.COORDINADOR)));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> entregableService.crear(new EntregableRequest(1L, "Informe", null, null), "coordinador@demo.cl"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    @Test
    void unClienteNoPuedeRevisarEntregablesDeOtroCliente() {
        Entregable entregable = pendienteDe(usuario(2L, "ana@demo.cl", Rol.CLIENTE));
        when(entregableRepository.findById(9L)).thenReturn(Optional.of(entregable));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> entregableService.revisar(9L, new RevisionRequest(true, null), "otro@demo.cl"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    @Test
    void apelarExigeUnaObservacion() {
        Entregable entregable = pendienteDe(usuario(2L, "ana@demo.cl", Rol.CLIENTE));
        when(entregableRepository.findById(9L)).thenReturn(Optional.of(entregable));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> entregableService.revisar(9L, new RevisionRequest(false, "   "), "ana@demo.cl"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void elClienteApruebaSuEntregable() {
        Entregable entregable = pendienteDe(usuario(2L, "ana@demo.cl", Rol.CLIENTE));
        when(entregableRepository.findById(9L)).thenReturn(Optional.of(entregable));
        when(entregableRepository.save(entregable)).thenReturn(entregable);

        Entregable revisado = entregableService.revisar(9L, new RevisionRequest(true, "Todo bien"), "ana@demo.cl");

        assertEquals(EstadoEntregable.APROBADO, revisado.getEstado());
        assertEquals("Todo bien", revisado.getObservacion());
    }
}
