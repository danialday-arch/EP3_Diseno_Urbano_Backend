package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.dto.ProyectoRequest;
import cl.duoc.disenourbano.model.Proyecto;
import cl.duoc.disenourbano.service.ProyectoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/proyectos")
@Tag(name = "Proyectos", description = "CRUD de los proyectos del estudio")
public class ProyectoController {

    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    @GetMapping
    @Operation(summary = "Lista todos los proyectos (público)")
    public List<Proyecto> listar() {
        return proyectoService.listar();
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Busca un proyecto por su código (público)")
    public Proyecto buscarPorCodigo(@PathVariable("codigo") String codigo) {
        return proyectoService.buscarPorCodigo(codigo);
    }

    @GetMapping("/mios")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Lista los proyectos del cliente que inició sesión")
    public List<Proyecto> misProyectos(Authentication autenticacion) {
        return proyectoService.listarDeCliente(autenticacion.getName());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea un proyecto (solo administrador)")
    public ResponseEntity<Proyecto> crear(@RequestBody ProyectoRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proyectoService.crear(datos));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza un proyecto (solo administrador)")
    public Proyecto actualizar(@PathVariable("id") Long id, @RequestBody ProyectoRequest datos) {
        return proyectoService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina un proyecto sin pagos (solo administrador)")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        proyectoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
