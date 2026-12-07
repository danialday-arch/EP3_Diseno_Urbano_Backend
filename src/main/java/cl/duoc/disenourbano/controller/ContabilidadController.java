package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.model.AsientoContable;
import cl.duoc.disenourbano.repository.AsientoContableRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Profile({"contabilidad", "default"})
@RestController
@RequestMapping("/api/contabilidad")
@CrossOrigin(origins = "*")
public class ContabilidadController {
    private final AsientoContableRepository repo;
    public ContabilidadController(AsientoContableRepository repo) { this.repo = repo; }

    @GetMapping
    public List<AsientoContable> listar() { return repo.findAll(); }

    @PostMapping
    public AsientoContable crear(@RequestBody AsientoContable asiento) { return repo.save(asiento); }

    @GetMapping("/balance")
    public Map<String, Double> balance() {
        List<AsientoContable> todos = repo.findAll();
        double ingresos = todos.stream().filter(a -> "INGRESO".equalsIgnoreCase(a.getTipo())).mapToDouble(a -> a.getMonto() != null ? a.getMonto() : 0).sum();
        double egresos = todos.stream().filter(a -> "EGRESO".equalsIgnoreCase(a.getTipo())).mapToDouble(a -> a.getMonto() != null ? a.getMonto() : 0).sum();
        return Map.of("ingresos", ingresos, "egresos", egresos, "saldo", ingresos - egresos);
    }
}
