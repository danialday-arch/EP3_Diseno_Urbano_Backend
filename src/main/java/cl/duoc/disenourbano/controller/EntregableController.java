package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.dto.EntregableRequest;
import cl.duoc.disenourbano.dto.RevisionRequest;
import cl.duoc.disenourbano.model.Entregable;
import cl.duoc.disenourbano.service.EntregableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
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

@RestController
@RequestMapping("/api/v1/entregables")
@Tag(name = "Entregables", description = "Planos, renders y memorias de cálculo de cada proyecto")
public class EntregableController {

    private final EntregableService entregableService;

    public EntregableController(EntregableService entregableService) {
        this.entregableService = entregableService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINADOR')")
    @Operation(summary = "Lista todos los entregables (administrador y coordinador)")
    public List<Entregable> listar() {
        return entregableService.listar();
    }

    @GetMapping("/mios")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Lista los entregables de los proyectos del cliente")
    public List<Entregable> misEntregables(Authentication autenticacion) {
        return entregableService.listarDeCliente(autenticacion.getName());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ARQUITECTO', 'DISENADOR', 'INGENIERO')")
    @Operation(summary = "Sube un entregable; el tipo depende del rol (plano, render o memoria)")
    public ResponseEntity<Entregable> crear(@RequestBody EntregableRequest datos, Authentication autenticacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entregableService.crear(datos, autenticacion.getName()));
    }

    @PutMapping("/{id}/revision")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "El cliente aprueba o apela un entregable de su proyecto")
    public Entregable revisar(@PathVariable("id") Long id, @RequestBody RevisionRequest datos, Authentication autenticacion) {
        return entregableService.revisar(id, datos, autenticacion.getName());
    }
}
