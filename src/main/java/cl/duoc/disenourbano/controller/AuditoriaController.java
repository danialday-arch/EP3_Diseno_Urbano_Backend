package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.model.RegistroAuditoria;
import cl.duoc.disenourbano.repository.RegistroAuditoriaRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Profile({"auditoria", "default"})
@RestController
@RequestMapping("/api/auditoria")
@CrossOrigin(origins = "*")
public class AuditoriaController {
    private final RegistroAuditoriaRepository repo;
    public AuditoriaController(RegistroAuditoriaRepository repo) { this.repo = repo; }

    @GetMapping
    public List<RegistroAuditoria> listar() { return repo.findAll(); }

    @PostMapping
    public RegistroAuditoria registrar(@RequestBody RegistroAuditoria reg) { return repo.save(reg); }
}
