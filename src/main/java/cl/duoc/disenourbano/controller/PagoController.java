package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.dto.PagoRequest;
import cl.duoc.disenourbano.model.Pago;
import cl.duoc.disenourbano.service.PagoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pagos")
@Tag(name = "Pagos", description = "Pago del adelanto de un proyecto")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Registra el pago del adelanto (10% del costo) de un proyecto del cliente")
    public ResponseEntity<Pago> crear(@RequestBody PagoRequest datos, Authentication autenticacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoService.crear(datos, autenticacion.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lista todos los pagos (solo administrador)")
    public List<Pago> listar() {
        return pagoService.listar();
    }

    @GetMapping("/mios")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Lista los pagos del cliente que inició sesión")
    public List<Pago> misPagos(Authentication autenticacion) {
        return pagoService.listarDeCliente(autenticacion.getName());
    }
}
