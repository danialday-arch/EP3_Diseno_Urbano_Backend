package cl.duoc.disenourbano.config;

import cl.duoc.disenourbano.model.Entregable;
import cl.duoc.disenourbano.model.EstadoEntregable;
import cl.duoc.disenourbano.model.Proyecto;
import cl.duoc.disenourbano.model.Rol;
import cl.duoc.disenourbano.model.TipoEntregable;
import cl.duoc.disenourbano.model.Usuario;
import cl.duoc.disenourbano.repository.EntregableRepository;
import cl.duoc.disenourbano.repository.ProyectoRepository;
import cl.duoc.disenourbano.repository.UsuarioRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Profile({"usuarios", "default"})
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ProyectoRepository proyectoRepository;
    private final EntregableRepository entregableRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, ProyectoRepository proyectoRepository,
            EntregableRepository entregableRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.proyectoRepository = proyectoRepository;
        this.entregableRepository = entregableRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        String clave = passwordEncoder.encode("duoc123");
        usuarioRepository.save(new Usuario("Administrador", "admin@disenourbano.cl", clave, Rol.ADMIN));
        Usuario cliente = usuarioRepository.save(new Usuario("Ana Rojas", "cliente@disenourbano.cl", clave, Rol.CLIENTE));
        Usuario arquitecto = usuarioRepository.save(new Usuario("Pedro Soto", "arquitecto@disenourbano.cl", clave, Rol.ARQUITECTO));
        usuarioRepository.save(new Usuario("Marta Díaz", "coordinador@disenourbano.cl", clave, Rol.COORDINADOR));
        usuarioRepository.save(new Usuario("Lucas Vera", "disenador@disenourbano.cl", clave, Rol.DISENADOR));
        usuarioRepository.save(new Usuario("Sofía Muñoz", "ingeniero@disenourbano.cl", clave, Rol.INGENIERO));

        Proyecto casa = proyectoRepository.save(proyecto("PR001", "Casa Habitacion Lote 4", LocalDate.of(2025, 10, 1),
                "Plano 1.0", "PLANIFICADO", 45, 280000000L, "/img/proyecto-cliente.jpg", cliente));
        proyectoRepository.save(proyecto("PR002", "Parque Urbano Las Rosas", LocalDate.of(2025, 11, 20),
                "planos_aprobados.pdf", "ENTREGADO", 100, 150000000L, null, cliente));
        proyectoRepository.save(proyecto("PR003", "Edificio Residencial Norte", LocalDate.of(2026, 1, 10),
                "N/A", "CANCELADO", 80, 350000000L, null, null));
        proyectoRepository.save(proyecto("PR004", "Plaza Central Sur", LocalDate.of(2026, 3, 1),
                "N/A", "EN CURSO", 30, 90000000L, "/img/casa-lote4.jpg", cliente));

        Entregable plano = new Entregable();
        plano.setTipo(TipoEntregable.PLANO);
        plano.setDescripcion("Planta de arquitectura primer piso");
        plano.setVersion("1.0");
        plano.setFecha(LocalDate.of(2026, 11, 20));
        plano.setEstado(EstadoEntregable.PENDIENTE);
        plano.setProyecto(casa);
        plano.setAutor(arquitecto);
        entregableRepository.save(plano);
    }

    private Proyecto proyecto(String code, String name, LocalDate startDate, String lastDeliverable, String status,
            int progress, long estimatedCost, String image, Usuario cliente) {
        Proyecto proyecto = new Proyecto();
        proyecto.setCode(code);
        proyecto.setName(name);
        proyecto.setStartDate(startDate);
        proyecto.setLastDeliverable(lastDeliverable);
        proyecto.setStatus(status);
        proyecto.setProgress(progress);
        proyecto.setEstimatedCost(estimatedCost);
        proyecto.setImage(image);
        proyecto.setCliente(cliente);
        return proyecto;
    }
}
