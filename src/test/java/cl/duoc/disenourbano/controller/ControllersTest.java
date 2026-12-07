package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.dto.*;
import cl.duoc.disenourbano.model.*;
import cl.duoc.disenourbano.repository.*;
import cl.duoc.disenourbano.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ControllersTest {

    private final Authentication auth = new UsernamePasswordAuthenticationToken("admin@duoc.cl", null);

    @Test
    void authControllerEndpoints() {
        AuthService service = mock(AuthService.class);
        AuthController controller = new AuthController(service);
        LoginRequest req = new LoginRequest("admin@duoc.cl", "123456");
        LoginResponse resp = new LoginResponse("tok", "Admin", "admin@duoc.cl", "ADMIN");
        Usuario u = new Usuario("Admin", "admin@duoc.cl", "hash", Rol.ADMIN);

        when(service.login(req)).thenReturn(resp);
        when(service.renovar("admin@duoc.cl")).thenReturn(resp);
        when(service.perfil("admin@duoc.cl")).thenReturn(u);

        assertEquals("tok", controller.login(req).token());
        assertEquals("tok", controller.renovar(auth).token());
        assertEquals("admin@duoc.cl", controller.perfil(auth).getCorreo());
    }

    @Test
    void usuarioControllerEndpoints() {
        UsuarioService service = mock(UsuarioService.class);
        UsuarioController controller = new UsuarioController(service);
        Usuario u = new Usuario("User", "u@duoc.cl", "hash", Rol.CLIENTE);
        UsuarioRequest req = new UsuarioRequest("User", "u@duoc.cl", "123456", Rol.CLIENTE);

        when(service.listar()).thenReturn(List.of(u));
        when(service.listarClientes()).thenReturn(List.of(u));
        when(service.crear(req)).thenReturn(u);
        when(service.actualizar(1L, req)).thenReturn(u);

        assertEquals(1, controller.listar().size());
        assertEquals(1, controller.listarClientes().size());
        assertEquals(HttpStatus.CREATED, controller.crear(req).getStatusCode());
        assertEquals("User", controller.actualizar(1L, req).getNombre());
        assertEquals(HttpStatus.NO_CONTENT, controller.eliminar(1L, auth).getStatusCode());
    }

    @Test
    void proyectoControllerEndpoints() {
        ProyectoService service = mock(ProyectoService.class);
        ProyectoController controller = new ProyectoController(service);
        Proyecto p = new Proyecto();
        ReflectionTestUtils.setField(p, "id", 1L);
        ProyectoRequest req = mock(ProyectoRequest.class);

        when(service.listar()).thenReturn(List.of(p));
        when(service.listarDeCliente("admin@duoc.cl")).thenReturn(List.of(p));
        when(service.buscarPorCodigo("PRJ-1")).thenReturn(p);
        when(service.crear(req)).thenReturn(p);
        when(service.actualizar(1L, req)).thenReturn(p);

        assertEquals(1, controller.listarTodos().getBody().size());
        assertEquals(1, controller.listarMios(auth).getBody().size());
        assertEquals(p, controller.obtenerPorId(1L).getBody());
        assertThrows(ResponseStatusException.class, () -> controller.obtenerPorId(99L));
        assertEquals(p, controller.obtenerPorCodigo("PRJ-1").getBody());
        assertEquals(HttpStatus.CREATED, controller.crear(req).getStatusCode());
        assertEquals(HttpStatus.OK, controller.actualizar(1L, req).getStatusCode());
        assertEquals(HttpStatus.NO_CONTENT, controller.eliminar(1L).getStatusCode());
    }

    @Test
    void entregableControllerEndpoints() {
        EntregableService service = mock(EntregableService.class);
        EntregableController controller = new EntregableController(service);
        Proyecto p = new Proyecto();
        ReflectionTestUtils.setField(p, "id", 10L);
        Entregable e = new Entregable();
        ReflectionTestUtils.setField(e, "proyecto", p);
        EntregableRequest req = mock(EntregableRequest.class);
        RevisionRequest rev = new RevisionRequest(true, "OK");

        when(service.listar()).thenReturn(List.of(e));
        when(service.listarDeCliente("admin@duoc.cl")).thenReturn(List.of(e));
        when(service.crear(req, "admin@duoc.cl")).thenReturn(e);
        when(service.revisar(eq(1L), any(), eq("admin@duoc.cl"))).thenReturn(e);

        assertEquals(1, controller.listarTodos().getBody().size());
        assertEquals(1, controller.listarMios(auth).getBody().size());
        assertEquals(1, controller.listarPorProyecto(10L).getBody().size());
        assertEquals(HttpStatus.CREATED, controller.crear(req, auth).getStatusCode());
        assertEquals(HttpStatus.OK, controller.revisar(1L, rev, auth).getStatusCode());
        assertEquals(HttpStatus.OK, controller.aprobar(1L, auth).getStatusCode());
        assertEquals(HttpStatus.OK, controller.apelar(1L, Map.of("observacion", "Corregir"), auth).getStatusCode());
    }

    @Test
    void pagoControllerEndpoints() {
        PagoService service = mock(PagoService.class);
        PagoController controller = new PagoController(service);
        Pago pago = new Pago();
        PagoRequest req = mock(PagoRequest.class);

        when(service.listar()).thenReturn(List.of(pago));
        when(service.listarDeCliente("admin@duoc.cl")).thenReturn(List.of(pago));
        when(service.crear(req, "admin@duoc.cl")).thenReturn(pago);
        when(service.reembolsar(1L)).thenReturn(pago);

        assertEquals(1, controller.listarTodos().getBody().size());
        assertEquals(1, controller.listarMios(auth).getBody().size());
        assertEquals(HttpStatus.CREATED, controller.registrarPago(req, auth).getStatusCode());
        assertEquals(HttpStatus.OK, controller.reembolsar(1L).getStatusCode());
    }

    @Test
    void auditoriaControllerEndpoints() {
        RegistroAuditoriaRepository repo = mock(RegistroAuditoriaRepository.class);
        AuditoriaController controller = new AuditoriaController(repo);
        RegistroAuditoria reg = new RegistroAuditoria();
        when(repo.findAll()).thenReturn(List.of(reg));
        when(repo.save(reg)).thenReturn(reg);

        assertEquals(1, controller.listar().size());
        assertEquals(reg, controller.registrar(reg));
    }

    @Test
    void contabilidadControllerEndpoints() {
        AsientoContableRepository repo = mock(AsientoContableRepository.class);
        ContabilidadController controller = new ContabilidadController(repo);
        AsientoContable ingreso = new AsientoContable();
        ReflectionTestUtils.setField(ingreso, "tipo", "INGRESO");
        ReflectionTestUtils.setField(ingreso, "monto", 1000.0);
        AsientoContable egreso = new AsientoContable();
        ReflectionTestUtils.setField(egreso, "tipo", "EGRESO");
        ReflectionTestUtils.setField(egreso, "monto", 400.0);

        when(repo.findAll()).thenReturn(List.of(ingreso, egreso));
        when(repo.save(ingreso)).thenReturn(ingreso);

        assertEquals(2, controller.listar().size());
        assertEquals(ingreso, controller.crear(ingreso));
        Map<String, Double> bal = controller.balance();
        assertEquals(1000.0, bal.get("ingresos"));
        assertEquals(400.0, bal.get("egresos"));
        assertEquals(600.0, bal.get("saldo"));
    }

    @Test
    void notificacionControllerEndpoints() {
        NotificacionRepository repo = mock(NotificacionRepository.class);
        NotificacionController controller = new NotificacionController(repo);
        Notificacion n = new Notificacion();
        when(repo.findAll()).thenReturn(List.of(n));
        when(repo.findByDestinatarioOrderByFechaDesc("u@duoc.cl")).thenReturn(List.of(n));
        when(repo.findById(1L)).thenReturn(Optional.of(n));
        when(repo.save(n)).thenReturn(n);

        assertEquals(1, controller.listar(null).size());
        assertEquals(1, controller.listar("u@duoc.cl").size());
        assertEquals(n, controller.crear(n));
        assertTrue(controller.marcarLeida(1L).getLeida());
    }

    @Test
    void gatewayProxyControllerEndpoints() {
        GatewayProxyController gateway = new GatewayProxyController();
        MockHttpServletRequest reqDesconocida = new MockHttpServletRequest("GET", "/api/desconocido");
        assertEquals(HttpStatus.NOT_FOUND, gateway.proxy(reqDesconocida, null).getStatusCode());

        MockHttpServletRequest reqNombreReal = new MockHttpServletRequest("GET", "/api/v1/proyectos");
        assertEquals(HttpStatus.NOT_FOUND, gateway.proxy(reqNombreReal, null).getStatusCode());

        MockHttpServletRequest reqCaida = new MockHttpServletRequest("GET", "/api/v1/obras");
        reqCaida.addHeader("Authorization", "Bearer tok");
        assertEquals(HttpStatus.BAD_GATEWAY, gateway.proxy(reqCaida, null).getStatusCode());

        assertEquals("http://localhost:8083/api/v1/proyectos/5", gateway.destino("/api/v1/obras/5"));
        assertEquals("http://localhost:8084/api/v1/entregables/mios", gateway.destino("/api/v1/avances/mios"));
        assertEquals("http://localhost:8085/api/v1/pagos/3/reembolsar", gateway.destino("/api/v1/adelantos/3/reembolsar"));
        assertEquals("http://localhost:8081/api/v1/auth/login", gateway.destino("/api/v1/acceso/login"));
        assertEquals("http://localhost:8082/api/v1/usuarios", gateway.destino("/api/v1/cuentas"));
        assertNull(gateway.destino("/api/v1/obrasx"));

        assertEquals(8, gateway.health().getBody().size());
    }
}