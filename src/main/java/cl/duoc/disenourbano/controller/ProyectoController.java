package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.dto.ProyectoRequest;
import cl.duoc.disenourbano.model.Proyecto;
import cl.duoc.disenourbano.service.ProyectoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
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

import java.util.List;

@Profile({"proyectos", "default"})
@RestController
@RequestMapping("/api/v1/proyectos")
@Tag(name = "Proyectos", description = "Gestión del portafolio y proyectos de arquitectura y construcción")
public class ProyectoController {

    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los proyectos (acceso público para el portafolio)")
    public ResponseEntity<List<Proyecto>> listarTodos() {
        return ResponseEntity.ok(proyectoService.listar());
    }

    @GetMapping("/mios")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN', 'ARQUITECTO', 'COORDINADOR', 'DISENADOR', 'INGENIERO')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar proyectos del cliente autenticado")
    public ResponseEntity<List<Proyecto>> listarMios(Authentication auth) {
        return ResponseEntity.ok(proyectoService.listarDeCliente(auth.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Obtener detalle de un proyecto por ID")
    public ResponseEntity<Proyecto> obtenerPorId(@PathVariable Long id) {
        Proyecto proyecto = proyectoService.listar().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el proyecto."));
        return ResponseEntity.ok(proyecto);
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Obtener detalle de un proyecto por código comercial")
    public ResponseEntity<Proyecto> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(proyectoService.buscarPorCodigo(codigo));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear un nuevo proyecto")
    public ResponseEntity<Proyecto> crear(@Valid @RequestBody ProyectoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proyectoService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar un proyecto existente")
    public ResponseEntity<Proyecto> actualizar(@PathVariable Long id,
                                               @Valid @RequestBody ProyectoRequest request) {
        return ResponseEntity.ok(proyectoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar un proyecto (solo ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        proyectoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}