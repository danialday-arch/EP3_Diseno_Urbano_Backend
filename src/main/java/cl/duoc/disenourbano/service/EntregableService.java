package cl.duoc.disenourbano.service;

import cl.duoc.disenourbano.dto.EntregableRequest;
import cl.duoc.disenourbano.dto.RevisionRequest;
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
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EntregableService {

    private final EntregableRepository entregableRepository;
    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;

    public EntregableService(EntregableRepository entregableRepository, ProyectoRepository proyectoRepository,
            UsuarioRepository usuarioRepository) {
        this.entregableRepository = entregableRepository;
        this.proyectoRepository = proyectoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Entregable> listar() {
        return entregableRepository.findAllByOrderByIdDesc();
    }

    public List<Entregable> listarDeCliente(String correo) {
        return entregableRepository.findByProyectoClienteCorreoOrderByIdDesc(correo);
    }

    public Entregable crear(EntregableRequest datos, String correoAutor) {
        if (datos.proyectoId() == null || vacio(datos.descripcion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete los campos obligatorios.");
        }
        Usuario autor = usuarioRepository.findByCorreo(correoAutor)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario."));
        TipoEntregable tipo = tipoSegunRol(autor.getRol());
        Proyecto proyecto = proyectoRepository.findById(datos.proyectoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el proyecto."));
        if ("CANCELADO".equals(proyecto.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se pueden subir entregables a un proyecto cancelado.");
        }
        Entregable entregable = new Entregable();
        entregable.setTipo(tipo);
        entregable.setDescripcion(datos.descripcion().trim());
        entregable.setVersion(vacio(datos.version()) ? "1.0" : datos.version().trim());
        entregable.setFecha(datos.fecha() == null ? LocalDate.now() : datos.fecha());
        entregable.setEstado(EstadoEntregable.PENDIENTE);
        entregable.setProyecto(proyecto);
        entregable.setAutor(autor);
        proyecto.setLastDeliverable(nombreTipo(tipo) + " " + entregable.getVersion());
        proyectoRepository.save(proyecto);
        return entregableRepository.save(entregable);
    }

    public Entregable revisar(Long id, RevisionRequest datos, String correoCliente) {
        Entregable entregable = entregableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el entregable."));
        Usuario cliente = entregable.getProyecto().getCliente();
        if (cliente == null || !cliente.getCorreo().equals(correoCliente)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el cliente del proyecto puede revisar este entregable.");
        }
        if (entregable.getEstado() != EstadoEntregable.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El entregable ya fue revisado.");
        }
        if (datos.aprobado() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indique si aprueba o apela el entregable.");
        }
        if (!datos.aprobado() && vacio(datos.observacion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe escribir una observación para apelar.");
        }
        entregable.setEstado(datos.aprobado() ? EstadoEntregable.APROBADO : EstadoEntregable.APELADO);
        entregable.setObservacion(vacio(datos.observacion()) ? null : datos.observacion().trim());
        return entregableRepository.save(entregable);
    }

    private TipoEntregable tipoSegunRol(Rol rol) {
        return switch (rol) {
            case ARQUITECTO -> TipoEntregable.PLANO;
            case DISENADOR -> TipoEntregable.RENDER;
            case INGENIERO -> TipoEntregable.MEMORIA;
            default -> throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Su rol no puede subir entregables.");
        };
    }

    private String nombreTipo(TipoEntregable tipo) {
        return switch (tipo) {
            case PLANO -> "Plano";
            case RENDER -> "Render";
            case MEMORIA -> "Memoria de cálculo";
        };
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
