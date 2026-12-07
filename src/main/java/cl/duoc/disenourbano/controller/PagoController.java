package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.dto.PagoRequest;
import cl.duoc.disenourbano.model.Pago;
import cl.duoc.disenourbano.service.PagoService;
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

@Profile({"ventas", "default"})
@RestController
@RequestMapping("/api/v1/pagos")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Pagos", description = "Registro de adelantos (10%) y reembolsos por proyecto")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINADOR')")
    @Operation(summary = "Listar todos los pagos del sistema")
    public ResponseEntity<List<Pago>> listarTodos() {
        return ResponseEntity.ok(pagoService.listar());
    }

    @GetMapping("/mios")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Listar historial de pagos del cliente autenticado")
    public ResponseEntity<List<Pago>> listarMios(Authentication auth) {
        return ResponseEntity.ok(pagoService.listarDeCliente(auth.getName()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    @Operation(summary = "Registrar pago de adelanto del 10% sobre un proyecto")
    public ResponseEntity<Pago> registrarPago(@Valid @RequestBody PagoRequest request,
                                              Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pagoService.crear(request, auth.getName()));
    }

    @PutMapping("/{id}/reembolsar")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    @Operation(summary = "Solicitar reembolso de un pago")
    public ResponseEntity<Pago> reembolsar(@PathVariable Long id) {
        return ResponseEntity.ok(pagoService.reembolsar(id));
    }
}