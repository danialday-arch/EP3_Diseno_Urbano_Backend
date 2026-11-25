package cl.duoc.disenourbano.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.disenourbano.dto.ProyectoRequest;
import cl.duoc.disenourbano.model.Proyecto;
import cl.duoc.disenourbano.repository.EntregableRepository;
import cl.duoc.disenourbano.repository.PagoRepository;
import cl.duoc.disenourbano.repository.ProyectoRepository;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private EntregableRepository entregableRepository;

    @Mock
    private PagoRepository pagoRepository;

    @InjectMocks
    private ProyectoService proyectoService;

    private ProyectoRequest datos(String codigo, Integer avance) {
        return new ProyectoRequest(codigo, "Torre Mirador", LocalDate.of(2026, 5, 1), "PLANIFICADO", avance, 1000000L, null, null);
    }

    @Test
    void crearGuardaElCodigoSinEspaciosYEnMayusculas() {
        when(proyectoRepository.existsByCode("PR010")).thenReturn(false);
        when(proyectoRepository.save(any(Proyecto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Proyecto creado = proyectoService.crear(datos(" pr010 ", 20));

        assertEquals("PR010", creado.getCode());
        assertEquals(20, creado.getProgress());
    }

    @Test
    void crearRechazaUnCodigoRepetido() {
        when(proyectoRepository.existsByCode("PR001")).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> proyectoService.crear(datos("PR001", 10)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(proyectoRepository, never()).save(any());
    }

    @Test
    void crearRechazaCamposConSoloEspacios() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> proyectoService.crear(datos("   ", 10)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void crearRechazaUnAvanceMayorA100() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> proyectoService.crear(datos("PR011", 150)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void noEliminaUnProyectoConPagos() {
        when(proyectoRepository.existsById(1L)).thenReturn(true);
        when(pagoRepository.existsByProyectoId(1L)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> proyectoService.eliminar(1L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(proyectoRepository, never()).deleteById(1L);
    }

    @Test
    void eliminaUnProyectoSinPagosJuntoConSusEntregables() {
        when(proyectoRepository.existsById(1L)).thenReturn(true);
        when(pagoRepository.existsByProyectoId(1L)).thenReturn(false);

        proyectoService.eliminar(1L);

        verify(entregableRepository).deleteByProyectoId(1L);
        verify(proyectoRepository).deleteById(1L);
    }
}
