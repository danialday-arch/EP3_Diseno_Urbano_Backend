package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.dto.EntregableRequest;
import cl.duoc.disenourbano.dto.RevisionRequest;
import cl.duoc.disenourbano.model.Entregable;
import cl.duoc.disenourbano.service.EntregableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Profile({"entregables", "default"})
@RestController
@RequestMapping("/api/v1/entregables")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Entregables", description = "Flujo de entregables técnicos y aprobación/apelación del cliente")
public class EntregableController {

    private final EntregableService entregableService;

    public EntregableController(EntregableService entregableService) {
        this.entregableService = entregableService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINADOR', 'ARQUITECTO', 'INGENIERO', 'DISENADOR')")
    @Operation(summary = "Listar todos los entregables")
    public ResponseEntity<List<Entregable>> listarTodos() {
        return ResponseEntity.ok(entregableService.listar());
    }

    @GetMapping("/mios")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Listar entregables de los proyectos del cliente autenticado")
    public ResponseEntity<List<Entregable>> listarMios(Authentication auth) {
        return ResponseEntity.ok(entregableService.listarDeCliente(auth.getName()));
    }

    @GetMapping("/proyecto/{proyectoId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar entregables de un proyecto específico")
    public ResponseEntity<List<Entregable>> listarPorProyecto(@PathVariable Long proyectoId) {
        List<Entregable> filtrados = entregableService.listar().stream()
                .filter(e -> e.getProyecto() != null && e.getProyecto().getId().equals(proyectoId))
                .toList();
        return ResponseEntity.ok(filtrados);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINADOR', 'ARQUITECTO', 'INGENIERO', 'DISENADOR')")
    @Operation(summary = "Subir nuevo entregable técnico")
    public ResponseEntity<Entregable> crear(@Valid @RequestBody EntregableRequest request,
                                            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(entregableService.crear(request, auth.getName()));
    }

    @PutMapping("/{id}/revisar")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN', 'COORDINADOR')")
    @Operation(summary = "Aprobar o apelar un entregable pendiente")
    public ResponseEntity<Entregable> revisar(@PathVariable Long id,
                                              @Valid @RequestBody RevisionRequest request,
                                              Authentication auth) {
        return ResponseEntity.ok(entregableService.revisar(id, request, auth.getName()));
    }

    @PutMapping("/{id}/aprobar")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN', 'COORDINADOR')")
    @Operation(summary = "Aprobar un entregable pendiente")
    public ResponseEntity<Entregable> aprobar(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(entregableService.revisar(id, new RevisionRequest(true, null), auth.getName()));
    }

    @PutMapping("/{id}/apelar")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN', 'COORDINADOR')")
    @Operation(summary = "Apelar/observar un entregable con comentario")
    public ResponseEntity<Entregable> apelar(@PathVariable Long id,
                                             @RequestBody Map<String, String> body,
                                             Authentication auth) {
        String obs = body.getOrDefault("observacion", body.getOrDefault("comentario", "Observación del cliente"));
        return ResponseEntity.ok(entregableService.revisar(id, new RevisionRequest(false, obs), auth.getName()));
    }
}