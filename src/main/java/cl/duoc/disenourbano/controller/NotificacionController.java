package cl.duoc.disenourbano.controller;

import cl.duoc.disenourbano.model.Notificacion;
import cl.duoc.disenourbano.repository.NotificacionRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Profile({"notificaciones", "default"})
@RestController
@RequestMapping("/api/notificaciones")
@CrossOrigin(origins = "*")
public class NotificacionController {
    private final NotificacionRepository repo;
    public NotificacionController(NotificacionRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Notificacion> listar(@RequestParam(required = false) String usuario) {
        return (usuario != null && !usuario.isBlank()) ? repo.findByDestinatarioOrderByFechaDesc(usuario) : repo.findAll();
    }

    @PostMapping
    public Notificacion crear(@RequestBody Notificacion n) { return repo.save(n); }

    @PutMapping("/{id}/leer")
    public Notificacion marcarLeida(@PathVariable Long id) {
        Notificacion n = repo.findById(id).orElseThrow();
        n.setLeida(true);
        return repo.save(n);
    }
}
